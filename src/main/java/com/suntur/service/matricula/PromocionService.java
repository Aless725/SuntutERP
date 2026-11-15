package com.suntur.service.matricula;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.GradoDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.dto.matricula.PromocionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.academico.AñoLectivoService;

/** Promoción y ratificación masiva de matrículas al abrir un nuevo año lectivo. */
@Service
public class PromocionService {

    private final MatriculaDAO matriculaDAO;
    private final SeccionDAO seccionDAO;
    private final GradoDAO gradoDAO;
    private final AñoLectivoService años;
    private final MatriculaService matriculas;
    private final ConfiguracionService configuracion;

    public PromocionService(MatriculaDAO matriculaDAO,
            SeccionDAO seccionDAO,
            GradoDAO gradoDAO,
            AñoLectivoService años,
            MatriculaService matriculas,
            ConfiguracionService configuracion) {
        this.configuracion = configuracion;
        this.matriculaDAO = matriculaDAO;
        this.seccionDAO = seccionDAO;
        this.gradoDAO = gradoDAO;
        this.años = años;
        this.matriculas = matriculas;
    }

    /**
     * Vista previa de la promoción de un año a otro. Aprobado = promedio de notas >= 11. Los aprobados pasan al
     * grado siguiente (Primaria 6° a Secundaria 1°; Secundaria 5° egresa); los desaprobados repiten el grado
     * si se pide ratificar. La sección destino respeta la letra de origen y el aforo (SeccionAforoDTO).
     */
    public List<PromocionDTO> previsualizarPromocion(int origen, int destino, boolean ratificar) {
        if (origen == destino) {
            throw new NegocioException("El año de origen y el de destino deben ser distintos.");
        }
        años.obtenerAño(origen);
        if (!años.obtenerAño(destino).isAbierto()) {
            throw new NegocioException("El año lectivo " + destino + " está cerrado; reábrelo para matricular.");
        }
        Map<Integer, Double> promedios = matriculaDAO.promediosPorMatricula(origen);
        List<SeccionAforoDTO> secciones = seccionDAO.listarConAforo(destino);
        Map<Integer, Integer> ocupadas = new HashMap<>();
        secciones.forEach(s -> ocupadas.put(s.getId(), s.getMatriculados()));

        List<PromocionDTO> filas = new ArrayList<>();
        List<MatriculaDTO> delOrigen = matriculaDAO.listarPorAño(origen).stream()
                .filter(m -> !m.isAnulada())
                .sorted(Comparator.comparing(MatriculaDTO::getNivel).thenComparingInt(MatriculaDTO::getGrado)
                        .thenComparing(MatriculaDTO::getSeccionNombre).thenComparing(MatriculaDTO::getEstudiante))
                .toList();
        for (MatriculaDTO m : delOrigen) {
            PromocionDTO f = new PromocionDTO();
            f.setMatriculaId(m.getId());
            f.setEstudianteId(m.getEstudianteId());
            f.setDni(m.getDni());
            f.setEstudiante(m.getEstudiante());
            f.setSeccionOrigen(m.getSeccion());
            Double prom = promedios.get(m.getId());
            f.setPromedio(prom);
            filas.add(f);
            if (matriculaDAO.existeActiva(m.getEstudianteId(), destino)) {
                f.setAccion(PromocionDTO.YA_MATRICULADO);
                continue;
            }
            if (prom == null) {
                f.setAccion(PromocionDTO.SIN_NOTAS);
                continue;
            }
            String nivel = m.getNivel();
            int grado = m.getGrado();
            String accion;
            if (prom >= configuracion.entero(ConfiguracionService.NOTA_MINIMA)) {
                if (gradoDAO.existe(nivel, grado + 1)) {
                    grado++;
                } else if ("Primaria".equals(nivel) && gradoDAO.existe("Secundaria", 1)) {
                    nivel = "Secundaria";
                    grado = 1;
                } else {
                    f.setAccion(PromocionDTO.EGRESA);
                    continue;
                }
                accion = PromocionDTO.PROMUEVE;
            } else if (ratificar) {
                accion = PromocionDTO.RATIFICA;
            } else {
                f.setAccion(PromocionDTO.DESAPROBADO);
                continue;
            }
            SeccionAforoDTO elegida = elegirSeccion(secciones, ocupadas, nivel, grado, m.getSeccionNombre());
            if (elegida == null) {
                f.setAccion(PromocionDTO.SIN_VACANTE);
                continue;
            }
            ocupadas.merge(elegida.getId(), 1, Integer::sum);
            f.setAccion(accion);
            f.setSeccionDestinoId(elegida.getId());
            f.setSeccionDestino(elegida.getEtiqueta());
        }
        return filas;
    }

    /** Misma letra si hay vacante; si no, la sección del grado con más vacantes libres. */
    private static SeccionAforoDTO elegirSeccion(List<SeccionAforoDTO> secciones, Map<Integer, Integer> ocupadas,
                                                 String nivel, int grado, String letra) {
        SeccionAforoDTO mejor = null;
        int libresMejor = 0;
        for (SeccionAforoDTO s : secciones) {
            if (!s.getNivel().equals(nivel) || s.getGrado() != grado) {
                continue;
            }
            int libres = s.getVacantes() - ocupadas.getOrDefault(s.getId(), 0);
            if (libres <= 0) {
                continue;
            }
            if (s.getNombre().equalsIgnoreCase(letra)) {
                return s;
            }
            if (libres > libresMejor) {
                mejor = s;
                libresMejor = libres;
            }
        }
        return mejor;
    }

    /** Ejecuta la promoción: crea las matrículas del año destino. Devuelve {promovidos, ratificados, omitidos}. */
    public int[] ejecutarPromocion(int origen, int destino, boolean ratificar) {
        List<PromocionDTO> filas = previsualizarPromocion(origen, destino, ratificar);
        Map<Integer, MatriculaDTO> previas = new HashMap<>();
        matriculaDAO.listarPorAño(origen).forEach(m -> previas.put(m.getId(), m));
        int promovidos = 0, ratificados = 0, omitidos = 0;
        for (PromocionDTO f : filas) {
            if (!f.isEjecutable()) {
                omitidos++;
                continue;
            }
            MatriculaDTO previa = previas.get(f.getMatriculaId());
            try {
                // Los documentos ya están en el expediente del alumno: se heredan y la matrícula nace ACTIVA o EN_REVISION.
                matriculas.matricular(f.getEstudianteId(), f.getSeccionDestinoId(), destino, previa.isDocDni(),
                        previa.isDocPartida(), previa.isDocCertificado(),
                        PromocionDTO.RATIFICA.equals(f.getAccion()) ? "Ratificación de matrícula (repite grado)." : null);
            } catch (NegocioException e) {
                omitidos++;
                continue;
            }
            if (PromocionDTO.PROMUEVE.equals(f.getAccion())) {
                promovidos++;
            } else {
                ratificados++;
            }
        }
        return new int[] { promovidos, ratificados, omitidos };
    }

}
