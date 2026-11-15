package com.suntur.service.docente;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.docente.DocenteSeccionDAO;
import com.suntur.dao.docente.PerfilDocenteDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.docente.DocenteDTO;
import com.suntur.dto.docente.FichaDocenteDTO;
import com.suntur.exception.NegocioException;
import com.suntur.service.academico.AsignacionService;
import com.suntur.service.academico.HorarioService;
import com.suntur.service.seguridad.SeguridadService;

import static com.suntur.util.Validaciones.*;

/** Perfil central del docente: datos personales, listado y ficha con cursos asignados, carga y horario. */
@Service
public class DocenteService {

    private final PerfilDocenteDAO perfilDocenteDAO;
    private final DocenteSeccionDAO docenteSeccionDAO;
    private final AsignacionDAO asignacionDAO;
    private final AsignacionService asignaciones;
    private final HorarioService horarios;
    private final SeguridadService seguridad;

    public DocenteService(PerfilDocenteDAO perfilDocenteDAO,
            DocenteSeccionDAO docenteSeccionDAO,
            AsignacionDAO asignacionDAO,
            AsignacionService asignaciones,
            HorarioService horarios,
            SeguridadService seguridad) {
        this.perfilDocenteDAO = perfilDocenteDAO;
        this.docenteSeccionDAO = docenteSeccionDAO;
        this.asignacionDAO = asignacionDAO;
        this.asignaciones = asignaciones;
        this.horarios = horarios;
        this.seguridad = seguridad;
    }

    public List<DocenteDTO> listarDocentes(String texto, String estado) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return perfilDocenteDAO.listar().stream()
                .filter(d -> estado == null || estado.isBlank() || ("ACTIVO".equals(estado) == d.isActivo()))
                .filter(d -> t.isEmpty() || contiene(d.getNombreCompleto(), t) || contiene(d.getCorreo(), t)
                        || contiene(d.getDni(), t) || contiene(d.getEspecialidad(), t))
                .toList();
    }

    private static boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    public DocenteDTO obtenerDocente(int usuarioId) {
        DocenteDTO d = perfilDocenteDAO.buscar(usuarioId);
        if (d == null) {
            throw new NegocioException("El docente no existe.");
        }
        return d;
    }

    /** Ficha del docente en un año: cursos y secciones que dicta, horas semanales frente al máximo y su horario. */
    public FichaDocenteDTO ficha(int usuarioId, int año) {
        FichaDocenteDTO f = new FichaDocenteDTO();
        f.setDocente(obtenerDocente(usuarioId));
        f.setAño(año);
        f.setMaximo(asignaciones.cargaMaximaHoras());
        Set<String> secciones = new LinkedHashSet<>();
        for (AsignacionDTO a : asignacionDAO.listarPorAño(año)) {
            if (a.getUsuarioId() == usuarioId) {
                f.getAsignaciones().add(a);
                f.setHoras(f.getHoras() + a.getHorasSemanales());
                secciones.add(a.getSeccion());
            }
        }
        f.getSecciones().addAll(secciones);
        f.getHorario().addAll(horarios.horarioDelDocente(año, usuarioId));
        return f;
    }

    /** Guarda el perfil central del docente y, si su rol no ve todas las secciones, sus secciones asignadas. */
    public void guardarPerfilDocente(int usuarioId, String dni, String telefono, String especialidad,
                                     LocalDate fechaIngreso, String direccion, String condicion, String titulo,
                                     Set<Integer> secciones) {
        DocenteDTO d = obtenerDocente(usuarioId);
        String dniLimpio = esVacio(dni) ? null : dni.trim();
        if (dniLimpio != null && !DNI.matcher(dniLimpio).matches()) {
            throw new NegocioException("El DNI debe tener 8 dígitos.");
        }
        if (dniLimpio != null && perfilDocenteDAO.existeDni(dniLimpio, usuarioId)) {
            throw new NegocioException("Ya existe otro docente con ese DNI.");
        }
        String tel = esVacio(telefono) ? null : telefono.trim();
        if (tel != null && !TELEFONO.matcher(tel).matches()) {
            throw new NegocioException("El teléfono solo debe tener números (de 7 a 15 dígitos).");
        }
        if (fechaIngreso != null && fechaIngreso.isAfter(LocalDate.now())) {
            throw new NegocioException("La fecha de ingreso no puede ser futura.");
        }
        String cond = esVacio(condicion) ? null : condicion.trim().toUpperCase();
        if (cond != null && !cond.equals("NOMBRADO") && !cond.equals("CONTRATADO")) {
            throw new NegocioException("La condición laboral debe ser Nombrado o Contratado.");
        }
        if (!esVacio(titulo) && titulo.trim().length() > 100) {
            throw new NegocioException("El título profesional no puede superar los 100 caracteres.");
        }
        perfilDocenteDAO.guardar(usuarioId, dniLimpio, tel, esVacio(especialidad) ? null : especialidad.trim(),
                fechaIngreso, esVacio(direccion) ? null : direccion.trim(), cond, esVacio(titulo) ? null : titulo.trim());
        if (!seguridad.alcanceTotal(d.getRol())) {
            docenteSeccionDAO.reemplazar(usuarioId, secciones == null ? new HashSet<>() : secciones);
        }
    }

}
