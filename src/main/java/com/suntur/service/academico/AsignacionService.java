package com.suntur.service.academico;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.academico.CursoDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.seguridad.UsuarioDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;
import com.suntur.dto.academico.CargaDocenteDTO;
import com.suntur.dto.academico.CoberturaSeccionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.seguridad.Usuario;

/** Asignación de docentes a secciones y cursos (matriz, carga máxima y cruces). */
@Service
public class AsignacionService {

    private final UsuarioDAO usuarioDAO;
    private final AsignacionDAO asignacionDAO;
    private final CursoDAO cursoDAO;
    private final SeccionDAO seccionDAO;
    private final AnioLectivoService anios;
    private final int cargaMaxima;

    public AsignacionService(UsuarioDAO usuarioDAO,
            AsignacionDAO asignacionDAO,
            CursoDAO cursoDAO,
            SeccionDAO seccionDAO,
            AnioLectivoService anios,
            @Value("${suntur.carga-maxima-horas:30}") int cargaMaxima) {
        this.usuarioDAO = usuarioDAO;
        this.asignacionDAO = asignacionDAO;
        this.cursoDAO = cursoDAO;
        this.seccionDAO = seccionDAO;
        this.anios = anios;
        this.cargaMaxima = cargaMaxima;
    }

    public int cargaMaximaHoras() {
        return cargaMaxima;
    }

    public List<Usuario> listarDocentesAsignables() {
        return usuarioDAO.listarAsignables();
    }

    public List<AsignacionDTO> listarAsignaciones(int anio) {
        return asignacionDAO.listarPorAnio(anio);
    }

    /**
     * Avance de asignación por sección del nivel (y grado, si se indica): cuántos cursos del catálogo
     * tienen docente y cuántas asignaciones aún no tienen franjas horarias.
     */
    public List<CoberturaSeccionDTO> coberturaSecciones(int anio, String nivel, Integer grado,
                                                        List<AsignacionDTO> asignaciones) {
        int totalCursos = cursoDAO.listar().size();
        Map<Integer, int[]> conteo = new HashMap<>();
        for (AsignacionDTO a : asignaciones) {
            int[] c = conteo.computeIfAbsent(a.getSeccionId(), k -> new int[2]);
            c[0]++;
            if (a.getBloques() == 0) {
                c[1]++;
            }
        }
        return seccionDAO.listarConAforo(anio).stream()
                .filter(s -> s.getNivel().equals(nivel) && (grado == null || s.getGrado() == grado))
                .map(s -> {
                    int[] c = conteo.getOrDefault(s.getId(), new int[2]);
                    return new CoberturaSeccionDTO(s, totalCursos, c[0], c[1]);
                })
                .toList();
    }

    /** Horas semanales por docente (todas las secciones) del año, incluidos los docentes sin carga. */
    public List<CargaDocenteDTO> cargasDocentes(int anio) {
        Map<Integer, Integer> horas = new HashMap<>();
        for (AsignacionDTO a : asignacionDAO.listarPorAnio(anio)) {
            horas.merge(a.getUsuarioId(), a.getHorasSemanales(), Integer::sum);
        }
        return usuarioDAO.listarAsignables().stream()
                .map(u -> new CargaDocenteDTO(u.getId(), u.getApellidos() + ", " + u.getNombres(),
                        horas.getOrDefault(u.getId(), 0), cargaMaxima))
                .toList();
    }

