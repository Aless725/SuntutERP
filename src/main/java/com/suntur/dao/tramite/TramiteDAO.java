package com.suntur.dao.tramite;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.tramite.HistorialTramiteDTO;
import com.suntur.dto.tramite.TramiteDTO;
import com.suntur.model.tramite.TramiteTipo;

@Repository
public class TramiteDAO extends BaseDAO {

    private static final String SELECT = "SELECT t.*, tt.nombre AS tipo_nombre, e.dni, e.apellidos, e.nombres "
            + "FROM tramite t JOIN tramite_tipo tt ON tt.codigo = t.tipo JOIN estudiante e ON e.id = t.estudiante_id ";

    public TramiteDAO(Conexion cn) {
        super(cn);
    }

    // ------------------------------------------------------------------ Tipos
    private static TramiteTipo mapearTipo(ResultSet rs) throws SQLException {
        TramiteTipo t = new TramiteTipo();
        t.setCodigo(rs.getString("codigo"));
        t.setNombre(rs.getString("nombre"));
        t.setDescripcion(rs.getString("descripcion"));
        t.setCosto(rs.getBigDecimal("costo"));
        t.setDiasAtencion(rs.getInt("dias_atencion"));
        t.setActivo(rs.getBoolean("activo"));
        t.setOrden(rs.getInt("orden"));
        return t;
    }

    public List<TramiteTipo> tipos() {
        return consultar("SELECT * FROM tramite_tipo ORDER BY orden, nombre", TramiteDAO::mapearTipo);
    }

    public TramiteTipo tipo(String codigo) {
        return uno("SELECT * FROM tramite_tipo WHERE codigo = ?", TramiteDAO::mapearTipo, codigo);
    }

    public int contarTipos() {
        return contar("SELECT COUNT(*) FROM tramite_tipo");
    }

    public void crearTipo(TramiteTipo t) {
        ejecutar("INSERT INTO tramite_tipo(codigo, nombre, descripcion, costo, dias_atencion, activo, orden) VALUES (?,?,?,?,?,?,?)",
                t.getCodigo(), t.getNombre(), t.getDescripcion(), t.getCosto(), t.getDiasAtencion(), t.isActivo(), t.getOrden());
    }

    public void actualizarTipo(String codigo, String descripcion, BigDecimal costo, int dias, boolean activo) {
        ejecutar("UPDATE tramite_tipo SET descripcion = ?, costo = ?, dias_atencion = ?, activo = ? WHERE codigo = ?",
                descripcion, costo, dias, activo, codigo);
    }

    // ------------------------------------------------------------------ Trámites
    private static TramiteDTO mapear(ResultSet rs) throws SQLException {
        TramiteDTO t = new TramiteDTO();
        t.setId(rs.getInt("id"));
        t.setCodigo(rs.getString("codigo"));
        t.setTipo(rs.getString("tipo"));
        t.setTipoNombre(rs.getString("tipo_nombre"));
        t.setEstudianteId(rs.getInt("estudiante_id"));
        t.setDni(rs.getString("dni"));
        t.setEstudiante(rs.getString("apellidos") + ", " + rs.getString("nombres"));
        t.setSolicitante(rs.getString("solicitante"));
        t.setDetalle(rs.getString("detalle"));
        t.setEstado(rs.getString("estado"));
        t.setCosto(rs.getBigDecimal("costo"));
        t.setPagado(rs.getBoolean("pagado"));
        t.setFechaPago(fecha(rs, "fecha_pago"));
        Timestamp sol = rs.getTimestamp("fecha_solicitud");
        t.setFechaSolicitud(sol == null ? null : sol.toLocalDateTime());
        t.setFechaLimite(fecha(rs, "fecha_limite"));
        Timestamp ent = rs.getTimestamp("fecha_entrega");
        t.setFechaEntrega(ent == null ? null : ent.toLocalDateTime());
        return t;
    }

