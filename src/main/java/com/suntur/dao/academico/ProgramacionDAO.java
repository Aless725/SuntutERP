package com.suntur.dao.academico;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.academico.SesionClase;
import com.suntur.model.academico.UnidadAprendizaje;

/** Programación curricular: unidades de aprendizaje y sesiones semanales de cada curso. */
@Repository
public class ProgramacionDAO extends BaseDAO {

    public ProgramacionDAO(Conexion cn) {
        super(cn);
    }

    private static UnidadAprendizaje mapearUnidad(ResultSet rs) throws SQLException {
        UnidadAprendizaje u = new UnidadAprendizaje();
        u.setId(rs.getInt("id"));
        u.setAño(rs.getInt("anio"));
        u.setCursoId(rs.getInt("curso_id"));
        u.setNumero(rs.getInt("numero"));
        u.setTitulo(rs.getString("titulo"));
        u.setDescripcion(rs.getString("descripcion"));
        u.setBimestre(rs.getInt("bimestre"));
        return u;
    }

    private static SesionClase mapearSesion(ResultSet rs) throws SQLException {
        SesionClase s = new SesionClase();
        s.setId(rs.getInt("id"));
        s.setAño(rs.getInt("anio"));
        s.setCursoId(rs.getInt("curso_id"));
        s.setSemana(rs.getInt("semana"));
        s.setNumero(rs.getInt("numero"));
        s.setTitulo(rs.getString("titulo"));
        s.setUnidadId(entero(rs, "unidad_id"));
        return s;
    }

    /** Todas las unidades del año con su curso y la cantidad de sesiones y tareas asociadas. */
    public List<com.suntur.dto.academico.UnidadResumenDTO> resumenUnidades(int año) {
        return consultar("SELECT u.id, u.curso_id, c.nombre AS curso, u.numero, u.titulo, u.descripcion, u.bimestre, "
                + "(SELECT COUNT(*) FROM sesion_clase s WHERE s.unidad_id = u.id) AS n_sesiones, "
                + "(SELECT COUNT(*) FROM tarea t WHERE t.unidad_id = u.id) AS n_tareas "
                + "FROM unidad_aprendizaje u JOIN curso c ON c.id = u.curso_id WHERE u.anio = ? "
                + "ORDER BY c.nombre, u.numero", rs -> {
            com.suntur.dto.academico.UnidadResumenDTO d = new com.suntur.dto.academico.UnidadResumenDTO();
            d.setId(rs.getInt("id"));
            d.setCursoId(rs.getInt("curso_id"));
            d.setCurso(rs.getString("curso"));
            d.setNumero(rs.getInt("numero"));
            d.setTitulo(rs.getString("titulo"));
            d.setDescripcion(rs.getString("descripcion"));
            d.setBimestre(rs.getInt("bimestre"));
            d.setSesiones(rs.getInt("n_sesiones"));
            d.setTareas(rs.getInt("n_tareas"));
            return d;
        }, año);
    }

    // ------------------------------------------------------------------ Unidades
    public List<UnidadAprendizaje> listarUnidades(int año, int cursoId) {
        return consultar("SELECT * FROM unidad_aprendizaje WHERE anio = ? AND curso_id = ? ORDER BY numero",
                ProgramacionDAO::mapearUnidad, año, cursoId);
    }

    public UnidadAprendizaje buscarUnidad(int id) {
        return uno("SELECT * FROM unidad_aprendizaje WHERE id = ?", ProgramacionDAO::mapearUnidad, id);
    }

    public int siguienteNumeroUnidad(int año, int cursoId) {
        return contar("SELECT COALESCE(MAX(numero), 0) + 1 FROM unidad_aprendizaje WHERE anio = ? AND curso_id = ?", año, cursoId);
    }

    public boolean existeNumeroUnidad(int año, int cursoId, int numero, int excluirId) {
        return contar("SELECT COUNT(*) FROM unidad_aprendizaje WHERE anio = ? AND curso_id = ? AND numero = ? AND id <> ?",
                año, cursoId, numero, excluirId) > 0;
    }

    public int guardarUnidad(UnidadAprendizaje u) {
        if (u.getId() == 0) {
            return insertar("INSERT INTO unidad_aprendizaje(anio, curso_id, numero, titulo, descripcion, bimestre) VALUES (?,?,?,?,?,?)",
                    u.getAño(), u.getCursoId(), u.getNumero(), u.getTitulo(), u.getDescripcion(), u.getBimestre());
        }
        ejecutar("UPDATE unidad_aprendizaje SET numero = ?, titulo = ?, descripcion = ?, bimestre = ? WHERE id = ?",
                u.getNumero(), u.getTitulo(), u.getDescripcion(), u.getBimestre(), u.getId());
        return u.getId();
    }

    public void eliminarUnidad(int id) {
        ejecutar("DELETE FROM unidad_aprendizaje WHERE id = ?", id);
    }

    public int contarTareasDeUnidad(int unidadId) {
        return contar("SELECT COUNT(*) FROM tarea WHERE unidad_id = ?", unidadId);
    }

    // ------------------------------------------------------------------ Sesiones
    public List<SesionClase> listarSesiones(int año, int cursoId) {
        return consultar("SELECT * FROM sesion_clase WHERE anio = ? AND curso_id = ? ORDER BY semana, numero",
                ProgramacionDAO::mapearSesion, año, cursoId);
    }

    /** Guarda (o borra, si el título viene vacío) todas las sesiones indicadas en una sola transacción. */
    public void guardarSesiones(int año, int cursoId, List<SesionClase> sesiones) {
        enTransaccion(con -> {
            for (SesionClase s : sesiones) {
                if (s.getTitulo() == null || s.getTitulo().isBlank()) {
                    ejecutarEn(con, "DELETE FROM sesion_clase WHERE anio = ? AND curso_id = ? AND semana = ? AND numero = ?",
                            año, cursoId, s.getSemana(), s.getNumero());
                    continue;
                }
                int filas = ejecutarEn(con,
                        "UPDATE sesion_clase SET titulo = ?, unidad_id = ? WHERE anio = ? AND curso_id = ? AND semana = ? AND numero = ?",
                        s.getTitulo(), s.getUnidadId(), año, cursoId, s.getSemana(), s.getNumero());
                if (filas == 0) {
                    ejecutarEn(con, "INSERT INTO sesion_clase(anio, curso_id, semana, numero, titulo, unidad_id) VALUES (?,?,?,?,?,?)",
                            año, cursoId, s.getSemana(), s.getNumero(), s.getTitulo(), s.getUnidadId());
                }
            }
            return null;
        });
    }
}
