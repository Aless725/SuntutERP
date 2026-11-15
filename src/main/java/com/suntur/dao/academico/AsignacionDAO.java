package com.suntur.dao.academico;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;

/** Asignación de docentes a curso + sección por año lectivo, y sus franjas horarias. */
@Repository
public class AsignacionDAO extends BaseDAO {

    private static final String SELECT_ASIGNACION =
            "SELECT a.id, a.anio, a.usuario_id, u.apellidos AS u_ape, u.nombres AS u_nom, a.seccion_id, "
          + "s.nivel, s.grado, s.nombre AS s_nom, a.curso_id, c.nombre AS curso, a.horas_semanales, "
          + "(SELECT COUNT(*) FROM asignacion_horario h WHERE h.asignacion_id = a.id) AS bloques "
          + "FROM asignacion_docente a "
          + "JOIN usuario u ON u.id = a.usuario_id "
          + "JOIN seccion s ON s.id = a.seccion_id "
          + "JOIN curso c ON c.id = a.curso_id ";

    private static final String SELECT_BLOQUE =
            "SELECT h.id, h.asignacion_id, h.dia, h.hora_inicio, h.hora_fin, a.usuario_id, a.seccion_id, "
          + "c.nombre AS curso, s.nivel, s.grado, s.nombre AS s_nom "
          + "FROM asignacion_horario h "
          + "JOIN asignacion_docente a ON a.id = h.asignacion_id "
          + "JOIN curso c ON c.id = a.curso_id "
          + "JOIN seccion s ON s.id = a.seccion_id ";

    public AsignacionDAO(Conexion cn) {
        super(cn);
    }