    /** Lista con filtros opcionales (vacío = sin filtrar); los más recientes primero. */
    public List<TramiteDTO> listar(String estado, String tipo, String texto) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> p = new ArrayList<>();
        if (estado != null && !estado.isBlank()) {
            if ("PENDIENTES".equals(estado)) {
                sql.append("AND t.estado IN ('SOLICITADO','EN_PROCESO','LISTO') ");
            } else {
                sql.append("AND t.estado = ? ");
                p.add(estado);
            }
        }
        if (tipo != null && !tipo.isBlank()) {
            sql.append("AND t.tipo = ? ");
            p.add(tipo);
        }
        if (texto != null && !texto.isBlank()) {
            String like = "%" + texto.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(t.codigo) LIKE ? OR e.dni LIKE ? OR LOWER(e.apellidos) LIKE ? OR LOWER(e.nombres) LIKE ? "
                    + "OR LOWER(t.solicitante) LIKE ?) ");
            p.add(like);
            p.add(like);
            p.add(like);
            p.add(like);
            p.add(like);
        }
        sql.append("ORDER BY t.id DESC");
        return consultar(sql.toString(), TramiteDAO::mapear, p.toArray());
    }

    public TramiteDTO buscar(int id) {
        return uno(SELECT + "WHERE t.id = ?", TramiteDAO::mapear, id);
    }

    public int insertar(String codigo, String tipo, int estudianteId, String solicitante, String detalle, BigDecimal costo,
                        LocalDate limite, int usuarioId) {
        return insertar("INSERT INTO tramite(codigo, tipo, estudiante_id, solicitante, detalle, estado, costo, fecha_limite, creado_por) "
                + "VALUES (?,?,?,?,?,'SOLICITADO',?,?,?)", codigo, tipo, estudianteId, solicitante, detalle, costo, limite, usuarioId);
    }

    /** Siguiente número correlativo del año (TR-2026-0001 -> 1, 2, ...). */
    public int ultimoNumero(int año) {
        int[] max = {0};
        consultar("SELECT codigo FROM tramite WHERE codigo LIKE ?", rs -> {
            try {
                max[0] = Math.max(max[0], Integer.parseInt(rs.getString(1).substring(8)));
            } catch (NumberFormatException | IndexOutOfBoundsException ignorar) {
                // código ajeno al formato: se ignora
            }
            return null;
        }, "TR-" + año + "-%");
        return max[0];
    }

    public void actualizarEstado(int id, String estado) {
        ejecutar("UPDATE tramite SET estado = ? WHERE id = ?", estado, id);
    }

    public void marcarEntregado(int id) {
        ejecutar("UPDATE tramite SET estado = 'ENTREGADO', fecha_entrega = CURRENT_TIMESTAMP WHERE id = ?", id);
    }

    public void actualizarDetalle(int id, String detalle) {
        ejecutar("UPDATE tramite SET detalle = ? WHERE id = ?", detalle, id);
    }

    public void registrarPago(int id, LocalDate fecha) {
        ejecutar("UPDATE tramite SET pagado = TRUE, fecha_pago = ? WHERE id = ?", fecha, id);
    }

    // ------------------------------------------------------------------ Historial y conteos
    public void agregarHistorial(int tramiteId, String estado, String comentario, int usuarioId) {
        ejecutar("INSERT INTO tramite_historial(tramite_id, estado, comentario, usuario_id) VALUES (?,?,?,?)",
                tramiteId, estado, comentario, usuarioId == 0 ? null : usuarioId);
    }

    public List<HistorialTramiteDTO> historial(int tramiteId) {
        return consultar("SELECT h.estado, h.comentario, h.fecha, u.nombres, u.apellidos FROM tramite_historial h "
                + "LEFT JOIN usuario u ON u.id = h.usuario_id WHERE h.tramite_id = ? ORDER BY h.id", rs -> {
            HistorialTramiteDTO h = new HistorialTramiteDTO();
            h.setEstado(rs.getString("estado"));
            h.setComentario(rs.getString("comentario"));
            String n = rs.getString("nombres");
            h.setUsuario(n == null ? "Sistema" : n + " " + rs.getString("apellidos"));
            Timestamp f = rs.getTimestamp("fecha");
            h.setFecha(f == null ? LocalDateTime.now() : f.toLocalDateTime());
            return h;
        }, tramiteId);
    }

    public Map<String, Integer> contarPorEstado() {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (String e : new String[]{"SOLICITADO", "EN_PROCESO", "LISTO", "ENTREGADO", "RECHAZADO"}) {
            m.put(e, 0);
        }
        consultar("SELECT estado, COUNT(*) AS n FROM tramite GROUP BY estado", rs -> {
            m.put(rs.getString("estado"), rs.getInt("n"));
            return null;
        });
        return m;
    }

    public int contarVencidos() {
        return contar("SELECT COUNT(*) FROM tramite WHERE estado IN ('SOLICITADO','EN_PROCESO','LISTO') AND fecha_limite < ?",
                LocalDate.now());
    }
}
