package com.suntur.service.estudiante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.estudiante.EstudianteDAO;
import com.suntur.dao.evaluacion.AsistenciaDAO;
import com.suntur.dao.finanzas.PagoDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.dto.estudiante.FichaEstudianteDTO;
import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.service.academico.AnioLectivoService;

import static com.suntur.util.Validaciones.*;

/** Estudiantes: registro, búsqueda con filtros y ficha central. */
@Service
public class EstudianteService {

    private final EstudianteDAO estudianteDAO;
    private final MatriculaDAO matriculaDAO;
    private final AsistenciaDAO asistenciaDAO;
    private final PagoDAO pagoDAO;
    private final AnioLectivoService anios;

    public EstudianteService(EstudianteDAO estudianteDAO,
            MatriculaDAO matriculaDAO,
            AsistenciaDAO asistenciaDAO,
            PagoDAO pagoDAO,
            AnioLectivoService anios) {
        this.estudianteDAO = estudianteDAO;
        this.matriculaDAO = matriculaDAO;
        this.asistenciaDAO = asistenciaDAO;
        this.pagoDAO = pagoDAO;
        this.anios = anios;
    }

    public List<Estudiante> listarEstudiantes(String texto) {
        return estudianteDAO.buscar(texto);
    }

    public Estudiante obtenerEstudiante(int id) {
        Estudiante e = estudianteDAO.buscarPorId(id);
        if (e == null) {
            throw new NegocioException("El estudiante no existe.");
        }
        return e;
    }

    public void guardarEstudiante(Estudiante e) {
        if (e.getDni() == null || !DNI.matcher(e.getDni().trim()).matches()) {
            throw new NegocioException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (esVacio(e.getNombres()) || esVacio(e.getApellidos())) {
            throw new NegocioException("Nombres y apellidos son obligatorios.");
        }
        if (e.getFechaNacimiento() == null || !e.getFechaNacimiento().isBefore(LocalDate.now())) {
            throw new NegocioException("Ingresa una fecha de nacimiento válida (anterior a hoy).");
        }
        if (!esVacio(e.getTelefonoApoderado()) && !TELEFONO.matcher(e.getTelefonoApoderado().trim()).matches()) {
            throw new NegocioException("El teléfono del apoderado solo debe tener dígitos (7 a 15).");
        }
        e.setDni(e.getDni().trim());
        e.setNombres(e.getNombres().trim());
        e.setApellidos(e.getApellidos().trim());
        if (estudianteDAO.existeDni(e.getDni(), e.getId())) {
            throw new NegocioException("Ya existe un estudiante con el DNI " + e.getDni() + ".");
        }
        estudianteDAO.guardar(e);
    }

    public void eliminarEstudiante(int id) {
        estudianteDAO.desactivar(id);
    }

    public List<EstudianteListaDTO> buscarEstudiantes(String texto, String estado, int anio, Integer seccionId,
                                                      Integer cursoId, Set<Integer> permitidas) {
        return estudianteDAO.listarFiltrado(texto, estado, anio, seccionId, cursoId, permitidas);
    }

    public boolean estudianteEnSecciones(int estudianteId, Set<Integer> permitidas) {
        return estudianteDAO.listarFiltrado("", "TODOS", anios.anioActual(), null, null, permitidas).stream()
                .anyMatch(e -> e.getId() == estudianteId);
    }

    public FichaEstudianteDTO fichaEstudiante(int id) {
        Estudiante e = obtenerEstudiante(id);
        FichaEstudianteDTO f = new FichaEstudianteDTO();
        f.setEstudiante(e);
        if (e.getFechaNacimiento() != null) {
            f.setEdad(Period.between(e.getFechaNacimiento(), LocalDate.now()).getYears());
        }
        f.setMatriculas(matriculaDAO.listarPorEstudiante(id));
        int[] asistencia = asistenciaDAO.resumenAnual(id, anios.anioActual());
        f.setPresentes(asistencia[0]);
        f.setTardanzas(asistencia[1]);
        f.setFaltas(asistencia[2]);
        List<PagoDTO> pagos = pagoDAO.listarPorEstudiante(id);
        f.setPagos(pagos);
        f.setPendiente(pagos.stream().filter(p -> "PENDIENTE".equals(p.getEstado()))
                .map(PagoDTO::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add));
        return f;
    }

    public void reactivarEstudiante(int id) {
        obtenerEstudiante(id);
        estudianteDAO.reactivar(id);
    }

}
