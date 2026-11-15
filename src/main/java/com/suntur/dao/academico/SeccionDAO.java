package com.suntur.dao.academico;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dao.CrudDAO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.model.academico.Seccion;

@Repository
public class SeccionDAO extends BaseDAO implements CrudDAO<Seccion> {

    public SeccionDAO(Conexion cn) {
        super(cn);
    }

    private static Seccion mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        Seccion s = new Seccion();
        s.setId(rs.getInt("id"));
        s.setNivel(rs.getString("nivel"));
        s.setGrado(rs.getInt("grado"));
        s.setNombre(rs.getString("nombre"));
        return s;
    }

    @Override
    public List<Seccion> listar() {
        return consultar("SELECT * FROM seccion ORDER BY nivel, grado, nombre", SeccionDAO::mapear);
    }

    @Override
    public Seccion buscarPorId(int id) {
        return uno("SELECT * FROM seccion WHERE id = ?", SeccionDAO::mapear, id);
    }

    @Override
    public int guardar(Seccion s) {
        if (s.getId() == 0) {
            return insertar("INSERT INTO seccion(nivel, grado, nombre) VALUES (?,?,?)",
                    s.getNivel(), s.getGrado(), s.getNombre());
        }
        ejecutar("UPDATE seccion SET nivel=?, grado=?, nombre=? WHERE id=?",
                s.getNivel(), s.getGrado(), s.getNombre(), s.getId());
        return s.getId();
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM seccion");
    }

    private static final int VACANTES_POR_DEFECTO = 30;

    private static SeccionAforoDTO mapearAforo(java.sql.ResultSet rs) throws java.sql.SQLException {
        SeccionAforoDTO d = new SeccionAforoDTO();
        d.setId(rs.getInt("id"));
        d.setNivel(rs.getString("nivel"));
        d.setGrado(rs.getInt("grado"));
        d.setNombre(rs.getString("nombre"));
        d.setVacantes(rs.getInt("vacantes"));
        d.setMatriculados(rs.getInt("matriculados"));
        return d;
    }

    private static final String SELECT_AFORO =
            "SELECT s.id, s.nivel, s.grado, s.nombre, COALESCE(c.vacantes, " + VACANTES_POR_DEFECTO + ") AS vacantes, "
          + "(SELECT COUNT(*) FROM matricula m WHERE m.seccion_id = s.id AND m.anio = ? AND m.estado <> 'ANULADA') AS matriculados "
          + "FROM seccion s LEFT JOIN seccion_config c ON c.seccion_id = s.id ";

    /** Secciones con aforo y matriculados activos del año indicado. */
    public List<SeccionAforoDTO> listarConAforo(int anio) {
        return consultar(SELECT_AFORO + "ORDER BY s.nivel, s.grado, s.nombre", SeccionDAO::mapearAforo, anio);
    }

    public SeccionAforoDTO buscarConAforo(int id, int anio) {
        return uno(SELECT_AFORO + "WHERE s.id = ?", SeccionDAO::mapearAforo, anio, id);
    }

    public boolean existe(String nivel, int grado, String nombre, int excluirId) {
        return contar("SELECT COUNT(*) FROM seccion WHERE nivel = ? AND grado = ? AND nombre = ? AND id <> ?",
                nivel, grado, nombre, excluirId) > 0;
    }

    public int contarMatriculas(int seccionId) {
        return contar("SELECT COUNT(*) FROM matricula WHERE seccion_id = ?", seccionId);
    }

    public int contarAsignaciones(int seccionId) {
        return contar("SELECT COUNT(*) FROM asignacion_docente WHERE seccion_id = ?", seccionId);
    }

    /** Operación compuesta: sección + su aforo (si falla una, no queda ninguna). */
    public int crearConVacantes(Seccion s, int vacantes) {
        return enTransaccion(con -> {
            int id = insertarEn(con, "INSERT INTO seccion(nivel, grado, nombre) VALUES (?,?,?)",
                    s.getNivel(), s.getGrado(), s.getNombre());
            ejecutarEn(con, "INSERT INTO seccion_config(seccion_id, vacantes) VALUES (?,?)", id, vacantes);
            return id;
        });
    }

    /** Operación compuesta: crea varias secciones con el mismo aforo (todo o nada). */
    public int crearVarias(List<Seccion> secciones, int vacantes) {
        return enTransaccion(con -> {
            for (Seccion s : secciones) {
                int id = insertarEn(con, "INSERT INTO seccion(nivel, grado, nombre) VALUES (?,?,?)",
                        s.getNivel(), s.getGrado(), s.getNombre());
                ejecutarEn(con, "INSERT INTO seccion_config(seccion_id, vacantes) VALUES (?,?)", id, vacantes);
            }
            return secciones.size();
        });
    }

    /** Actualiza datos de la sección y su aforo en una sola transacción. */
    public void actualizarConVacantes(Seccion s, int vacantes) {
        enTransaccion(con -> {
            ejecutarEn(con, "UPDATE seccion SET nivel=?, grado=?, nombre=? WHERE id=?",
                    s.getNivel(), s.getGrado(), s.getNombre(), s.getId());
            int filas = ejecutarEn(con, "UPDATE seccion_config SET vacantes=? WHERE seccion_id=?", vacantes, s.getId());
            if (filas == 0) {
                ejecutarEn(con, "INSERT INTO seccion_config(seccion_id, vacantes) VALUES (?,?)", s.getId(), vacantes);
            }
            return null;
        });
    }

    public void eliminar(int id) {
        ejecutar("DELETE FROM seccion WHERE id = ?", id);
    }

    public int vacantesDe(int seccionId) {
        Integer v = uno("SELECT vacantes FROM seccion_config WHERE seccion_id = ?", rs -> rs.getInt(1), seccionId);
        return v == null ? VACANTES_POR_DEFECTO : v;
    }

    public int contarMatriculasActivas(int seccionId, int anio) {
        return contar("SELECT COUNT(*) FROM matricula WHERE seccion_id = ? AND anio = ? AND estado <> 'ANULADA'",
                seccionId, anio);
    }
}
