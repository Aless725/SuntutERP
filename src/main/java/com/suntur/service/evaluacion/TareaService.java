package com.suntur.service.evaluacion;

import static com.suntur.util.Validaciones.esVacio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.academico.CursoDAO;
import com.suntur.dao.academico.ProgramacionDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.evaluacion.NotaDAO;
import com.suntur.dao.evaluacion.TareaDAO;
import com.suntur.dto.evaluacion.MatrizBimestreDTO;
import com.suntur.dto.evaluacion.TareaNotaDTO;
import com.suntur.dto.evaluacion.TareaResumenDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.Curso;
import com.suntur.model.academico.Seccion;
import com.suntur.model.academico.UnidadAprendizaje;
import com.suntur.model.evaluacion.Tarea;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.seguridad.SeguridadService;

/**
 * Tareas y calificación por bimestre. El docente solo trabaja en los cursos y secciones que tiene asignados;
 * el administrador, en todos. La nota del bimestre es el promedio ponderado de las tareas y se "cierra"
 * hacia el registro oficial (tabla nota), de donde salen las boletas y libretas.
 */
@Service
public class TareaService {

    private final TareaDAO tareaDAO;
    private final AsignacionDAO asignacionDAO;
    private final SeccionDAO seccionDAO;
    private final CursoDAO cursoDAO;
    private final NotaDAO notaDAO;
    private final ProgramacionDAO programacionDAO;
    private final PeriodoService periodos;
    private final SeguridadService seguridad;

    public TareaService(TareaDAO tareaDAO, AsignacionDAO asignacionDAO, SeccionDAO seccionDAO, CursoDAO cursoDAO,
                        NotaDAO notaDAO, ProgramacionDAO programacionDAO, PeriodoService periodos,
                        SeguridadService seguridad) {
        this.tareaDAO = tareaDAO;
        this.asignacionDAO = asignacionDAO;
        this.seccionDAO = seccionDAO;
        this.cursoDAO = cursoDAO;
        this.notaDAO = notaDAO;
        this.programacionDAO = programacionDAO;
        this.periodos = periodos;
        this.seguridad = seguridad;
    }

    // ------------------------------------------------------------------ Alcance del usuario
    private boolean esTotal(Usuario u) {
        return seguridad.alcanceTotal(u.getRol());
    }

    /** Secciones en las que el usuario puede calificar: todas (administrador) o solo donde dicta algún curso. */
    public List<Seccion> seccionesDe(Usuario u, int año) {
        List<Seccion> todas = seccionDAO.listar();
        if (esTotal(u)) {
            return todas;
        }
        Set<Integer> ids = asignacionDAO.seccionIdsDeDocente(año, u.getId());
        return todas.stream().filter(s -> ids.contains(s.getId())).toList();
    }

    /** Cursos que el usuario puede calificar en una sección: solo sus cursos asignados (el administrador, todos). */
    public List<Curso> cursosDe(Usuario u, int año, int seccionId) {
        List<Curso> todos = cursoDAO.listar();
        if (esTotal(u)) {
            return todos;
        }
        Set<Integer> ids = asignacionDAO.cursoIdsDeDocente(año, u.getId(), seccionId);
        return todos.stream().filter(c -> ids.contains(c.getId())).toList();
    }

    public void exigirAcceso(Usuario u, int año, int seccionId, int cursoId) {
        if (seccionDAO.buscarPorId(seccionId) == null || cursoDAO.buscarPorId(cursoId) == null) {
            throw new NegocioException("Selecciona una sección y un curso válidos.");
        }
        if (!esTotal(u) && !asignacionDAO.docenteDictaCurso(año, u.getId(), seccionId, cursoId)) {
            throw new NegocioException("No tienes asignado ese curso en esa sección.");
        }
    }

    // ------------------------------------------------------------------ Tareas
    public Tarea obtener(int id) {
        Tarea t = tareaDAO.buscar(id);
        if (t == null) {
            throw new NegocioException("La tarea no existe.");
        }
        return t;
    }

