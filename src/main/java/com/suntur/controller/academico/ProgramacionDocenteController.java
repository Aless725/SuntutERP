package com.suntur.controller.academico;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.academico.SemanaDTO;
import com.suntur.dto.academico.UnidadResumenDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Curso;
import com.suntur.model.academico.UnidadAprendizaje;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.academico.ProgramacionService;
import com.suntur.util.Pagina;

import jakarta.servlet.http.HttpSession;

/**
 * Módulos Programación (unidades de aprendizaje) y Sesiones (planificación semanal) para docentes y administrativos.
 * Un docente solo ve y edita los cursos que dicta; los roles con alcance total ven todos (según su permiso).
 */
@Controller
public class ProgramacionDocenteController {

    private final SunturFacade facade;
    private final ProgramacionService programacion;
    private final PeriodoService periodos;

    public ProgramacionDocenteController(SunturFacade facade, ProgramacionService programacion, PeriodoService periodos) {
        this.facade = facade;
        this.programacion = programacion;
        this.periodos = periodos;
    }

    private static Usuario usuario(HttpSession sesion) {
        return (Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO);
    }

    private static Curso buscarCurso(List<Curso> cursos, Integer id) {
        return id == null ? null : cursos.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    // ================================================================== Programación (unidades de aprendizaje)
    @GetMapping("/programacion")
    public String unidades(@RequestParam(name = "anio", required = false) Integer año,
                           @RequestParam(required = false) Integer cursoId,
                           @RequestParam(required = false) Integer bimestre,
                           @RequestParam(required = false, defaultValue = "") String q,
                           @RequestParam(required = false) Integer editar,
                           @RequestParam(required = false) Integer tam,
                           @RequestParam(required = false, defaultValue = "1") int pag,
                           HttpSession sesion, Model model, RedirectAttributes ra) {
        Usuario u = usuario(sesion);
        int a = año != null ? año : facade.añoActual();
        List<Curso> cursos = programacion.cursosVisibles(u, a);
        Curso seleccionado = buscarCurso(cursos, cursoId);
        List<UnidadResumenDTO> todas = programacion.unidadesFiltradas(u, a, seleccionado == null ? null : seleccionado.getId(),
                bimestre, q);
        Pagina<UnidadResumenDTO> pagina = Pagina.de(todas, pag, Pagina.tamañoValido(tam));

        model.addAttribute("anio", a);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("cursos", cursos);
        model.addAttribute("cursoSel", seleccionado == null ? null : seleccionado.getId());
        model.addAttribute("bimestreSel", bimestre);
        model.addAttribute("q", q);
        model.addAttribute("tam", pagina.getTam());
        model.addAttribute("bimestres", periodos.periodos(a));
        model.addAttribute("pg", pagina);
        model.addAttribute("totalSesiones", todas.stream().mapToInt(UnidadResumenDTO::getSesiones).sum());
        model.addAttribute("totalTareas", todas.stream().mapToInt(UnidadResumenDTO::getTareas).sum());
        model.addAttribute("sinSesiones", todas.stream().filter(d -> d.getSesiones() == 0).count());
        if (seleccionado != null) {
            model.addAttribute("siguienteNumero", programacion.siguienteNumeroUnidad(a, seleccionado.getId()));
        }
        if (editar != null) {
            try {
                UnidadAprendizaje edicion = programacion.obtenerUnidad(editar);
                programacion.exigirLectura(u, a, edicion.getCursoId());
                model.addAttribute("edicion", edicion);
            } catch (NegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "programacion/unidades";
    }

    @PostMapping("/programacion/unidades/guardar")
    public String guardarUnidad(@RequestParam(name = "anio") int año, @RequestParam int cursoId,
                                @RequestParam(defaultValue = "0") int id, @RequestParam int numero,
                                @RequestParam String titulo, @RequestParam(required = false) String descripcion,
                                @RequestParam int bimestre, HttpSession sesion, RedirectAttributes ra) {
        try {
            programacion.exigirLectura(usuario(sesion), año, cursoId);
            programacion.guardarUnidad(año, cursoId, id, numero, titulo, descripcion, bimestre);
            ra.addFlashAttribute("ok", id == 0 ? "Unidad creada." : "Unidad actualizada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("anio", año);
        ra.addAttribute("cursoId", cursoId);
        return "redirect:/programacion";
    }

    @PostMapping("/programacion/unidades/{id}/eliminar")
    public String eliminarUnidad(@PathVariable int id, @RequestParam(name = "anio") int año,
                                 @RequestParam(required = false) Integer cursoId, HttpSession sesion, RedirectAttributes ra) {
        try {
            UnidadAprendizaje unidad = programacion.obtenerUnidad(id);
            programacion.exigirLectura(usuario(sesion), año, unidad.getCursoId());
            programacion.eliminarUnidad(id);
            ra.addFlashAttribute("ok", "Unidad eliminada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("anio", año);
        if (cursoId != null) {
            ra.addAttribute("cursoId", cursoId);
        }
        return "redirect:/programacion";
    }

    // ================================================================== Sesiones (planificación semanal)
    @GetMapping("/sesiones")
    public String sesiones(@RequestParam(name = "anio", required = false) Integer año,
                           @RequestParam(required = false) Integer cursoId,
                           @RequestParam(required = false) Integer bimestre,
                           @RequestParam(required = false) Integer unidad,
                           @RequestParam(required = false, defaultValue = "") String q,
                           @RequestParam(required = false, defaultValue = "false") boolean pendientes,
                           @RequestParam(required = false) Integer tam,
                           @RequestParam(required = false) Integer pag,
                           HttpSession sesion, Model model) {
        Usuario u = usuario(sesion);
        int a = año != null ? año : facade.añoActual();
        List<Curso> cursos = programacion.cursosVisibles(u, a);
        model.addAttribute("anio", a);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("cursos", cursos);
        Curso curso = buscarCurso(cursos, cursoId);
        if (curso == null && !cursos.isEmpty()) {
            curso = cursos.get(0); // con un solo curso (docente) entra directo a su planificación
        }
        if (curso == null) {
            model.addAttribute("sinCursos", true);
            return "programacion/sesiones";
        }
        List<SemanaDTO> todas = programacion.semanas(a, curso.getId());
        List<SemanaDTO> filtradas = programacion.semanasFiltradas(a, curso.getId(), bimestre, unidad, q, pendientes);
        int t = Pagina.tamañoValido(tam);
        // Al abrir sin página, se muestra la que contiene la semana actual (si hoy cae dentro del año)
        LocalDate hoy = LocalDate.now();
        int actual = todas.stream().filter(s -> !hoy.isBefore(s.getInicio()) && !hoy.isAfter(s.getFin()))
                .mapToInt(SemanaDTO::getNumero).findFirst().orElse(0);
        int paginaPedida = pag != null ? pag : paginaDe(filtradas, actual, t);
        Pagina<SemanaDTO> pagina = Pagina.de(filtradas, paginaPedida, t);

        int porSemana = programacion.sesionesPorSemana();
        long planificadas = programacion.sesionesPlanificadas(a, curso.getId());
        model.addAttribute("curso", curso);
        model.addAttribute("cursoSel", curso.getId());
        model.addAttribute("bimestreSel", bimestre);
        model.addAttribute("unidadSel", unidad);
        model.addAttribute("q", q);
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("tam", pagina.getTam());
        model.addAttribute("pg", pagina);
        model.addAttribute("unidades", programacion.unidades(a, curso.getId()));
        model.addAttribute("bimestres", periodos.periodos(a));
        model.addAttribute("sesionesPorSemana", porSemana);
        model.addAttribute("semanaActual", actual);
        model.addAttribute("totalSemanas", todas.size());
        model.addAttribute("planificadas", planificadas);
        model.addAttribute("porcentaje", todas.isEmpty() ? 0 : Math.min(100, Math.round(100f * planificadas / (todas.size() * porSemana))));
        model.addAttribute("semanasPendientes", todas.stream().filter(s -> s.getPlanificadas() < porSemana).count());
        return "programacion/sesiones";
    }

    /** Página (1-based) de la lista filtrada en la que está la semana indicada; 1 si no aparece. */
    private static int paginaDe(List<SemanaDTO> lista, int semana, int tam) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getNumero() == semana) {
                return i / tam + 1;
            }
        }
        return 1;
    }

    /** Campos: s_{semana}_{n} (tema) y u_{semana}_{n} (unidad); solo llegan las semanas de la página mostrada. */
    @PostMapping("/sesiones/guardar")
    public String guardarSesiones(@RequestParam(name = "anio") int año, @RequestParam int cursoId,
                                  @RequestParam Map<String, String> params, HttpSession sesion, RedirectAttributes ra) {
        try {
            programacion.exigirLectura(usuario(sesion), año, cursoId);
            int n = programacion.guardarSesiones(año, cursoId, params);
            ra.addFlashAttribute("ok", "Planificación guardada (" + n + " sesión(es) con tema en este curso).");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("anio", año);
        ra.addAttribute("cursoId", cursoId);
        // Se conservan los filtros para seguir trabajando en el mismo lugar
        for (String clave : new String[]{"bimestre", "unidad", "q", "pendientes", "tam", "pag"}) {
            String v = params.get("f_" + clave);
            if (v != null && !v.isBlank()) {
                ra.addAttribute(clave, v);
            }
        }
        return "redirect:/sesiones";
    }
}
