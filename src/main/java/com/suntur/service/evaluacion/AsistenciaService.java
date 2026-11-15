package com.suntur.service.evaluacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.suntur.dao.evaluacion.AsistenciaDAO;
import com.suntur.dao.evaluacion.AsistenciaDAO.Marca;
import com.suntur.dto.evaluacion.AsistenciaDTO;
import com.suntur.dto.evaluacion.ReporteAsistenciaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.service.configuracion.ConfiguracionService;

/**
 * Registro y reporte de asistencia. Estados: P presente, T tardanza, F falta injustificada y J falta justificada.
 * El porcentaje de asistencia cuenta presente y tardanza sobre los días registrados.
 */
@Service
public class AsistenciaService {

    private static final java.util.Set<String> ESTADOS = java.util.Set.of("P", "T", "F", "J");
    private static final int MAX_DIAS_REPORTE = 120;

    private final AsistenciaDAO asistenciaDAO;
    private final ConfiguracionService configuracion;

    public AsistenciaService(AsistenciaDAO asistenciaDAO, ConfiguracionService configuracion) {
        this.asistenciaDAO = asistenciaDAO;
        this.configuracion = configuracion;
    }

    public List<AsistenciaDTO> listarAsistencia(int seccionId, LocalDate fecha, int año) {
        return asistenciaDAO.listarPorSeccion(seccionId, año, fecha);
    }

    /** @return cantidad de asistencias guardadas (se ignoran los alumnos sin estado marcado) */
    public int guardarAsistencia(Map<Integer, String> estadoPorMatricula, LocalDate fecha) {
        return guardarAsistencia(estadoPorMatricula, Map.of(), fecha);
    }

    /** Guarda estado y observación (por ejemplo, el motivo de una falta justificada). */
    public int guardarAsistencia(Map<Integer, String> estadoPorMatricula, Map<Integer, String> observaciones, LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new NegocioException("La fecha de asistencia no puede ser futura.");
        }
        Map<Integer, String> validos = new HashMap<>();
        for (Map.Entry<Integer, String> en : estadoPorMatricula.entrySet()) {
            String estado = en.getValue() == null ? "" : en.getValue().trim().toUpperCase();
            if (estado.isEmpty()) {
                continue;
            }
            if (!ESTADOS.contains(estado)) {
                throw new NegocioException("Estado de asistencia no válido.");
            }
            validos.put(en.getKey(), estado);
        }
        for (Map.Entry<Integer, String> en : validos.entrySet()) {
            String obs = observaciones.get(en.getKey());
            obs = obs == null || obs.isBlank() ? null : obs.trim();
            if (obs != null && obs.length() > 120) {
                throw new NegocioException("La observación no puede superar los 120 caracteres.");
            }
            if ("J".equals(en.getValue()) && obs == null) {
                throw new NegocioException("Indica el motivo de cada falta justificada.");
            }
        }
        validos.forEach((id, estado) -> {
            String obs = observaciones.get(id);
            asistenciaDAO.guardar(id, fecha, estado, obs == null || obs.isBlank() ? null : obs.trim());
        });
        return validos.size();
    }

    /** Reporte de una sección entre dos fechas: una columna por día con registros. */
    public ReporteAsistenciaDTO reporte(int seccionId, int año, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new NegocioException("El rango de fechas no es válido.");
        }
        if (java.time.temporal.ChronoUnit.DAYS.between(desde, hasta) > MAX_DIAS_REPORTE) {
            throw new NegocioException("El rango no puede superar los " + MAX_DIAS_REPORTE + " días.");
        }
        List<AsistenciaDTO> alumnos = asistenciaDAO.listarPorSeccion(seccionId, año, hasta);
        List<Marca> marcas = asistenciaDAO.marcasEnRango(seccionId, año, desde, hasta);

        ReporteAsistenciaDTO r = new ReporteAsistenciaDTO();
        r.setDesde(desde);
        r.setHasta(hasta);
        r.setMinimoPorcentaje(configuracion.entero(ConfiguracionService.ASIS_MINIMO));
        r.setAlertaFaltas(configuracion.entero(ConfiguracionService.ASIS_ALERTA));
        marcas.stream().map(Marca::fecha).distinct().sorted().forEach(r.getFechas()::add);

        Map<Integer, Map<LocalDate, String>> porAlumno = new HashMap<>();
        for (Marca m : marcas) {
            porAlumno.computeIfAbsent(m.matriculaId(), k -> new HashMap<>()).put(m.fecha(), m.estado());
        }
        List<ReporteAsistenciaDTO.Fila> filas = new ArrayList<>();
        for (AsistenciaDTO a : alumnos) {
            ReporteAsistenciaDTO.Fila f = new ReporteAsistenciaDTO.Fila();
            f.setMatriculaId(a.getMatriculaId());
            f.setEstudiante(a.getEstudiante());
            Map<LocalDate, String> propias = porAlumno.getOrDefault(a.getMatriculaId(), Map.of());
            int p = 0, t = 0, fa = 0, j = 0;
            for (LocalDate dia : r.getFechas()) {
                String e = propias.get(dia);
                f.getMarcas().add(e == null ? "" : e);
                if ("P".equals(e)) {
                    p++;
                } else if ("T".equals(e)) {
                    t++;
                } else if ("F".equals(e)) {
                    fa++;
                } else if ("J".equals(e)) {
                    j++;
                }
            }
            f.setPresentes(p);
            f.setTardanzas(t);
            f.setFaltas(fa);
            f.setJustificadas(j);
            Double pct = f.getPorcentaje();
            f.setEnRiesgo(fa >= r.getAlertaFaltas() || (pct != null && pct < r.getMinimoPorcentaje()));
            filas.add(f);
        }
        r.getFilas().addAll(filas);
        return r;
    }
}