    private static AsignacionDTO mapear(ResultSet rs) throws SQLException {
        AsignacionDTO d = new AsignacionDTO();
        d.setId(rs.getInt("id"));
        d.setAño(rs.getInt("anio"));
        d.setUsuarioId(rs.getInt("usuario_id"));
        d.setDocente(rs.getString("u_ape") + ", " + rs.getString("u_nom"));
        d.setSeccionId(rs.getInt("seccion_id"));
        d.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("s_nom"));
        d.setCursoId(rs.getInt("curso_id"));
        d.setCurso(rs.getString("curso"));
        d.setHorasSemanales(rs.getInt("horas_semanales"));
        d.setBloques(rs.getInt("bloques"));
        return d;
    }

    private static BloqueHorarioDTO mapearBloque(ResultSet rs) throws SQLException {
        BloqueHorarioDTO b = new BloqueHorarioDTO();
        b.setId(rs.getInt("id"));
        b.setAsignacionId(rs.getInt("asignacion_id"));
        b.setDia(rs.getInt("dia"));
        b.setInicio(hora(rs, "hora_inicio"));
        b.setFin(hora(rs, "hora_fin"));
        b.setUsuarioId(rs.getInt("usuario_id"));
        b.setSeccionId(rs.getInt("seccion_id"));
        b.setCurso(rs.getString("curso"));
        b.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("s_nom"));
        return b;
    }

    // ------------------------------------------------------------------ Consultas
    public List<AsignacionDTO> listarPorAño(int año) {
        return consultar(SELECT_ASIGNACION + "WHERE a.anio = ? ORDER BY s.nivel, s.grado, s.nombre, c.nombre",
                AsignacionDAO::mapear, año);
    }

    public AsignacionDTO buscar(int id) {
        return uno(SELECT_ASIGNACION + "WHERE a.id = ?", AsignacionDAO::mapear, id);
    }

    /** Ids de las secciones donde el docente tiene al menos un curso asignado en el año. */
    public java.util.Set<Integer> seccionIdsDeDocente(int año, int usuarioId) {
        return new java.util.LinkedHashSet<>(consultar(
                "SELECT DISTINCT seccion_id FROM asignacion_docente WHERE anio = ? AND usuario_id = ?",
                rs -> rs.getInt(1), año, usuarioId));
    }

    /** Ids de los cursos que el docente dicta en una sección durante el año. */
    public java.util.Set<Integer> cursoIdsDeDocente(int año, int usuarioId, int seccionId) {
        return new java.util.LinkedHashSet<>(consultar(
                "SELECT DISTINCT curso_id FROM asignacion_docente WHERE anio = ? AND usuario_id = ? AND seccion_id = ?",
                rs -> rs.getInt(1), año, usuarioId, seccionId));
    }

    /** Ids de todos los cursos que el docente dicta en el año (en cualquier sección). */
    public java.util.Set<Integer> cursoIdsDeDocente(int año, int usuarioId) {
        return new java.util.LinkedHashSet<>(consultar(
                "SELECT DISTINCT curso_id FROM asignacion_docente WHERE anio = ? AND usuario_id = ?",
                rs -> rs.getInt(1), año, usuarioId));
    }

    public boolean docenteDictaCurso(int año, int usuarioId, int seccionId, int cursoId) {
        return contar("SELECT COUNT(*) FROM asignacion_docente WHERE anio = ? AND usuario_id = ? AND seccion_id = ? AND curso_id = ?",
                año, usuarioId, seccionId, cursoId) > 0;
    }

    public int contarPorAño(int año) {
        return contar("SELECT COUNT(*) FROM asignacion_docente WHERE anio = ?", año);
    }

    public List<BloqueHorarioDTO> bloquesPorAño(int año) {
        return consultar(SELECT_BLOQUE + "WHERE a.anio = ? ORDER BY h.dia, h.hora_inicio",
                AsignacionDAO::mapearBloque, año);
    }

    public List<BloqueHorarioDTO> bloquesDe(int asignacionId) {
        return consultar(SELECT_BLOQUE + "WHERE h.asignacion_id = ? ORDER BY h.dia, h.hora_inicio",
                AsignacionDAO::mapearBloque, asignacionId);
    }

    public BloqueHorarioDTO buscarBloque(int id) {
        return uno(SELECT_BLOQUE + "WHERE h.id = ?", AsignacionDAO::mapearBloque, id);
    }

    // ------------------------------------------------------------------ Franjas
    public void agregarBloque(int asignacionId, int dia, LocalTime inicio, LocalTime fin) {
        ejecutar("INSERT INTO asignacion_horario(asignacion_id, dia, hora_inicio, hora_fin) VALUES (?,?,?,?)",
                asignacionId, dia, inicio, fin);
    }

    public void eliminarBloque(int id) {
        ejecutar("DELETE FROM asignacion_horario WHERE id = ?", id);
    }

    // ------------------------------------------------------------------ Operaciones compuestas (transaccionales)
    /**
     * Aplica la matriz de asignaciones de las secciones indicadas en UNA transacción:
     * crea, actualiza (conservando el horario) o elimina cada asignación, y además da al docente
     * acceso a la sección (docente_seccion). Si algo falla se revierte todo.
     *
     * @param deseadas asignaciones que deben quedar (clave seccion-curso); las que existían y no están se eliminan
     */
    public int aplicarMatriz(int año, Collection<Integer> seccionIds, List<AsignacionDTO> deseadas) {
        return enTransaccion(con -> {
            Map<String, AsignacionDTO> existentes = new HashMap<>();
            for (int seccionId : seccionIds) {
                for (AsignacionDTO a : consultarEn(con, SELECT_ASIGNACION + "WHERE a.anio = ? AND a.seccion_id = ?",
                        AsignacionDAO::mapear, año, seccionId)) {
                    existentes.put(a.getSeccionId() + "-" + a.getCursoId(), a);
                }
            }
            int cambios = 0;
            for (AsignacionDTO d : deseadas) {
                AsignacionDTO previa = existentes.remove(d.getSeccionId() + "-" + d.getCursoId());
                if (previa == null) {
                    insertarEn(con, "INSERT INTO asignacion_docente(anio, usuario_id, seccion_id, curso_id, horas_semanales) "
                            + "VALUES (?,?,?,?,?)", año, d.getUsuarioId(), d.getSeccionId(), d.getCursoId(), d.getHorasSemanales());
                    cambios++;
                } else if (previa.getUsuarioId() != d.getUsuarioId() || previa.getHorasSemanales() != d.getHorasSemanales()) {
                    ejecutarEn(con, "UPDATE asignacion_docente SET usuario_id = ?, horas_semanales = ? WHERE id = ?",
                            d.getUsuarioId(), d.getHorasSemanales(), previa.getId());
                    cambios++;
                }
                darAccesoASeccion(con, d.getUsuarioId(), d.getSeccionId());
            }
            for (AsignacionDTO sobrante : existentes.values()) {
                ejecutarEn(con, "DELETE FROM asignacion_docente WHERE id = ?", sobrante.getId());
                cambios++;
            }
            return cambios;
        });
    }

    /** Copia asignaciones y franjas de un año a otro (todo o nada); no pisa las que ya existen en el destino. */
    public int copiarAño(int origen, int destino) {
        return enTransaccion(con -> {
            List<AsignacionDTO> fuente = consultarEn(con, SELECT_ASIGNACION + "WHERE a.anio = ?", AsignacionDAO::mapear, origen);
            int copiadas = 0;
            for (AsignacionDTO a : fuente) {
                int ya = consultarEn(con, "SELECT COUNT(*) FROM asignacion_docente WHERE anio = ? AND seccion_id = ? AND curso_id = ?",
                        r -> r.getInt(1), destino, a.getSeccionId(), a.getCursoId()).get(0);
                if (ya > 0) {
                    continue;
                }
                int nuevoId = insertarEn(con, "INSERT INTO asignacion_docente(anio, usuario_id, seccion_id, curso_id, horas_semanales) "
                        + "VALUES (?,?,?,?,?)", destino, a.getUsuarioId(), a.getSeccionId(), a.getCursoId(), a.getHorasSemanales());
                for (BloqueHorarioDTO b : consultarEn(con, SELECT_BLOQUE + "WHERE h.asignacion_id = ?",
                        AsignacionDAO::mapearBloque, a.getId())) {
                    ejecutarEn(con, "INSERT INTO asignacion_horario(asignacion_id, dia, hora_inicio, hora_fin) VALUES (?,?,?,?)",
                            nuevoId, b.getDia(), b.getInicio(), b.getFin());
                }
                darAccesoASeccion(con, a.getUsuarioId(), a.getSeccionId());
                copiadas++;
            }
            return copiadas;
        });
    }

    private void darAccesoASeccion(Connection con, int usuarioId, int seccionId) throws SQLException {
        int ya = consultarEn(con, "SELECT COUNT(*) FROM docente_seccion WHERE usuario_id = ? AND seccion_id = ?",
                r -> r.getInt(1), usuarioId, seccionId).get(0);
        if (ya == 0) {
            ejecutarEn(con, "INSERT INTO docente_seccion(usuario_id, seccion_id) VALUES (?,?)", usuarioId, seccionId);
        }
    }
}
