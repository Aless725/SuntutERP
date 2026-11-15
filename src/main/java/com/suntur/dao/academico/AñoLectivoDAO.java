package com.suntur.dao.academico;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.academico.AñoLectivo;

@Repository
public class AñoLectivoDAO extends BaseDAO {

    public AñoLectivoDAO(Conexion cn) {
        super(cn);
    }

    private static AñoLectivo mapear(ResultSet rs) throws SQLException {
        AñoLectivo a = new AñoLectivo();
        a.setAño(rs.getInt("anio"));
        a.setFechaInicio(fecha(rs, "fecha_inicio"));
        a.setFechaFin(fecha(rs, "fecha_fin"));
        a.setActual(rs.getBoolean("actual"));
        a.setEstado(rs.getString("estado"));
        return a;
    }

    public List<AñoLectivo> listar() {
        return consultar("SELECT * FROM anio_lectivo ORDER BY anio DESC", AñoLectivoDAO::mapear);
    }

    public AñoLectivo buscar(int año) {
        return uno("SELECT * FROM anio_lectivo WHERE anio = ?", AñoLectivoDAO::mapear, año);
    }

    /** Año marcado como actual, o null si ninguno lo está. */
    public AñoLectivo actual() {
        return uno("SELECT * FROM anio_lectivo WHERE actual = TRUE", AñoLectivoDAO::mapear);
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM anio_lectivo");
    }

    public void insertar(AñoLectivo a) {
        ejecutar("INSERT INTO anio_lectivo(anio, fecha_inicio, fecha_fin, actual, estado) VALUES (?,?,?,?,?)",
                a.getAño(), a.getFechaInicio(), a.getFechaFin(), a.isActual(), a.getEstado());
    }

    public void actualizarFechas(int año, LocalDate inicio, LocalDate fin) {
        ejecutar("UPDATE anio_lectivo SET fecha_inicio = ?, fecha_fin = ? WHERE anio = ?", inicio, fin, año);
    }

    public void cambiarEstado(int año, String estado) {
        ejecutar("UPDATE anio_lectivo SET estado = ? WHERE anio = ?", estado, año);
    }

    /** Operación compuesta: desmarca el año actual anterior y marca el nuevo, en una sola transacción. */
    public void marcarActual(int año) {
        enTransaccion(con -> {
            ejecutarEn(con, "UPDATE anio_lectivo SET actual = FALSE WHERE actual = TRUE");
            int filas = ejecutarEn(con, "UPDATE anio_lectivo SET actual = TRUE WHERE anio = ?", año);
            if (filas != 1) {
                throw new SQLException("El año lectivo " + año + " no existe.");
            }
            return null;
        });
    }

    public void eliminar(int año) {
        ejecutar("DELETE FROM anio_lectivo WHERE anio = ?", año);
    }
}
