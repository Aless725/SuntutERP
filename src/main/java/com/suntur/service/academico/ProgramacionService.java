package com.suntur.service.academico;

import static com.suntur.util.Validaciones.esVacio;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.academico.CursoDAO;
import com.suntur.dao.academico.ProgramacionDAO;
import com.suntur.dto.academico.SemanaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.AñoLectivo;
import com.suntur.model.academico.Periodo;
import com.suntur.model.academico.SesionClase;
import com.suntur.model.academico.UnidadAprendizaje;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.seguridad.SeguridadService;

/**
 * Programación curricular de cada curso: unidades de aprendizaje y sesiones por semana,
 * desde el inicio del año escolar hasta su fin (semanas de lunes a viernes).
 */
@Service
public class ProgramacionService {

    private final ProgramacionDAO programacionDAO;
    private final CursoDAO cursoDAO;
    private final AsignacionDAO asignacionDAO;
    private final AñoLectivoService años;
    private final PeriodoService periodos;
    private final SeguridadService seguridad;
    private final ConfiguracionService configuracion;

    public ProgramacionService(ProgramacionDAO programacionDAO, CursoDAO cursoDAO, AsignacionDAO asignacionDAO,
                               AñoLectivoService años, PeriodoService periodos, SeguridadService seguridad,
                               ConfiguracionService configuracion) {
        this.programacionDAO = programacionDAO;
        this.cursoDAO = cursoDAO;
        this.asignacionDAO = asignacionDAO;
        this.años = años;
        this.periodos = periodos;
        this.seguridad = seguridad;
        this.configuracion = configuracion;
    }

    private void exigirCurso(int cursoId) {
        if (cursoDAO.buscarPorId(cursoId) == null) {
            throw new NegocioException("El curso no existe.");
        }
    }

    /** Un docente solo ve la programación de los cursos que dicta; el administrador ve todos. */
    public void exigirLectura(Usuario u, int año, int cursoId) {
        exigirCurso(cursoId);
        if (seguridad.alcanceTotal(u.getRol())) {
            return;
        }
        if (!asignacionDAO.cursoIdsDeDocente(año, u.getId()).contains(cursoId)) {
            throw new NegocioException("No tienes asignado ese curso en el año " + año + ".");
        }
    }

    /** Cursos que el usuario puede ver: todos si es administrador; si no, los que dicta en el año. */
    public List<com.suntur.model.academico.Curso> cursosVisibles(Usuario u, int año) {
        List<com.suntur.model.academico.Curso> todos = cursoDAO.listar();
        if (seguridad.alcanceTotal(u.getRol())) {
            return todos;
        }
        var ids = asignacionDAO.cursoIdsDeDocente(año, u.getId());
        return todos.stream().filter(c -> ids.contains(c.getId())).toList();
    }

    // ------------------------------------------------------------------ Unidades de aprendizaje
    public List<UnidadAprendizaje> unidades(int año, int cursoId) {
        return programacionDAO.listarUnidades(año, cursoId);
    }

    public UnidadAprendizaje obtenerUnidad(int id) {
        UnidadAprendizaje u = programacionDAO.buscarUnidad(id);
        if (u == null) {
            throw new NegocioException("La unidad no existe.");
        }
        return u;
    }

    public int siguienteNumeroUnidad(int año, int cursoId) {
        return programacionDAO.siguienteNumeroUnidad(año, cursoId);
    }

    public void guardarUnidad(int año, int cursoId, int id, int numero, String titulo, String descripcion, int bimestre) {
        exigirCurso(cursoId);
        if (esVacio(titulo) || titulo.trim().length() < 3 || titulo.trim().length() > 120) {
            throw new NegocioException("El título de la unidad debe tener entre 3 y 120 caracteres.");
        }
        if (descripcion != null && descripcion.trim().length() > 250) {
            throw new NegocioException("La descripción no puede superar los 250 caracteres.");
        }
        if (numero < 1 || numero > 30) {
            throw new NegocioException("El número de unidad debe estar entre 1 y 30.");
        }
        if (bimestre < 1 || bimestre > 4) {
            throw new NegocioException("Elige un bimestre del 1 al 4.");
        }
        if (id != 0) {
            UnidadAprendizaje previa = obtenerUnidad(id);
            if (previa.getCursoId() != cursoId || previa.getAño() != año) {
                throw new NegocioException("La unidad no pertenece a este curso.");
            }
        }
        if (programacionDAO.existeNumeroUnidad(año, cursoId, numero, id)) {
            throw new NegocioException("Ya existe la unidad " + numero + " en este curso.");
        }
        UnidadAprendizaje u = new UnidadAprendizaje();
        u.setId(id);
        u.setAño(año);
        u.setCursoId(cursoId);
        u.setNumero(numero);
        u.setTitulo(titulo.trim());
        u.setDescripcion(esVacio(descripcion) ? null : descripcion.trim());
        u.setBimestre(bimestre);
        programacionDAO.guardarUnidad(u);
    }