    /** Tarea con verificación de que el usuario puede trabajar en su curso y sección. */
    public Tarea obtenerPara(Usuario u, int id) {
        Tarea t = obtener(id);
        exigirAcceso(u, t.getAño(), t.getSeccionId(), t.getCursoId());
        return t;
    }

    public List<TareaResumenDTO> listar(int año, int seccionId, int cursoId, int bimestre) {
        return tareaDAO.listarResumen(año, seccionId, cursoId, bimestre);
    }

    private void validar(Tarea t) {
        if (esVacio(t.getTitulo()) || t.getTitulo().trim().length() < 3 || t.getTitulo().trim().length() > 150) {
            throw new NegocioException("El título de la tarea debe tener entre 3 y 150 caracteres.");
        }
        if (t.getDescripcion() != null && t.getDescripcion().trim().length() > 500) {
            throw new NegocioException("La descripción no puede superar los 500 caracteres.");
        }
        if (t.getPeso() < 1 || t.getPeso() > 5) {
            throw new NegocioException("El peso de la tarea debe estar entre 1 y 5.");
        }
        if (t.getBimestre() < 1 || t.getBimestre() > 4) {
            throw new NegocioException("Elige un bimestre del 1 al 4.");
        }
        if (t.getUnidadId() != null) {
            UnidadAprendizaje u = programacionDAO.buscarUnidad(t.getUnidadId());
            if (u == null || u.getCursoId() != t.getCursoId() || u.getAño() != t.getAño()) {
                throw new NegocioException("La unidad elegida no pertenece a este curso.");
            }
        }
        t.setTitulo(t.getTitulo().trim());
        t.setDescripcion(esVacio(t.getDescripcion()) ? null : t.getDescripcion().trim());
    }

    public int crear(Usuario u, Tarea t) {
        exigirAcceso(u, t.getAño(), t.getSeccionId(), t.getCursoId());
        periodos.exigirAbierto(t.getAño(), t.getBimestre());
        validar(t);
        t.setCreadoPor(u.getId());
        return tareaDAO.insertar(t);
    }

    public void actualizar(Usuario u, Tarea cambios) {
        Tarea actual = obtenerPara(u, cambios.getId());
        periodos.exigirAbierto(actual.getAño(), actual.getBimestre());
        cambios.setAño(actual.getAño());
        cambios.setSeccionId(actual.getSeccionId());
        cambios.setCursoId(actual.getCursoId());
        cambios.setBimestre(actual.getBimestre());
        validar(cambios);
        tareaDAO.actualizar(cambios);
    }

    public void eliminar(Usuario u, int id) {
        Tarea t = obtenerPara(u, id);
        periodos.exigirAbierto(t.getAño(), t.getBimestre());
        tareaDAO.eliminar(id);
    }

    public List<com.suntur.dto.evaluacion.TareaPendienteDTO> pendientesDeDocente(int año, int usuarioId, int bimestre) {
        return tareaDAO.pendientesDeDocente(año, usuarioId, bimestre);
    }

    // ------------------------------------------------------------------ Calificación de una tarea
    public List<TareaNotaDTO> notas(Tarea t) {
        return tareaDAO.notasDeTarea(t.getId(), t.getAño(), t.getSeccionId());
    }

