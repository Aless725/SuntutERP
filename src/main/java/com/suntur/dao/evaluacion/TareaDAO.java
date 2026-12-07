package com.suntur.dao.evaluacion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.dto.evaluacion.TareaNotaDTO;
import com.suntur.dto.evaluacion.TareaPendienteDTO;
import com.suntur.dto.evaluacion.TareaResumenDTO;
import com.suntur.model.evaluacion.Tarea;

/** Tareas de los docentes y las notas de cada estudiante en ellas. */
@Repository
public class TareaDAO extends BaseDAO {

    private static final String VIGENTE = "m.estado <> 'ANULADA'";

    public TareaDAO(Conexion cn) {
        super(cn);
    }

    private static Tarea mapear(ResultSet rs) throws SQLException {
        Tarea t = new Tarea();
        t.setId(rs.getInt("id"));
        t.setAño(rs.getInt("anio"));
        t.setSeccionId(rs.getInt("seccion_id"));
        t.setCursoId(rs.getInt("curso_id"));
        t.setBimestre(rs.getInt("bimestre"));
        t.setUnidadId(entero(rs, "unidad_id"));
        t.setTitulo(rs.getString("titulo"));
        t.setDescripcion(rs.getString("descripcion"));
        t.setFechaEntrega(fecha(rs, "fecha_entrega"));
        t.setPeso(rs.getInt("peso"));
        t.setCreadoPor(rs.getInt("creado_por"));
        return t;
    }

    // ------------------------------------------------------------------ Tareas
    public Tarea buscar(int id) {
        return uno("SELECT * FROM tarea WHERE id = ?", TareaDAO::mapear, id);
    }

    public int insertar(Tarea t) {
        return insertar("INSERT INTO tarea(anio, seccion_id, curso_id, bimestre, unidad_id, titulo, descripcion, "
                + "fecha_entrega, peso, creado_por) VALUES (?,?,?,?,?,?,?,?,?,?)",
                t.getAño(), t.getSeccionId(), t.getCursoId(), t.getBimestre(), t.getUnidadId(), t.getTitulo(),
                t.getDescripcion(), t.getFechaEntrega(), t.getPeso(), t.getCreadoPor());
    }

    public void actualizar(Tarea t) {
        ejecutar("UPDATE tarea SET unidad_id = ?, titulo = ?, descripcion = ?, fecha_entrega = ?, peso = ? WHERE id = ?",
                t.getUnidadId(), t.getTitulo(), t.getDescripcion(), t.getFechaEntrega(), t.getPeso(), t.getId());
    }

    /** Borra la tarea y sus notas (las notas caen por ON DELETE CASCADE; se borran explícitas por seguridad). */
    public void eliminar(int id) {
        enTransaccion(con -> {
            ejecutarEn(con, "DELETE FROM tarea_nota WHERE tarea_id = ?", id);
            ejecutarEn(con, "DELETE FROM tarea WHERE id = ?", id);
            return null;
        });
    }

    /** Tareas de un curso y sección en un bimestre, con avance de calificación y promedio. */
    public List<TareaResumenDTO> listarResumen(int año, int seccionId, int cursoId, int bimestre) {
        return consultar(
                "SELECT t.id, t.titulo, t.descripcion, t.fecha_entrega, t.peso, u.numero AS u_num, u.titulo AS u_tit, "
              + "(SELECT COUNT(*) FROM tarea_nota n JOIN matricula m ON m.id = n.matricula_id "
              + "  WHERE n.tarea_id = t.id AND " + VIGENTE + ") AS calificadas, "
              + "(SELECT AVG(n.valor) FROM tarea_nota n JOIN matricula m ON m.id = n.matricula_id "
              + "  WHERE n.tarea_id = t.id AND " + VIGENTE + ") AS prom, "
              + "(SELECT COUNT(*) FROM matricula m WHERE m.seccion_id = t.seccion_id AND m.anio = t.anio AND " + VIGENTE + ") AS total "
              + "FROM tarea t LEFT JOIN unidad_aprendizaje u ON u.id = t.unidad_id "
              + "WHERE t.anio = ? AND t.seccion_id = ? AND t.curso_id = ? AND t.bimestre = ? "
              + "ORDER BY t.fecha_entrega, t.id",
                rs -> {
                    TareaResumenDTO d = new TareaResumenDTO();
                    d.setId(rs.getInt("id"));
                    d.setTitulo(rs.getString("titulo"));
                    d.setDescripcion(rs.getString("descripcion"));
                    d.setFechaEntrega(fecha(rs, "fecha_entrega"));
                    d.setPeso(rs.getInt("peso"));
                    Integer num = entero(rs, "u_num");
                    d.setUnidad(num == null ? null : "Unidad " + num + ": " + rs.getString("u_tit"));
                    d.setCalificadas(rs.getInt("calificadas"));
                    d.setTotalAlumnos(rs.getInt("total"));
                    d.setPromedio(decimal(rs, "prom"));
                    return d;
                }, año, seccionId, cursoId, bimestre);
    }

