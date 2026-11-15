package com.suntur.dao.reporte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.dto.reporte.ResumenDTO;

/** Consultas agregadas para el tablero y los reportes. */
@Repository
public class ReporteDAO extends BaseDAO {

    public ReporteDAO(Conexion cn) {
        super(cn);
    }

    public ResumenDTO resumen(int año, LocalDate hoy) {
        ResumenDTO r = new ResumenDTO();
        r.setEstudiantes(contar("SELECT COUNT(*) FROM estudiante WHERE estado = 'ACTIVO'"));
        r.setMatriculas(contar("SELECT COUNT(*) FROM matricula WHERE anio = ? AND estado <> 'ANULADA'", año));
        r.setUsuarios(contar("SELECT COUNT(*) FROM usuario WHERE activo = TRUE"));
        r.setPagosPendientesCantidad(contar(
                "SELECT COUNT(*) FROM pago p JOIN matricula m ON m.id = p.matricula_id "
              + "WHERE m.anio = ? AND p.estado = 'PENDIENTE'", año));
        r.setPagosPendientes(sumaPagos(año, "PENDIENTE"));
        r.setPagosCobrados(sumaPagos(año, "PAGADO"));
        r.setPresentesHoy(asistenciaDelDia(año, hoy, "P"));
        r.setTardanzasHoy(asistenciaDelDia(año, hoy, "T"));
        r.setFaltasHoy(asistenciaDelDia(año, hoy, "F"));
        r.setMatriculasEnRevision(contar("SELECT COUNT(*) FROM matricula WHERE anio = ? AND estado = 'EN_REVISION'", año));
        r.setMatriculasObservadas(contar("SELECT COUNT(*) FROM matricula WHERE anio = ? AND estado = 'OBSERVADA'", año));
        r.setExpedientesIncompletos(contar("SELECT COUNT(*) FROM matricula WHERE anio = ? AND estado <> 'ANULADA' "
                + "AND (doc_dni = FALSE OR doc_partida = FALSE OR doc_certificado = FALSE)", año));
        return r;
    }

    private BigDecimal sumaPagos(int año, String estado) {
        BigDecimal total = uno(
                "SELECT COALESCE(SUM(p.monto), 0) FROM pago p JOIN matricula m ON m.id = p.matricula_id "
              + "WHERE m.anio = ? AND p.estado = ?",
                rs -> rs.getBigDecimal(1), año, estado);
        return total == null ? BigDecimal.ZERO : total;
    }

    private int asistenciaDelDia(int año, LocalDate fecha, String estado) {
        return contar("SELECT COUNT(*) FROM asistencia a JOIN matricula m ON m.id = a.matricula_id "
                + "WHERE m.anio = ? AND a.fecha = ? AND a.estado = ?", año, fecha, estado);
    }

    /** Promedio de todas las notas registradas por sección. */
    public List<PromedioSeccionDTO> promediosPorSeccion(int año) {
        return consultar(
                "SELECT s.nivel, s.grado, s.nombre, COUNT(DISTINCT m.id) AS alumnos, AVG(n.valor) AS promedio "
              + "FROM seccion s "
              + "JOIN matricula m ON m.seccion_id = s.id AND m.anio = ? AND m.estado <> 'ANULADA' "
              + "LEFT JOIN nota n ON n.matricula_id = m.id "
              + "GROUP BY s.id, s.nivel, s.grado, s.nombre "
              + "ORDER BY s.nivel, s.grado, s.nombre",
                rs -> {
                    PromedioSeccionDTO d = new PromedioSeccionDTO();
                    d.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("nombre"));
                    d.setAlumnos(rs.getInt("alumnos"));
                    d.setPromedio(decimal(rs, "promedio"));
                    return d;
                }, año);
    }
}
