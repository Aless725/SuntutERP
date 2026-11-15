package com.suntur.dao.evaluacion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.evaluacion.AsistenciaDTO;

@Repository
public class AsistenciaDAO extends BaseDAO {

    /** Una marca de asistencia ya unida a su matrícula (sirve para armar el reporte por rango de fechas). */
    public record Marca(int matriculaId, LocalDate fecha, String estado) {}

    public AsistenciaDAO(Conexion cn) {
        super(cn);
    }

    /** Alumnos de la sección con su asistencia del día (estado null si no se ha marcado). */
    public List<AsistenciaDTO> listarPorSeccion(int seccionId, int año, LocalDate fecha) {
        return consultar(
                "SELECT m.id AS matricula_id, e.apellidos, e.nombres, a.estado, a.observacion "
              + "FROM matricula m "
              + "JOIN estudiante e ON e.id = m.estudiante_id "
              + "LEFT JOIN asistencia a ON a.matricula_id = m.id AND a.fecha = ? "
              + "WHERE m.seccion_id = ? AND m.anio = ? AND m.estado <> 'ANULADA' "
              + "ORDER BY e.apellidos, e.nombres",
                rs -> {
                    AsistenciaDTO d = new AsistenciaDTO();
                    d.setMatriculaId(rs.getInt("matricula_id"));
                    d.setEstudiante(rs.getString("apellidos") + ", " + rs.getString("nombres"));
                    d.setEstado(rs.getString("estado"));
                    d.setObservacion(rs.getString("observacion"));
                    return d;
                }, fecha, seccionId, año);
    }

    /** Inserta o actualiza la asistencia (clave: matrícula + fecha). */
    public void guardar(int matriculaId, LocalDate fecha, String estado, String observacion) {
        int filas = ejecutar("UPDATE asistencia SET estado = ?, observacion = ? WHERE matricula_id = ? AND fecha = ?",
                estado, observacion, matriculaId, fecha);
        if (filas == 0) {
            ejecutar("INSERT INTO asistencia(matricula_id, fecha, estado, observacion) VALUES (?,?,?,?)",
                    matriculaId, fecha, estado, observacion);
        }
    }

    public void guardar(int matriculaId, LocalDate fecha, String estado) {
        guardar(matriculaId, fecha, estado, null);
    }

    /** Todas las marcas de la sección entre dos fechas (ambas incluidas). */
    public List<Marca> marcasEnRango(int seccionId, int año, LocalDate desde, LocalDate hasta) {
        return consultar("SELECT a.matricula_id, a.fecha, a.estado FROM asistencia a "
                + "JOIN matricula m ON m.id = a.matricula_id "
                + "WHERE m.seccion_id = ? AND m.anio = ? AND m.estado <> 'ANULADA' AND a.fecha BETWEEN ? AND ? "
                + "ORDER BY a.fecha",
                rs -> new Marca(rs.getInt("matricula_id"), fecha(rs, "fecha"), rs.getString("estado")),
                seccionId, año, desde, hasta);
    }

    /** Conteo de asistencias del estudiante en el año: [presentes, tardanzas, faltas, justificadas]. */
    public int[] resumenAnual(int estudianteId, int año) {
        int[] r = new int[4];
        consultar("SELECT a.estado, COUNT(*) AS n FROM asistencia a JOIN matricula m ON m.id = a.matricula_id "
                + "WHERE m.estudiante_id = ? AND m.anio = ? GROUP BY a.estado", rs -> {
            String estado = rs.getString("estado");
            int n = rs.getInt("n");
            switch (estado) {
                case "P" -> r[0] = n;
                case "T" -> r[1] = n;
                case "F" -> r[2] = n;
                case "J" -> r[3] = n;
                default -> { }
            }
            return null;
        }, estudianteId, año);
        return r;
    }
}
