package com.suntur.service.matricula;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AnioLectivoDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.estudiante.EstudianteDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.AnioLectivo;
import com.suntur.model.academico.Seccion;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.model.matricula.Matricula;
import com.suntur.service.academico.AnioLectivoService;

/** Matrícula: registro con expediente, estados, constancia y traslado interno de sección. */
@Service
public class MatriculaService {

    private final EstudianteDAO estudianteDAO;
    private final SeccionDAO seccionDAO;
    private final MatriculaDAO matriculaDAO;
    private final AnioLectivoDAO anioLectivoDAO;
    private final AnioLectivoService anios;

    public MatriculaService(EstudianteDAO estudianteDAO,
            SeccionDAO seccionDAO,
            MatriculaDAO matriculaDAO,
            AnioLectivoDAO anioLectivoDAO,
            AnioLectivoService anios) {
        this.estudianteDAO = estudianteDAO;
        this.seccionDAO = seccionDAO;
        this.matriculaDAO = matriculaDAO;
        this.anioLectivoDAO = anioLectivoDAO;
        this.anios = anios;
    }

    public List<MatriculaDTO> listarMatriculas(int anio) {
        return matriculaDAO.listarPorAnio(anio);
    }

    /** Matrícula con todos los requisitos entregados (compatibilidad): queda ACTIVA. */
    public void matricular(int estudianteId, int seccionId, int anio) {
        matricular(estudianteId, seccionId, anio, true, true, true, null);
    }

    /**
     * Registra la matrícula con su checklist de expediente. Con los tres requisitos queda ACTIVA;
     * si falta alguno queda EN REVISIÓN para que secretaría reclame los papeles al apoderado.
     */
    public int matricular(int estudianteId, int seccionId, int anio, boolean docDni, boolean docPartida,
                          boolean docCertificado, String observacion) {
        Estudiante est = estudianteDAO.buscarPorId(estudianteId);
        if (est == null) {
            throw new NegocioException("Selecciona un estudiante válido.");
        }
        if ("INACTIVO".equals(est.getEstado())) {
            throw new NegocioException("El estudiante está inactivo; reactívalo antes de matricularlo.");
        }
        if (seccionDAO.buscarPorId(seccionId) == null) {
            throw new NegocioException("Selecciona una sección válida.");
        }
        if (matriculaDAO.existeActiva(estudianteId, anio)) {
            throw new NegocioException("El estudiante ya tiene una matrícula vigente en " + anio + ".");
        }
        AnioLectivo lectivo = anioLectivoDAO.buscar(anio);
        if (lectivo != null && !lectivo.isAbierto()) {
            throw new NegocioException("El año lectivo " + anio + " está cerrado y no admite matrículas.");
        }
        exigirVacante(seccionId, anio);
        Matricula m = new Matricula();
        m.setEstudianteId(estudianteId);
        m.setSeccionId(seccionId);
        m.setAnio(anio);
        m.setFecha(LocalDate.now());
        m.setDocDni(docDni);
        m.setDocPartida(docPartida);
        m.setDocCertificado(docCertificado);
        m.setObservacion(limpiarObservacion(observacion));
        m.setEstado(docDni && docPartida && docCertificado ? Matricula.ACTIVA : Matricula.EN_REVISION);
        return matriculaDAO.registrar(m);
    }

    /** Valida con SeccionAforoDTO que la sección tenga vacantes en el año. */
    private void exigirVacante(int seccionId, int anio) {
        SeccionAforoDTO aforo = seccionDAO.buscarConAforo(seccionId, anio);
        if (aforo != null && aforo.isLlena()) {
            throw new NegocioException("La sección " + aforo.getEtiqueta() + " no tiene vacantes (aforo de "
                    + aforo.getVacantes() + "). Elige otra sección o amplía el aforo en Estructura académica.");
        }
    }

    private static String limpiarObservacion(String obs) {
        if (obs == null || obs.isBlank()) {
            return null;
        }
        String t = obs.trim();
        if (t.length() > 250) {
            throw new NegocioException("La observación no puede superar los 250 caracteres.");
        }
        return t;
    }