    /** Tareas del bimestre en los cursos asignados al docente a las que les faltan notas. */
    public List<TareaPendienteDTO> pendientesDeDocente(int año, int usuarioId, int bimestre) {
        return consultar(
                "SELECT t.id, t.titulo, c.nombre AS curso, s.nivel, s.grado, s.nombre AS seccion, "
              + "(SELECT COUNT(*) FROM tarea_nota n JOIN matricula m ON m.id = n.matricula_id "
              + "  WHERE n.tarea_id = t.id AND " + VIGENTE + ") AS calificadas, "
              + "(SELECT COUNT(*) FROM matricula m WHERE m.seccion_id = t.seccion_id AND m.anio = t.anio AND " + VIGENTE + ") AS total "
              + "FROM tarea t "
              + "JOIN asignacion_docente a ON a.anio = t.anio AND a.seccion_id = t.seccion_id AND a.curso_id = t.curso_id "
              + "JOIN curso c ON c.id = t.curso_id JOIN seccion s ON s.id = t.seccion_id "
              + "WHERE t.anio = ? AND a.usuario_id = ? AND t.bimestre = ? "
              + "ORDER BY t.fecha_entrega, t.id",
                rs -> {
                    TareaPendienteDTO d = new TareaPendienteDTO();
                    d.setId(rs.getInt("id"));
                    d.setTitulo(rs.getString("titulo"));
                    d.setCurso(rs.getString("curso"));
                    d.setSeccion(rs.getString("nivel") + " " + rs.getInt("grado") + "° " + rs.getString("seccion"));
                    d.setCalificadas(rs.getInt("calificadas"));
                    d.setTotalAlumnos(rs.getInt("total"));
                    return d;
                }, año, usuarioId, bimestre).stream().filter(d -> d.getFaltan() > 0).toList();
    }

    // ------------------------------------------------------------------ Notas de tarea
    /** Alumnos matriculados (no anulados) de la sección, con su nota en la tarea (o null). */
    public List<TareaNotaDTO> notasDeTarea(int tareaId, int año, int seccionId) {
        return consultar(
                "SELECT m.id AS matricula_id, e.apellidos, e.nombres, n.valor, n.comentario "
              + "FROM matricula m JOIN estudiante e ON e.id = m.estudiante_id "
              + "LEFT JOIN tarea_nota n ON n.matricula_id = m.id AND n.tarea_id = ? "
              + "WHERE m.seccion_id = ? AND m.anio = ? AND " + VIGENTE + " ORDER BY e.apellidos, e.nombres",
                rs -> {
                    TareaNotaDTO d = new TareaNotaDTO();
                    d.setMatriculaId(rs.getInt("matricula_id"));
                    d.setEstudiante(rs.getString("apellidos") + ", " + rs.getString("nombres"));
                    d.setValor(entero(rs, "valor"));
                    d.setComentario(rs.getString("comentario"));
                    return d;
                }, tareaId, seccionId, año);
    }

    /** Guarda las notas de la tarea en una transacción: null borra la nota existente. */
    public void guardarNotas(int tareaId, Map<Integer, Integer> valores, Map<Integer, String> comentarios) {
        enTransaccion(con -> {
            for (Map.Entry<Integer, Integer> en : valores.entrySet()) {
                int matriculaId = en.getKey();
                Integer valor = en.getValue();
                if (valor == null) {
                    ejecutarEn(con, "DELETE FROM tarea_nota WHERE tarea_id = ? AND matricula_id = ?", tareaId, matriculaId);
                    continue;
                }
                String comentario = comentarios.get(matriculaId);
                int filas = ejecutarEn(con, "UPDATE tarea_nota SET valor = ?, comentario = ? WHERE tarea_id = ? AND matricula_id = ?",
                        valor, comentario, tareaId, matriculaId);
                if (filas == 0) {
                    ejecutarEn(con, "INSERT INTO tarea_nota(tarea_id, matricula_id, valor, comentario) VALUES (?,?,?,?)",
                            tareaId, matriculaId, valor, comentario);
                }
            }
            return null;
        });
    }

    /** matrícula -> (tarea -> nota) para las tareas indicadas. */
    public Map<Integer, Map<Integer, Integer>> valoresPorMatricula(List<Integer> tareaIds) {
        Map<Integer, Map<Integer, Integer>> mapa = new HashMap<>();
        if (tareaIds.isEmpty()) {
            return mapa;
        }
        String marcas = String.join(",", tareaIds.stream().map(i -> "?").toList());
        consultar("SELECT matricula_id, tarea_id, valor FROM tarea_nota WHERE tarea_id IN (" + marcas + ")",
                rs -> {
                    mapa.computeIfAbsent(rs.getInt("matricula_id"), k -> new HashMap<>())
                            .put(rs.getInt("tarea_id"), rs.getInt("valor"));
                    return null;
                }, tareaIds.toArray());
        return mapa;
    }

    /** Nota oficial del bimestre (tabla nota) de cada matrícula de la sección en un curso. */
    public Map<Integer, Integer> notasOficiales(int año, int seccionId, int cursoId, int bimestre) {
        Map<Integer, Integer> mapa = new HashMap<>();
        consultar("SELECT n.matricula_id, n.valor FROM nota n JOIN matricula m ON m.id = n.matricula_id "
                + "WHERE m.seccion_id = ? AND m.anio = ? AND n.curso_id = ? AND n.bimestre = ?",
                rs -> {
                    mapa.put(rs.getInt("matricula_id"), rs.getInt("valor"));
                    return null;
                }, seccionId, año, cursoId, bimestre);
        return mapa;
    }

    public int contarPorCurso(int cursoId) {
        return contar("SELECT COUNT(*) FROM tarea WHERE curso_id = ?", cursoId);
    }
}
