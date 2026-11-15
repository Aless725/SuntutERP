package com.suntur.dao.academico;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dao.CrudDAO;
import com.suntur.model.academico.Curso;

@Repository
public class CursoDAO extends BaseDAO implements CrudDAO<Curso> {

    public CursoDAO(Conexion cn) {
        super(cn);
    }

    private static Curso mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        Curso c = new Curso();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        return c;
    }

    @Override
    public List<Curso> listar() {
        return consultar("SELECT * FROM curso ORDER BY nombre", CursoDAO::mapear);
    }

    @Override
    public Curso buscarPorId(int id) {
        return uno("SELECT * FROM curso WHERE id = ?", CursoDAO::mapear, id);
    }

    @Override
    public int guardar(Curso c) {
        if (c.getId() == 0) {
            return insertar("INSERT INTO curso(nombre) VALUES (?)", c.getNombre());
        }
        ejecutar("UPDATE curso SET nombre=? WHERE id=?", c.getNombre(), c.getId());
        return c.getId();
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM curso");
    }

    public boolean existeNombre(String nombre, int excluirId) {
        return contar("SELECT COUNT(*) FROM curso WHERE LOWER(nombre) = LOWER(?) AND id <> ?", nombre, excluirId) > 0;
    }

    /** Notas, asignaciones, tareas y programación que dependen del curso (para impedir borrarlo con datos). */
    public int contarUso(int cursoId) {
        return contar("SELECT COUNT(*) FROM nota WHERE curso_id = ?", cursoId)
             + contar("SELECT COUNT(*) FROM asignacion_docente WHERE curso_id = ?", cursoId)
             + contar("SELECT COUNT(*) FROM tarea WHERE curso_id = ?", cursoId)
             + contar("SELECT COUNT(*) FROM unidad_aprendizaje WHERE curso_id = ?", cursoId)
             + contar("SELECT COUNT(*) FROM sesion_clase WHERE curso_id = ?", cursoId);
    }

    public void eliminar(int id) {
        ejecutar("DELETE FROM curso WHERE id = ?", id);
    }
}
