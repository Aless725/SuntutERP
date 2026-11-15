package com.suntur.dao.academico;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.academico.AnioLectivo;

@Repository
public class AnioLectivoDAO extends BaseDAO {

    public AnioLectivoDAO(Conexion cn) {
        super(cn);
    }

    private static AnioLectivo mapear(ResultSet rs) throws SQLException {
        AnioLectivo a = new AnioLectivo();
        a.setAnio(rs.getInt("anio"));
        a.setFechaInicio(fecha(rs, "fecha_inicio"));
        a.setFechaFin(fecha(rs, "fecha_fin"));
        a.setActual(rs.getBoolean("actual"));
        a.setEstado(rs.getString("estado"));
        return a;
    }

    public List<AnioLectivo> listar() {
        return consultar("SELECT * FROM anio_lectivo ORDER BY anio DESC", AnioLectivoDAO::mapear);
    }

    public AnioLectivo buscar(int anio) {
        return uno("SELECT * FROM anio_lectivo WHERE anio = ?", AnioLectivoDAO::mapear, anio);
    }

    /** Año marcado como actual, o null si ninguno lo está. */
    public AnioLectivo actual() {
        return uno("SELECT * FROM anio_lectivo WHERE actual = TRUE", AnioLectivoDAO::mapear);
    }

    public int contar() {
        return contar("SELECT COUNT(*) FROM anio_lectivo");
    }

    public void insertar(AnioLectivo a) {
        ejecutar("INSERT INTO anio_lectivo(anio, fecha_inicio, fecha_fin, actual, estado) VALUES (?,?,?,?,?)",
                a.getAnio(), a.getFechaInicio(), a.getFechaFin(), a.isActual(), a.getEstado());
    }

    public void actualizarFechas(int anio, LocalDate inicio, LocalDate fin) {
        ejecutar("UPDATE anio_lectivo SET fecha_inicio = ?, fecha_fin = ? WHERE anio = ?", inicio, fin, anio);
    }

    public void cambiarEstado(int anio, String estado) {
        ejecutar("UPDATE anio_lectivo SET estado = ? WHERE anio = ?", estado, anio);
    }

    /** Operación compuesta: desmarca el año actual anterior y marca el nuevo, en una sola transacción. */
    public void marcarActual(int anio) {
        enTransaccion(con -> {
            ejecutarEn(con, "UPDATE anio_lectivo SET actual = FALSE WHERE actual = TRUE");
            int filas = ejecutarEn(con, "UPDATE anio_lectivo SET actual = TRUE WHERE anio = ?", anio);
            if (filas != 1) {
                throw new SQLException("El año lectivo " + anio + " no existe.");
            }
            return null;
        });
    }

    public void eliminar(int anio) {
        ejecutar("DELETE FROM anio_lectivo WHERE anio = ?", anio);
    }
}
