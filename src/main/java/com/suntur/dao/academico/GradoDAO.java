package com.suntur.dao.academico;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.academico.Grado;

@Repository
public class GradoDAO extends BaseDAO {

    public GradoDAO(Conexion cn) {
        super(cn);
    }

    private static Grado mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        Grado g = new Grado();
        g.setId(rs.getInt("id"));
        g.setNivel(rs.getString("nivel"));
        g.setNumero(rs.getInt("numero"));
        return g;
    }

    public List<Grado> listar() {
        return consultar("SELECT * FROM grado ORDER BY nivel, numero", GradoDAO::mapear);
    }

    public Grado buscar(int id) {
        return uno("SELECT * FROM grado WHERE id = ?", GradoDAO::mapear, id);
    }

    public boolean existe(String nivel, int numero) {
        return contar("SELECT COUNT(*) FROM grado WHERE nivel = ? AND numero = ?", nivel, numero) > 0;
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM grado");
    }

    public int insertar(String nivel, int numero) {
        return insertar("INSERT INTO grado(nivel, numero) VALUES (?,?)", nivel, numero);
    }

    public void eliminar(int id) {
        ejecutar("DELETE FROM grado WHERE id = ?", id);
    }

    /** Secciones que existen en el grado (para impedir borrarlo con datos). */
    public int contarSecciones(String nivel, int numero) {
        return contar("SELECT COUNT(*) FROM seccion WHERE nivel = ? AND grado = ?", nivel, numero);
    }
}
