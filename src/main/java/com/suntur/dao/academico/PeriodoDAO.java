package com.suntur.dao.academico;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.academico.Periodo;

/** Periodos (bimestres) de cada año lectivo. */
@Repository
public class PeriodoDAO extends BaseDAO {

    public PeriodoDAO(Conexion cn) {
        super(cn);
    }

    private static Periodo mapear(ResultSet rs) throws SQLException {
        Periodo p = new Periodo();
        p.setAño(rs.getInt("anio"));
        p.setNumero(rs.getInt("numero"));
        p.setNombre(rs.getString("nombre"));
        p.setFechaInicio(fecha(rs, "fecha_inicio"));
        p.setFechaFin(fecha(rs, "fecha_fin"));
        p.setEstado(rs.getString("estado"));
        return p;
    }

    public List<Periodo> listar(int año) {
        return consultar("SELECT * FROM periodo WHERE anio = ? ORDER BY numero", PeriodoDAO::mapear, año);
    }

    public Periodo buscar(int año, int numero) {
        return uno("SELECT * FROM periodo WHERE anio = ? AND numero = ?", PeriodoDAO::mapear, año, numero);
    }

    /** Inserta los periodos juntos: si falla uno no queda ninguno. */
    public void insertarTodos(List<Periodo> periodos) {
        enTransaccion(con -> {
            for (Periodo p : periodos) {
                ejecutarEn(con, "INSERT INTO periodo(anio, numero, nombre, fecha_inicio, fecha_fin, estado) VALUES (?,?,?,?,?,?)",
                        p.getAño(), p.getNumero(), p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getEstado());
            }
            return null;
        });
    }

    /** Actualiza nombre y fechas de todos los periodos de un año en una sola transacción. */
    public void actualizarTodos(List<Periodo> periodos) {
        enTransaccion(con -> {
            for (Periodo p : periodos) {
                ejecutarEn(con, "UPDATE periodo SET nombre = ?, fecha_inicio = ?, fecha_fin = ? WHERE anio = ? AND numero = ?",
                        p.getNombre(), p.getFechaInicio(), p.getFechaFin(), p.getAño(), p.getNumero());
            }
            return null;
        });
    }

    public void cambiarEstado(int año, int numero, String estado) {
        ejecutar("UPDATE periodo SET estado = ? WHERE anio = ? AND numero = ?", estado, año, numero);
    }
}
