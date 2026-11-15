package com.suntur.dao.seguridad;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.seguridad.Rol;

@Repository
public class RolDAO extends BaseDAO {

    public RolDAO(Conexion cn) {
        super(cn);
    }

    private static Rol mapear(ResultSet rs) throws SQLException {
        Rol r = new Rol();
        r.setCodigo(rs.getString("codigo"));
        r.setNombre(rs.getString("nombre"));
        r.setDescripcion(rs.getString("descripcion"));
        r.setTotalSecciones(rs.getBoolean("total_secciones"));
        r.setSistema(rs.getBoolean("sistema"));
        return r;
    }

    public List<Rol> listar() {
        return consultar("SELECT * FROM rol ORDER BY sistema DESC, nombre", RolDAO::mapear);
    }

    public Rol buscar(String codigo) {
        return uno("SELECT * FROM rol WHERE codigo = ?", RolDAO::mapear, codigo);
    }

    /** Permisos del rol: módulo -> LECTURA | EDICION. Vacío si el rol no existe. */
    public Map<String, String> permisos(String codigo) {
        Map<String, String> mapa = new LinkedHashMap<>();
        consultar("SELECT modulo, nivel FROM rol_permiso WHERE rol_codigo = ?", rs -> {
            mapa.put(rs.getString("modulo"), rs.getString("nivel"));
            return null;
        }, codigo);
        return mapa;
    }

    public void guardar(Rol r, boolean nuevo) {
        if (nuevo) {
            ejecutar("INSERT INTO rol(codigo, nombre, descripcion, total_secciones, sistema) VALUES (?,?,?,?,FALSE)",
                    r.getCodigo(), r.getNombre(), r.getDescripcion(), r.isTotalSecciones());
        } else {
            ejecutar("UPDATE rol SET nombre=?, descripcion=?, total_secciones=? WHERE codigo=?",
                    r.getNombre(), r.getDescripcion(), r.isTotalSecciones(), r.getCodigo());
        }
    }

    public void reemplazarPermisos(String codigo, Map<String, String> permisos) {
        ejecutar("DELETE FROM rol_permiso WHERE rol_codigo = ?", codigo);
        for (Map.Entry<String, String> e : permisos.entrySet()) {
            ejecutar("INSERT INTO rol_permiso(rol_codigo, modulo, nivel) VALUES (?,?,?)", codigo, e.getKey(), e.getValue());
        }
    }

    /** Cantidad de usuarios por rol (solo roles con al menos un usuario). */
    public Map<String, Integer> usuariosPorRol() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        consultar("SELECT rol, COUNT(*) AS n FROM usuario GROUP BY rol", rs -> {
            mapa.put(rs.getString("rol"), rs.getInt("n"));
            return null;
        });
        return mapa;
    }

    public void eliminar(String codigo) {
        ejecutar("DELETE FROM rol_permiso WHERE rol_codigo = ?", codigo);
        ejecutar("DELETE FROM rol WHERE codigo = ? AND sistema = FALSE", codigo);
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM rol");
    }
}