    public MatriculaDTO obtenerMatricula(int id) {
        MatriculaDTO m = matriculaDAO.buscarDTO(id);
        if (m == null) {
            throw new NegocioException("La matrícula solicitada no existe.");
        }
        return m;
    }

    public void anularMatricula(int id) {
        obtenerMatricula(id);
        matriculaDAO.anular(id);
    }

    /** Actualiza el checklist del expediente y el estado (ACTIVA / EN_REVISION / OBSERVADA). */
    public void actualizarExpediente(int id, boolean docDni, boolean docPartida, boolean docCertificado,
                                     String observacion, String estado) {
        MatriculaDTO m = obtenerMatricula(id);
        if (m.isAnulada()) {
            throw new NegocioException("Una matrícula anulada no admite cambios en el expediente.");
        }
        if (!List.of(Matricula.ACTIVA, Matricula.EN_REVISION, Matricula.OBSERVADA).contains(estado)) {
            throw new NegocioException("Elige un estado válido para la matrícula.");
        }
        String obs = limpiarObservacion(observacion);
        boolean completo = docDni && docPartida && docCertificado;
        if (Matricula.ACTIVA.equals(estado) && !completo) {
            throw new NegocioException("No se puede activar la matrícula con requisitos pendientes. "
                    + "Marca todos los documentos o déjala En revisión / Observada.");
        }
        if (Matricula.OBSERVADA.equals(estado) && obs == null) {
            throw new NegocioException("Indica en la observación qué se debe subsanar.");
        }
        matriculaDAO.actualizarExpediente(id, docDni, docPartida, docCertificado, obs, estado);
    }

    /** Constancia oficial: solo para matrículas ACTIVAS (expediente completo). */
    public MatriculaDTO constanciaMatricula(int id) {
        MatriculaDTO m = obtenerMatricula(id);
        if (!Matricula.ACTIVA.equals(m.getEstado())) {
            throw new NegocioException("La constancia solo se emite para matrículas Activas. Estado actual: "
                    + m.getEstadoEtiqueta() + (m.isExpedienteCompleto() ? "." : "; faltan: " + m.getFaltantes() + "."));
        }
        return m;
    }

    /** Secciones del mismo nivel y grado (distintas a la actual) con su aforo del año de la matrícula. */
    public List<SeccionAforoDTO> seccionesParaTraslado(MatriculaDTO m) {
        return seccionDAO.listarConAforo(m.getAnio()).stream()
                .filter(s -> s.getNivel().equals(m.getNivel()) && s.getGrado() == m.getGrado() && s.getId() != m.getSeccionId())
                .toList();
    }

    public void cambiarSeccion(int matriculaId, int nuevaSeccionId) {
        MatriculaDTO m = obtenerMatricula(matriculaId);
        if (m.isAnulada()) {
            throw new NegocioException("No se puede trasladar una matrícula anulada.");
        }
        anios.exigirAnioAbierto(m.getAnio());
        if (nuevaSeccionId == m.getSeccionId()) {
            throw new NegocioException("El alumno ya está en esa sección.");
        }
        Seccion destino = seccionDAO.buscarPorId(nuevaSeccionId);
        if (destino == null) {
            throw new NegocioException("Selecciona una sección válida.");
        }
        if (!destino.getNivel().equals(m.getNivel()) || destino.getGrado() != m.getGrado()) {
            throw new NegocioException("El traslado interno solo es entre secciones del mismo grado ("
                    + m.getNivel() + " " + m.getGrado() + "°). Para cambiar de grado use la promoción.");
        }
        exigirVacante(nuevaSeccionId, m.getAnio());
        matriculaDAO.cambiarSeccion(matriculaId, nuevaSeccionId);
    }

    public boolean matriculaEnSecciones(int matriculaId, Set<Integer> permitidas) {
        Integer seccion = matriculaDAO.seccionDe(matriculaId);
        return seccion != null && permitidas.contains(seccion);
    }

}
