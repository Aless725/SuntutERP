package com.suntur.dao.seguridad;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.seguridad.Usuario;

@Repository
public class UsuarioDAO extends BaseDAO {

    public UsuarioDAO(Conexion cn) {
        super(cn);
    }

    private static Usuario mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setCorreo(rs.getString("correo"));
        u.setPassword(rs.getString("password"));
        u.setRol(rs.getString("rol"));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }

    /** Devuelve el usuario con ese correo o null si no existe. */
    public Usuario buscarPorCorreo(String correo) {
        return uno("SELECT * FROM usuario WHERE correo = ?", UsuarioDAO::mapear, correo);
    }

    public Usuario buscarPorId(int id) {
        return uno("SELECT * FROM usuario WHERE id = ?", UsuarioDAO::mapear, id);
    }

    public List<Usuario> listar() {
        return consultar("SELECT * FROM usuario ORDER BY activo DESC, apellidos, nombres", UsuarioDAO::mapear);
    }

    public int registrar(Usuario u) {
        return insertar("INSERT INTO usuario(nombres, apellidos, correo, password, rol, activo) VALUES (?,?,?,?,?,?)",
                u.getNombres(), u.getApellidos(), u.getCorreo(), u.getPassword(), u.getRol(), u.isActivo());
    }

    /** Actualiza datos; si passwordCodificada es null, la contraseña no cambia. */
    public void actualizar(Usuario u, String passwordCodificada) {
        if (passwordCodificada == null) {
            ejecutar("UPDATE usuario SET nombres=?, apellidos=?, correo=?, rol=?, activo=? WHERE id=?",
                    u.getNombres(), u.getApellidos(), u.getCorreo(), u.getRol(), u.isActivo(), u.getId());
        } else {
            ejecutar("UPDATE usuario SET nombres=?, apellidos=?, correo=?, password=?, rol=?, activo=? WHERE id=?",
                    u.getNombres(), u.getApellidos(), u.getCorreo(), passwordCodificada, u.getRol(), u.isActivo(), u.getId());
        }
    }

    /** Usuarios activos cuyo rol ve todas las secciones (administradores). */
    public int contarAdminsActivos() {
        return contar("SELECT COUNT(*) FROM usuario u JOIN rol r ON r.codigo = u.rol "
                + "WHERE u.activo = TRUE AND r.total_secciones = TRUE");
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM usuario");
    }

    /** Cuentas activas cuyo rol no ve todas las secciones: son quienes pueden dictar cursos. */
    public List<Usuario> listarAsignables() {
        return consultar("SELECT u.* FROM usuario u JOIN rol r ON r.codigo = u.rol "
                + "WHERE u.activo = TRUE AND r.total_secciones = FALSE ORDER BY u.apellidos, u.nombres",
                UsuarioDAO::mapear);
    }
}
