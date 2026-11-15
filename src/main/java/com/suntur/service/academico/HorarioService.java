package com.suntur.service.academico;

import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;
import com.suntur.exception.NegocioException;

/** Horario semanal de cada asignación docente. */
@Service
public class HorarioService {

    private static final int PERIODO_MINUTOS = 45;
    private static final LocalTime JORNADA_INICIO = LocalTime.of(7, 0);
    private static final LocalTime JORNADA_FIN = LocalTime.of(17, 0);

    private final AsignacionDAO asignacionDAO;
    private final AnioLectivoService anios;

    public HorarioService(AsignacionDAO asignacionDAO,
            AnioLectivoService anios) {
        this.asignacionDAO = asignacionDAO;
        this.anios = anios;
    }

    public AsignacionDTO obtenerAsignacion(int id) {
        AsignacionDTO a = asignacionDAO.buscar(id);
        if (a == null) {
            throw new NegocioException("La asignación no existe.");
        }
        return a;
    }

    public List<BloqueHorarioDTO> bloquesDeAsignacion(int asignacionId) {
        return asignacionDAO.bloquesDe(asignacionId);
    }

    /** Franjas de todas las asignaciones del docente en el año (para ver su semana completa). */
    public List<BloqueHorarioDTO> horarioDelDocente(int anio, int usuarioId) {
        return asignacionDAO.bloquesPorAnio(anio).stream().filter(b -> b.getUsuarioId() == usuarioId).toList();
    }

    public void agregarBloque(int asignacionId, int dia, LocalTime inicio, LocalTime fin) {
        AsignacionDTO a = obtenerAsignacion(asignacionId);
        anios.exigirAnioAbierto(a.getAnio());
        if (dia < 1 || dia > 5) {
            throw new NegocioException("Elige un día de lunes a viernes.");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new NegocioException("La hora de fin debe ser posterior a la de inicio.");
        }
        if (inicio.isBefore(JORNADA_INICIO) || fin.isAfter(JORNADA_FIN)) {
            throw new NegocioException("El horario debe estar dentro de la jornada (" + JORNADA_INICIO + " a " + JORNADA_FIN + ").");
        }
        BloqueHorarioDTO nuevo = new BloqueHorarioDTO();
        nuevo.setDia(dia);
        nuevo.setInicio(inicio);
        nuevo.setFin(fin);
        List<BloqueHorarioDTO> delAnio = asignacionDAO.bloquesPorAnio(a.getAnio());
        for (BloqueHorarioDTO b : delAnio) {
            if (!b.cruzaCon(nuevo)) {
                continue;
            }
            if (b.getUsuarioId() == a.getUsuarioId()) {
                throw new NegocioException("Cruce de horario del docente: ya dicta " + b.getCurso() + " en "
                        + b.getSeccion() + " el " + b.getDiaNombre().toLowerCase() + " " + b.getRango() + ".");
            }
            if (b.getSeccionId() == a.getSeccionId()) {
                throw new NegocioException("Cruce en la sección " + a.getSeccion() + ": a esa hora ya tiene "
                        + b.getCurso() + " (" + b.getDiaNombre().toLowerCase() + " " + b.getRango() + ").");
            }
        }
        long usados = delAnio.stream().filter(b -> b.getAsignacionId() == asignacionId)
                .mapToLong(BloqueHorarioDTO::getMinutos).sum() + nuevo.getMinutos();
        long permitidos = (long) a.getHorasSemanales() * PERIODO_MINUTOS;
        if (usados > permitidos) {
            throw new NegocioException("El horario superaría las " + a.getHorasSemanales() + " horas pedagógicas semanales ("
                    + PERIODO_MINUTOS + " min c/u) asignadas a este curso.");
        }
        asignacionDAO.agregarBloque(asignacionId, dia, inicio, fin);
    }

    public int eliminarBloque(int bloqueId) {
        BloqueHorarioDTO b = asignacionDAO.buscarBloque(bloqueId);
        if (b == null) {
            throw new NegocioException("La franja no existe.");
        }
        asignacionDAO.eliminarBloque(bloqueId);
        return b.getAsignacionId();
    }

}
