package com.suntur.dao.estudiante;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dao.CrudDAO;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.model.estudiante.Estudiante;

@Repository
public class EstudianteDAO extends BaseDAO implements CrudDAO<Estudiante> {

    public EstudianteDAO(Conexion cn) {
        super(cn);
    }

    private static Estudiante mapear(ResultSet rs) throws SQLException {
        Estudiante e = new Estudiante();
        e.setId(rs.getInt("id"));
        e.setDni(rs.getString("dni"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidos(rs.getString("apellidos"));
        e.setFechaNacimiento(fecha(rs, "fecha_nacimiento"));
        e.setDireccion(rs.getString("direccion"));
        e.setApoderado(rs.getString("apoderado"));
        e.setTelefonoApoderado(rs.getString("telefono_apoderado"));
        e.setEstado(rs.getString("estado"));
        return e;
    }

    private static EstudianteListaDTO mapearLista(ResultSet rs) throws SQLException {
        EstudianteListaDTO d = new EstudianteListaDTO();
        d.setId(rs.getInt("id"));
        d.setDni(rs.getString("dni"));
        d.setNombres(rs.getString("nombres"));
        d.setApellidos(rs.getString("apellidos"));
        d.setApoderado(rs.getString("apoderado"));
        d.setTelefonoApoderado(rs.getString("telefono_apoderado"));
        d.setEstado(rs.getString("estado"));
        d.setSeccionId(entero(rs, "seccion_id"));
        if (d.getSeccionId() != null) {
            d.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("seccion_nombre"));
        }
        return d;
    }

    @Override
    public List<Estudiante> listar() {
        return buscar("");
    }

    /** Busca estudiantes activos por DNI, nombres o apellidos. */
    public List<Estudiante> buscar(String texto) {
        String like = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        return consultar("SELECT * FROM estudiante WHERE estado = 'ACTIVO' "
                + "AND (dni LIKE ? OR LOWER(nombres) LIKE ? OR LOWER(apellidos) LIKE ?) "
                + "ORDER BY apellidos, nombres", EstudianteDAO::mapear, like, like, like);
    }

    /**
     * Listado con filtros para el año indicado. Solo estudiantes activos.
     * 
     * @param estado     ACTIVO, INACTIVO o cualquier otro valor para ver todos
     * @param seccionId  si no es null, solo alumnos matriculados en esa sección ese
     *                   año
     * @param cursoId    si no es null, solo alumnos con notas registradas en ese
     *                   curso ese año
     * @param permitidas secciones visibles para el usuario; null = todas
     */
    public List<EstudianteListaDTO> listarFiltrado(String texto, String estado, int año, Integer seccionId,
            Integer cursoId, Collection<Integer> permitidas) {
        StringBuilder sql = new StringBuilder(
                "SELECT e.id, e.dni, e.nombres, e.apellidos, e.apoderado, e.telefono_apoderado, e.estado, "
                        + "s.id AS seccion_id, s.nivel, s.grado, s.nombre AS seccion_nombre "
                        + "FROM estudiante e "
                        + "LEFT JOIN matricula m ON m.estudiante_id = e.id AND m.anio = ? AND m.estado <> 'ANULADA' "
                        + "LEFT JOIN seccion s ON s.id = m.seccion_id "
                        + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        params.add(año);
        if ("ACTIVO".equals(estado) || "INACTIVO".equals(estado)) {
            sql.append("AND e.estado = ? ");
            params.add(estado);
        }
        if (texto != null && !texto.isBlank()) {
            String like = "%" + texto.trim().toLowerCase() + "%";
            sql.append("AND (e.dni LIKE ? OR LOWER(e.nombres) LIKE ? OR LOWER(e.apellidos) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (seccionId != null) {
            sql.append("AND s.id = ? ");
            params.add(seccionId);
        }
        if (cursoId != null) {
            sql.append("AND EXISTS (SELECT 1 FROM matricula m2 JOIN nota n ON n.matricula_id = m2.id "
                    + "WHERE m2.estudiante_id = e.id AND m2.anio = ? AND n.curso_id = ?) ");
            params.add(año);
            params.add(cursoId);
        }
        if (permitidas != null) {
            if (permitidas.isEmpty()) {
                return new ArrayList<>();
            }
            sql.append("AND s.id IN (").append(String.join(",", Collections.nCopies(permitidas.size(), "?")))
                    .append(") ");
            params.addAll(permitidas);
        }
        sql.append("ORDER BY e.apellidos, e.nombres");
        return consultar(sql.toString(), EstudianteDAO::mapearLista, params.toArray());
    }

    @Override
    public Estudiante buscarPorId(int id) {
        return uno("SELECT * FROM estudiante WHERE id = ?", EstudianteDAO::mapear, id);
    }

    public Estudiante buscarPorDni(String dni) {
        return uno("SELECT * FROM estudiante WHERE dni = ?", EstudianteDAO::mapear, dni);
    }

    /** True si ya existe otro estudiante (distinto de excluirId) con ese DNI. */
    public boolean existeDni(String dni, int excluirId) {
        return contar("SELECT COUNT(*) FROM estudiante WHERE dni = ? AND id <> ?", dni, excluirId) > 0;
    }

    @Override
    public int guardar(Estudiante e) {
        if (e.getId() == 0) {
            return insertar("INSERT INTO estudiante(dni, nombres, apellidos, fecha_nacimiento, direccion, "
                    + "apoderado, telefono_apoderado, estado) VALUES (?,?,?,?,?,?,?,'ACTIVO')",
                    e.getDni(), e.getNombres(), e.getApellidos(), e.getFechaNacimiento(), e.getDireccion(),
                    e.getApoderado(), e.getTelefonoApoderado());
        }
        ejecutar("UPDATE estudiante SET dni=?, nombres=?, apellidos=?, fecha_nacimiento=?, direccion=?, "
                + "apoderado=?, telefono_apoderado=? WHERE id=?",
                e.getDni(), e.getNombres(), e.getApellidos(), e.getFechaNacimiento(), e.getDireccion(),
                e.getApoderado(), e.getTelefonoApoderado(), e.getId());
        return e.getId();
    }

    /** Baja lógica: se conserva el historial de matrículas y notas. */
    public void desactivar(int id) {
        ejecutar("UPDATE estudiante SET estado = 'INACTIVO' WHERE id = ?", id);
    }

    /** Revierte la baja lógica. */
    public void reactivar(int id) {
        ejecutar("UPDATE estudiante SET estado = 'ACTIVO' WHERE id = ?", id);
    }
}