    /**
     * Guarda la matriz de asignaciones de las secciones mostradas. Valida antes de tocar la base:
     * docente asignable, horas 1-20, carga máxima semanal y cruces de horario ya registrados.
     * La escritura (crear/actualizar/eliminar + acceso a la sección) es una única transacción.
     *
     * @return cantidad de cambios aplicados
     */
    public int guardarMatrizAsignacion(int anio, Collection<Integer> seccionIds, List<AsignacionDTO> deseadas) {
        anios.exigirAnioAbierto(anio);
        Set<Integer> docentesValidos = new HashSet<>();
        Map<Integer, String> nombres = new HashMap<>();
        for (Usuario u : usuarioDAO.listarAsignables()) {
            docentesValidos.add(u.getId());
            nombres.put(u.getId(), u.getApellidos() + ", " + u.getNombres());
        }
        Set<Integer> secciones = new HashSet<>(seccionIds);
        for (AsignacionDTO d : deseadas) {
            if (!secciones.contains(d.getSeccionId()) || cursoDAO.buscarPorId(d.getCursoId()) == null) {
                throw new NegocioException("La matriz contiene una sección o curso no válido.");
            }
            if (!docentesValidos.contains(d.getUsuarioId())) {
                throw new NegocioException("Uno de los docentes elegidos no está activo o no puede dictar clases.");
            }
            if (d.getHorasSemanales() < 1 || d.getHorasSemanales() > 20) {
                throw new NegocioException("Las horas semanales de cada curso deben estar entre 1 y 20.");
            }
        }
        // Estado resultante = asignaciones de otras secciones + las deseadas.
        List<AsignacionDTO> resultado = new ArrayList<>();
        for (AsignacionDTO a : asignacionDAO.listarPorAnio(anio)) {
            if (!secciones.contains(a.getSeccionId())) {
                resultado.add(a);
            }
        }
        resultado.addAll(deseadas);
        validarEstado(anio, resultado, nombres);
        return asignacionDAO.aplicarMatriz(anio, secciones, deseadas);
    }

    /** Copia las asignaciones (y franjas) de un año al siguiente, validando carga y cruces del resultado. */
    public int copiarAsignaciones(int origen, int destino) {
        if (origen == destino) {
            throw new NegocioException("Elige un año de origen distinto al de destino.");
        }
        anios.obtenerAnio(origen);
        anios.obtenerAnio(destino);
        anios.exigirAnioAbierto(destino);
        return asignacionDAO.copiarAnio(origen, destino);
    }

    /** Valida carga máxima por docente y cruces entre las franjas ya registradas. */
    private void validarEstado(int anio, List<AsignacionDTO> asignaciones, Map<Integer, String> nombres) {
        Map<Integer, Integer> horas = new HashMap<>();
        Map<Integer, Integer> docentePorAsignacion = new HashMap<>();
        for (AsignacionDTO a : asignaciones) {
            horas.merge(a.getUsuarioId(), a.getHorasSemanales(), Integer::sum);
            if (a.getId() != 0) {
                docentePorAsignacion.put(a.getId(), a.getUsuarioId());
            }
        }
        for (Map.Entry<Integer, Integer> e : horas.entrySet()) {
            if (e.getValue() > cargaMaxima) {
                String nombre = nombres.getOrDefault(e.getKey(), "Docente " + e.getKey());
                throw new NegocioException("Carga máxima excedida: " + nombre + " quedaría con " + e.getValue()
                        + " h semanales (máximo " + cargaMaxima + " h).");
            }
        }
        // Cruces: las franjas guardadas siguen a la asignación aunque cambie el docente.
        List<BloqueHorarioDTO> bloques = new ArrayList<>();
        for (BloqueHorarioDTO b : asignacionDAO.bloquesPorAnio(anio)) {
            Integer docente = docentePorAsignacion.get(b.getAsignacionId());
            if (docente != null) {
                b.setUsuarioId(docente);
                bloques.add(b);
            }
        }
        for (int i = 0; i < bloques.size(); i++) {
            for (int j = i + 1; j < bloques.size(); j++) {
                BloqueHorarioDTO x = bloques.get(i);
                BloqueHorarioDTO y = bloques.get(j);
                if (x.getUsuarioId() == y.getUsuarioId() && x.cruzaCon(y)) {
                    throw new NegocioException("Cruce de horario de " + nombres.getOrDefault(x.getUsuarioId(), "un docente")
                            + ": " + x.getCurso() + " (" + x.getSeccion() + ") y " + y.getCurso() + " (" + y.getSeccion()
                            + ") coinciden el " + x.getDiaNombre().toLowerCase() + " " + x.getRango() + ".");
                }
            }
        }
    }

}
