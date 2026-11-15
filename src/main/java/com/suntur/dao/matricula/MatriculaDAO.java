package com.suntur.dao.matricula;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.model.matricula.Matricula;

@Repository
public class MatriculaDAO extends BaseDAO {

    private static final String SELECT_DTO =
            "SELECT m.id, m.anio, m.fecha, m.estado, m.doc_dni, m.doc_partida, m.doc_certificado, m.observacion, "
          + "e.id AS estudiante_id, e.dni, e.apellidos, e.nombres, e.apoderado, e.telefono_apoderado, "
          + "s.id AS seccion_id, s.nivel, s.grado, s.nombre AS seccion_nombre "
          + "FROM matricula m "
          + "JOIN estudiante e ON e.id = m.estudiante_id "
          + "JOIN seccion s ON s.id = m.seccion_id ";

    public MatriculaDAO(Conexion cn) {
        super(cn);
    }

    private static MatriculaDTO mapearDTO(ResultSet rs) throws SQLException {
        MatriculaDTO d = new MatriculaDTO();
        d.setId(rs.getInt("id"));
        d.setAnio(rs.getInt("anio"));
        d.setFecha(fecha(rs, "fecha"));
        d.setEstado(rs.getString("estado"));
        d.setDni(rs.getString("dni"));
        d.setEstudiante(rs.getString("apellidos") + ", " + rs.getString("nombres"));
        d.setSeccionId(rs.getInt("seccion_id"));
        d.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("seccion_nombre"));
        d.setNivel(rs.getString("nivel"));
        d.setGrado(rs.getInt("grado"));
        d.setSeccionNombre(rs.getString("seccion_nombre"));
        d.setEstudianteId(rs.getInt("estudiante_id"));
        d.setApoderado(rs.getString("apoderado"));
        d.setTelefonoApoderado(rs.getString("telefono_apoderado"));
        d.setDocDni(rs.getBoolean("doc_dni"));
        d.setDocPartida(rs.getBoolean("doc_partida"));
        d.setDocCertificado(rs.getBoolean("doc_certificado"));
        d.setObservacion(rs.getString("observacion"));
        return d;
    }

    /** Matrículas de un año, con datos del estudiante y la sección. */
    public List<MatriculaDTO> listarPorAnio(int anio) {
        return consultar(SELECT_DTO + "WHERE m.anio = ? ORDER BY m.id DESC", MatriculaDAO::mapearDTO, anio);
    }

    public MatriculaDTO buscarDTO(int id) {
        return uno(SELECT_DTO + "WHERE m.id = ?", MatriculaDAO::mapearDTO, id);
    }

    public int registrar(Matricula m) {
        return insertar("INSERT INTO matricula(estudiante_id, seccion_id, anio, fecha, estado, doc_dni, doc_partida, "
                + "doc_certificado, observacion) VALUES (?,?,?,?,?,?,?,?,?)",
                m.getEstudianteId(), m.getSeccionId(), m.getAnio(), m.getFecha(), m.getEstado(),
                m.isDocDni(), m.isDocPartida(), m.isDocCertificado(), m.getObservacion());
    }

    /** True si el estudiante ya tiene una matrícula vigente (no anulada) en ese año. */
    public boolean existeActiva(int estudianteId, int anio) {
        return contar("SELECT COUNT(*) FROM matricula WHERE estudiante_id = ? AND anio = ? AND estado <> 'ANULADA'",
                estudianteId, anio) > 0;
    }

    public void anular(int id) {
        ejecutar("UPDATE matricula SET estado = 'ANULADA' WHERE id = ?", id);
    }

    /** Actualiza el checklist del expediente, la observación y el estado de la matrícula. */
    public void actualizarExpediente(int id, boolean dni, boolean partida, boolean certificado, String observacion,
                                     String estado) {
        ejecutar("UPDATE matricula SET doc_dni = ?, doc_partida = ?, doc_certificado = ?, observacion = ?, estado = ? "
                + "WHERE id = ?", dni, partida, certificado, observacion, estado, id);
    }

    /** Traslado interno: cambia la sección de la matrícula (conserva notas, asistencia y pagos). */
    public void cambiarSeccion(int id, int seccionId) {
        ejecutar("UPDATE matricula SET seccion_id = ? WHERE id = ?", seccionId, id);
    }

    /** Promedio de todas las notas de cada matrícula vigente del año (null si aún no tiene notas). */
    public Map<Integer, Double> promediosPorMatricula(int anio) {
        Map<Integer, Double> mapa = new HashMap<>();
        consultar("SELECT m.id, AVG(n.valor) AS prom FROM matricula m LEFT JOIN nota n ON n.matricula_id = m.id "
                + "WHERE m.anio = ? AND m.estado <> 'ANULADA' GROUP BY m.id",
                rs -> { mapa.put(rs.getInt("id"), decimal(rs, "prom")); return null; }, anio);
        return mapa;
    }

    public int contarActivas(int anio) {
        return contar("SELECT COUNT(*) FROM matricula WHERE anio = ? AND estado <> 'ANULADA'", anio);
    }

    /** Sección de una matrícula, o null si no existe. Sirve para validar el alcance de docentes. */
    public Integer seccionDe(int matriculaId) {
        return uno("SELECT seccion_id FROM matricula WHERE id = ?", rs -> rs.getInt(1), matriculaId);
    }

    /** Historial completo de matrículas de un estudiante (más reciente primero). */
    public List<MatriculaDTO> listarPorEstudiante(int estudianteId) {
        return consultar(SELECT_DTO + "WHERE m.estudiante_id = ? ORDER BY m.anio DESC, m.id DESC",
                MatriculaDAO::mapearDTO, estudianteId);
    }
}
