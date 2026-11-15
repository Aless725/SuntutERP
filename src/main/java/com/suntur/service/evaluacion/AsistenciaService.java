package com.suntur.service.evaluacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.suntur.dao.evaluacion.AsistenciaDAO;
import com.suntur.dto.evaluacion.AsistenciaDTO;
import com.suntur.exception.NegocioException;

/** Registro de asistencia. */
@Service
public class AsistenciaService {

    private final AsistenciaDAO asistenciaDAO;

    public AsistenciaService(AsistenciaDAO asistenciaDAO) {
        this.asistenciaDAO = asistenciaDAO;
    }

    public List<AsistenciaDTO> listarAsistencia(int seccionId, LocalDate fecha, int anio) {
        return asistenciaDAO.listarPorSeccion(seccionId, anio, fecha);
    }

    /** @return cantidad de asistencias guardadas (se ignoran los alumnos sin estado marcado) */
    public int guardarAsistencia(Map<Integer, String> estadoPorMatricula, LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new NegocioException("La fecha de asistencia no puede ser futura.");
        }
        int n = 0;
        for (Map.Entry<Integer, String> en : estadoPorMatricula.entrySet()) {
            String estado = en.getValue() == null ? "" : en.getValue().trim().toUpperCase();
            if (estado.isEmpty()) {
                continue;
            }
            if (!estado.equals("P") && !estado.equals("T") && !estado.equals("F")) {
                throw new NegocioException("Estado de asistencia no válido.");
            }
            asistenciaDAO.guardar(en.getKey(), fecha, estado);
            n++;
        }
        return n;
    }

}
