package com.suntur.dao.evaluacion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.evaluacion.AsistenciaDTO;

@Repository
public class AsistenciaDAO extends BaseDAO {

    public AsistenciaDAO(Conexion cn) {
        super(cn);
    }

    /** Alumnos de la sección con su asistencia del día (estado null si no se ha marcado). */
    public List<AsistenciaDTO> listarPorSeccion(int seccionId, int anio, LocalDate fecha) {
        return consultar(
                "SELECT m.id AS matricula_id, e.apellidos, e.nombres, a.estado "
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
                    return d;
                }, fecha, seccionId, anio);
    }

    /** Inserta o actualiza la asistencia (clave: matrícula + fecha). */
    public void guardar(int matriculaId, LocalDate fecha, String estado) {
        int filas = ejecutar("UPDATE asistencia SET estado = ? WHERE matricula_id = ? AND fecha = ?",
                estado, matriculaId, fecha);
        if (filas == 0) {
            ejecutar("INSERT INTO asistencia(matricula_id, fecha, estado) VALUES (?,?,?)",
                    matriculaId, fecha, estado);
        }
    }

    /** Conteo de asistencias del estudiante en el año: [presentes, tardanzas, faltas]. */
    public int[] resumenAnual(int estudianteId, int anio) {
        int[] r = new int[3];
        consultar("SELECT a.estado, COUNT(*) AS n FROM asistencia a JOIN matricula m ON m.id = a.matricula_id "
                + "WHERE m.estudiante_id = ? AND m.anio = ? GROUP BY a.estado", rs -> {
            String estado = rs.getString("estado");
            int n = rs.getInt("n");
            if ("P".equals(estado)) {
                r[0] = n;
            } else if ("T".equals(estado)) {
                r[1] = n;
            } else if ("F".equals(estado)) {
                r[2] = n;
            }
            return null;
        }, estudianteId, anio);
        return r;
    }
}
