package com.suntur.service.academico;

import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;
import com.suntur.exception.NegocioException;
import com.suntur.service.configuracion.ConfiguracionService;

/** Horario semanal de cada asignación docente. */
@Service
public class HorarioService {

    private final AsignacionDAO asignacionDAO;
    private final AñoLectivoService años;
    private final ConfiguracionService configuracion;

    public HorarioService(AsignacionDAO asignacionDAO,
            AñoLectivoService años,
            ConfiguracionService configuracion) {
        this.configuracion = configuracion;
        this.asignacionDAO = asignacionDAO;
        this.años = años;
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
    public List<BloqueHorarioDTO> horarioDelDocente(int año, int usuarioId) {
        return asignacionDAO.bloquesPorAño(año).stream().filter(b -> b.getUsuarioId() == usuarioId).toList();
    }

    public void agregarBloque(int asignacionId, int dia, LocalTime inicio, LocalTime fin) {
        // Jornada y duración de la hora pedagógica salen de Configuración
        final LocalTime JORNADA_INICIO = configuracion.hora(ConfiguracionService.JORNADA_INICIO);
        final LocalTime JORNADA_FIN = configuracion.hora(ConfiguracionService.JORNADA_FIN);
        final int PERIODO_MINUTOS = configuracion.entero(ConfiguracionService.MINUTOS_PERIODO);
        AsignacionDTO a = obtenerAsignacion(asignacionId);
        años.exigirAñoAbierto(a.getAño());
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
        List<BloqueHorarioDTO> delAño = asignacionDAO.bloquesPorAño(a.getAño());
        for (BloqueHorarioDTO b : delAño) {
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
        long usados = delAño.stream().filter(b -> b.getAsignacionId() == asignacionId)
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