    /**
     * Guarda las notas de la tarea (0 a 20). Un campo vacío borra la nota de ese alumno.
     * Todo se valida antes de guardar para no dejar el registro a medias.
     *
     * @return cantidad de alumnos con nota después de guardar
     */
    public int calificar(Usuario u, int tareaId, Map<Integer, String> valores, Map<Integer, String> comentarios) {
        Tarea t = obtenerPara(u, tareaId);
        periodos.exigirAbierto(t.getAño(), t.getBimestre());
        Set<Integer> alumnos = new java.util.HashSet<>();
        notas(t).forEach(n -> alumnos.add(n.getMatriculaId()));

        Map<Integer, Integer> validos = new LinkedHashMap<>();
        Map<Integer, String> textos = new HashMap<>();
        for (Map.Entry<Integer, String> en : valores.entrySet()) {
            if (!alumnos.contains(en.getKey())) {
                throw new NegocioException("Hay un estudiante que no pertenece a esta sección.");
            }
            String txt = en.getValue() == null ? "" : en.getValue().trim();
            if (txt.isEmpty()) {
                validos.put(en.getKey(), null);
            } else {
                int v;
                try {
                    v = Integer.parseInt(txt);
                } catch (NumberFormatException e) {
                    throw new NegocioException("Las notas deben ser números enteros entre 0 y 20.");
                }
                if (v < 0 || v > 20) {
                    throw new NegocioException("Las notas deben estar entre 0 y 20.");
                }
                validos.put(en.getKey(), v);
            }
            String c = comentarios.get(en.getKey());
            if (c != null && !c.isBlank()) {
                if (c.trim().length() > 200) {
                    throw new NegocioException("Cada comentario puede tener hasta 200 caracteres.");
                }
                textos.put(en.getKey(), c.trim());
            }
        }
        tareaDAO.guardarNotas(tareaId, validos, textos);
        return (int) notas(t).stream().filter(n -> n.getValor() != null).count();
    }

    // ------------------------------------------------------------------ Cuadro y cierre del bimestre
    public MatrizBimestreDTO matriz(int año, int seccionId, int cursoId, int bimestre) {
        List<TareaResumenDTO> tareas = tareaDAO.listarResumen(año, seccionId, cursoId, bimestre);
        List<Integer> ids = tareas.stream().map(TareaResumenDTO::getId).toList();
        Map<Integer, Map<Integer, Integer>> valores = tareaDAO.valoresPorMatricula(ids);
        Map<Integer, Integer> oficiales = tareaDAO.notasOficiales(año, seccionId, cursoId, bimestre);

        MatrizBimestreDTO m = new MatrizBimestreDTO();
        m.setTareas(tareas);
        List<MatrizBimestreDTO.Fila> filas = new ArrayList<>();
        // tareaId 0 no tiene notas: devuelve a todos los alumnos de la sección con valor vacío
        for (TareaNotaDTO alumno : tareaDAO.notasDeTarea(0, año, seccionId)) {
            MatrizBimestreDTO.Fila f = new MatrizBimestreDTO.Fila();
            f.setMatriculaId(alumno.getMatriculaId());
            f.setEstudiante(alumno.getEstudiante());
            Map<Integer, Integer> propias = valores.getOrDefault(alumno.getMatriculaId(), Map.of());
            double suma = 0;
            int pesos = 0;
            for (TareaResumenDTO t : tareas) {
                Integer v = propias.get(t.getId());
                f.getValores().add(v);
                if (v != null) {
                    suma += (double) v * t.getPeso();
                    pesos += t.getPeso();
                }
            }
            f.setPromedio(pesos == 0 ? null : suma / pesos);
            f.setNotaRegistrada(oficiales.get(alumno.getMatriculaId()));
            filas.add(f);
        }
        m.setFilas(filas);
        return m;
    }

    /**
     * Cierra las notas del bimestre de un curso y sección: guarda en el registro oficial el promedio ponderado
     * de las tareas de cada alumno que tenga al menos una nota.
     *
     * @return cantidad de alumnos cuyo promedio se registró
     */
    public int cerrarNotasBimestre(Usuario u, int año, int seccionId, int cursoId, int bimestre) {
        exigirAcceso(u, año, seccionId, cursoId);
        periodos.exigirAbierto(año, bimestre);
        MatrizBimestreDTO m = matriz(año, seccionId, cursoId, bimestre);
        if (m.getTareas().isEmpty()) {
            throw new NegocioException("Crea al menos una tarea y califícala antes de cerrar las notas del bimestre.");
        }
        int n = 0;
        for (MatrizBimestreDTO.Fila f : m.getFilas()) {
            if (f.getPromedio() != null) {
                notaDAO.guardar(f.getMatriculaId(), cursoId, bimestre, f.getPromedioRedondeado());
                n++;
            }
        }
        if (n == 0) {
            throw new NegocioException("Aún no hay notas en las tareas de este bimestre.");
        }
        return n;
    }

    public LocalDate hoy() {
        return LocalDate.now();
    }
}