    public void eliminarUnidad(int id) {
        obtenerUnidad(id);
        int tareas = programacionDAO.contarTareasDeUnidad(id);
        if (tareas > 0) {
            throw new NegocioException("La unidad tiene " + tareas + " tarea(s) asociada(s); elimínalas o cámbialas de unidad primero.");
        }
        programacionDAO.eliminarUnidad(id);
    }

    // ------------------------------------------------------------------ Consultas filtradas (módulos Programación y Sesiones)
    /** Ids de los cursos que el usuario puede ver en el año; null = todos (administración). */
    private java.util.Set<Integer> idsVisibles(Usuario u, int año) {
        return seguridad.alcanceTotal(u.getRol()) ? null : asignacionDAO.cursoIdsDeDocente(año, u.getId());
    }

    private static String sinAcentos(String t) {
        String s = java.text.Normalizer.normalize(t == null ? "" : t, java.text.Normalizer.Form.NFD);
        return s.replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    /** Unidades visibles para el usuario con filtros opcionales por curso, bimestre y texto (sin distinguir acentos). */
    public List<com.suntur.dto.academico.UnidadResumenDTO> unidadesFiltradas(Usuario u, int año, Integer cursoId,
                                                                           Integer bimestre, String texto) {
        java.util.Set<Integer> visibles = idsVisibles(u, año);
        String q = sinAcentos(texto);
        return programacionDAO.resumenUnidades(año).stream()
                .filter(d -> visibles == null || visibles.contains(d.getCursoId()))
                .filter(d -> cursoId == null || d.getCursoId() == cursoId)
                .filter(d -> bimestre == null || d.getBimestre() == bimestre)
                .filter(d -> q.isEmpty() || sinAcentos(d.getTitulo()).contains(q)
                        || sinAcentos(d.getDescripcion()).contains(q) || sinAcentos(d.getCurso()).contains(q))
                .toList();
    }

    /**
     * Semanas del curso con filtros: bimestre, unidad (semanas con alguna sesión de esa unidad), texto en el tema
     * de las sesiones y "solo pendientes" (semanas con sesiones sin planificar).
     */
    public List<SemanaDTO> semanasFiltradas(int año, int cursoId, Integer bimestre, Integer unidadId, String texto,
                                           boolean soloPendientes) {
        String q = sinAcentos(texto);
        int porSemana = sesionesPorSemana();
        return semanas(año, cursoId).stream()
                .filter(s -> bimestre == null || s.getBimestre() == bimestre)
                .filter(s -> unidadId == null || s.getSesiones().stream().anyMatch(x -> unidadId.equals(x.getUnidadId())))
                .filter(s -> q.isEmpty() || s.getSesiones().stream().anyMatch(x -> sinAcentos(x.getTitulo()).contains(q)))
                .filter(s -> !soloPendientes || s.getPlanificadas() < porSemana)
                .toList();
    }

    /** Total de sesiones planificadas del curso en el año (para los indicadores). */
    public long sesionesPlanificadas(int año, int cursoId) {
        return programacionDAO.listarSesiones(año, cursoId).stream().filter(s -> !esVacio(s.getTitulo())).count();
    }

    // ------------------------------------------------------------------ Sesiones por semana
    public int sesionesPorSemana() {
        return configuracion.entero(ConfiguracionService.SESIONES_SEMANA);
    }

    public int semanasIniciales() {
        return configuracion.entero(ConfiguracionService.SEMANAS_INICIALES);
    }

    /** Todas las semanas del año lectivo (de lunes a viernes) con las sesiones ya planificadas del curso. */
    public List<SemanaDTO> semanas(int año, int cursoId) {
        exigirCurso(cursoId);
        AñoLectivo lectivo = años.obtenerAño(año);
        List<Periodo> bimestres = periodos.periodos(año);
        int porSemana = sesionesPorSemana();

        Map<String, SesionClase> guardadas = new HashMap<>();
        for (SesionClase s : programacionDAO.listarSesiones(año, cursoId)) {
            guardadas.put(s.getSemana() + "-" + s.getNumero(), s);
        }

        List<SemanaDTO> semanas = new ArrayList<>();
        // Si el año empieza en fin de semana, la semana 1 es la siguiente (de lunes a viernes)
        LocalDate inicioAño = lectivo.getFechaInicio();
        boolean finDeSemana = inicioAño.getDayOfWeek() == DayOfWeek.SATURDAY || inicioAño.getDayOfWeek() == DayOfWeek.SUNDAY;
        LocalDate lunes = finDeSemana
                ? inicioAño.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                : inicioAño.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        int n = 1;
        while (!lunes.isAfter(lectivo.getFechaFin())) {
            SemanaDTO s = new SemanaDTO();
            s.setNumero(n);
            LocalDate ini = lunes.isBefore(lectivo.getFechaInicio()) ? lectivo.getFechaInicio() : lunes;
            LocalDate fin = lunes.plusDays(4).isAfter(lectivo.getFechaFin()) ? lectivo.getFechaFin() : lunes.plusDays(4);
            s.setInicio(ini);
            s.setFin(fin);
            s.setBimestre(bimestreDe(bimestres, ini));
            for (int k = 1; k <= porSemana; k++) {
                SesionClase ses = guardadas.get(n + "-" + k);
                if (ses == null) {
                    ses = new SesionClase();
                    ses.setSemana(n);
                    ses.setNumero(k);
                    ses.setTitulo("");
                }
                s.getSesiones().add(ses);
            }
            semanas.add(s);
            lunes = lunes.plusWeeks(1);
            n++;
        }
        return semanas;
    }

    private static int bimestreDe(List<Periodo> bimestres, LocalDate fecha) {
        for (Periodo p : bimestres) {
            if (p.contiene(fecha)) {
                return p.getNumero();
            }
        }
        return fecha.isBefore(bimestres.get(0).getFechaInicio()) ? 1 : bimestres.get(bimestres.size() - 1).getNumero();
    }

    /**
     * Guarda las sesiones enviadas: parámetros s_{semana}_{n} (título) y u_{semana}_{n} (unidad).
     * Un título vacío borra la sesión.
     */
    public int guardarSesiones(int año, int cursoId, Map<String, String> params) {
        exigirCurso(cursoId);
        List<SemanaDTO> semanas = semanas(año, cursoId);
        int porSemana = sesionesPorSemana();
        List<UnidadAprendizaje> unidades = programacionDAO.listarUnidades(año, cursoId);
        List<SesionClase> aGuardar = new ArrayList<>();
        for (SemanaDTO semana : semanas) {
            for (int k = 1; k <= porSemana; k++) {
                String titulo = params.get("s_" + semana.getNumero() + "_" + k);
                if (titulo == null) {
                    continue; // la sesión no venía en el formulario
                }
                titulo = titulo.trim();
                if (titulo.length() > 150) {
                    throw new NegocioException("Semana " + semana.getNumero() + ", sesión " + k
                            + ": el título no puede superar los 150 caracteres.");
                }
                Integer unidadId = null;
                String u = params.get("u_" + semana.getNumero() + "_" + k);
                if (!esVacio(u) && !titulo.isEmpty()) {
                    try {
                        int id = Integer.parseInt(u.trim());
                        if (unidades.stream().noneMatch(x -> x.getId() == id)) {
                            throw new NegocioException("Semana " + semana.getNumero() + ": la unidad elegida no pertenece a este curso.");
                        }
                        unidadId = id;
                    } catch (NumberFormatException e) {
                        throw new NegocioException("Unidad no válida en la semana " + semana.getNumero() + ".");
                    }
                }
                SesionClase s = new SesionClase();
                s.setSemana(semana.getNumero());
                s.setNumero(k);
                s.setTitulo(titulo);
                s.setUnidadId(unidadId);
                aGuardar.add(s);
            }
        }
        programacionDAO.guardarSesiones(año, cursoId, aGuardar);
        return (int) aGuardar.stream().filter(s -> !s.getTitulo().isEmpty()).count();
    }
}
