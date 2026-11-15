package com.suntur.dao.docente;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.docente.DocenteDTO;

@Repository
public class PerfilDocenteDAO extends BaseDAO {

    private static final String SELECT_DOCENTE =
            "SELECT u.id, u.nombres, u.apellidos, u.correo, u.rol, u.activo, "
          + "p.dni, p.telefono, p.especialidad, p.fecha_ingreso, p.direccion, p.condicion, p.titulo, "
          + "(SELECT COUNT(*) FROM docente_seccion d WHERE d.usuario_id = u.id) AS n_secciones "
          + "FROM usuario u LEFT JOIN perfil_docente p ON p.usuario_id = u.id ";

    public PerfilDocenteDAO(Conexion cn) {
        super(cn);
    }

    private static DocenteDTO mapear(ResultSet rs) throws SQLException {
        DocenteDTO d = new DocenteDTO();
        d.setId(rs.getInt("id"));
        d.setNombres(rs.getString("nombres"));
        d.setApellidos(rs.getString("apellidos"));
        d.setCorreo(rs.getString("correo"));
        d.setRol(rs.getString("rol"));
        d.setActivo(rs.getBoolean("activo"));
        d.setDni(rs.getString("dni"));
        d.setTelefono(rs.getString("telefono"));
        d.setEspecialidad(rs.getString("especialidad"));
        d.setFechaIngreso(fecha(rs, "fecha_ingreso"));
        d.setDireccion(rs.getString("direccion"));
        d.setCondicion(rs.getString("condicion"));
        d.setTitulo(rs.getString("titulo"));
        d.setNumSecciones(rs.getInt("n_secciones"));
        return d;
    }

    public List<DocenteDTO> listar() {
        return consultar(SELECT_DOCENTE + "ORDER BY u.activo DESC, u.apellidos, u.nombres", PerfilDocenteDAO::mapear);
    }

    public DocenteDTO buscar(int usuarioId) {
        return uno(SELECT_DOCENTE + "WHERE u.id = ?", PerfilDocenteDAO::mapear, usuarioId);
    }

    public boolean existeDni(String dni, int usuarioId) {
        return contar("SELECT COUNT(*) FROM perfil_docente WHERE dni = ? AND usuario_id <> ?", dni, usuarioId) > 0;
    }

    /** Inserta o actualiza el perfil (clave: usuario). */
    public void guardar(int usuarioId, String dni, String telefono, String especialidad,
                        LocalDate fechaIngreso, String direccion, String condicion, String titulo) {
        int filas = ejecutar("UPDATE perfil_docente SET dni=?, telefono=?, especialidad=?, fecha_ingreso=?, "
                + "direccion=?, condicion=?, titulo=? WHERE usuario_id=?", dni, telefono, especialidad, fechaIngreso, direccion,
                condicion, titulo, usuarioId);
        if (filas == 0) {
            ejecutar("INSERT INTO perfil_docente(usuario_id, dni, telefono, especialidad, fecha_ingreso, direccion, condicion, titulo) "
                    + "VALUES (?,?,?,?,?,?,?,?)", usuarioId, dni, telefono, especialidad, fechaIngreso, direccion, condicion, titulo);
        }
    }
}
