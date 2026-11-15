package com.suntur.controller.academico;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Curso;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.academico.ProgramacionService;

/** Programación curricular del curso (administración): unidades de aprendizaje y sesiones por semana. */
@Controller
@RequestMapping("/academico/cursos/{cursoId}")
public class ProgramacionController {

    private final SunturFacade facade;
    private final ProgramacionService programacion;
    private final PeriodoService periodos;

    public ProgramacionController(SunturFacade facade, ProgramacionService programacion, PeriodoService periodos) {
        this.facade = facade;
        this.programacion = programacion;
        this.periodos = periodos;
    }

    private static String volver(RedirectAttributes ra, int cursoId, int año) {
        ra.addAttribute("anio", año);
        return "redirect:/academico/cursos/" + cursoId + "/programacion";
    }

    @GetMapping("/programacion")
    public String ver(@PathVariable int cursoId, @RequestParam(name = "anio", required = false) Integer año,
                      @RequestParam(required = false) Integer unidad, Model model, RedirectAttributes ra) {
        int a = año != null ? año : facade.añoActual();
        try {
            Curso curso = facade.obtenerCurso(cursoId);
            model.addAttribute("curso", curso);
            model.addAttribute("anio", a);
            model.addAttribute("anios", facade.listarAños());
            model.addAttribute("unidades", programacion.unidades(a, cursoId));
            model.addAttribute("semanas", programacion.semanas(a, cursoId));
            model.addAttribute("bimestres", periodos.periodos(a));
            model.addAttribute("sesionesPorSemana", programacion.sesionesPorSemana());
            model.addAttribute("semanasIniciales", programacion.semanasIniciales());
            model.addAttribute("soloLectura", false);
            model.addAttribute("siguienteNumero", programacion.siguienteNumeroUnidad(a, cursoId));
            if (unidad != null) {
                model.addAttribute("edicion", programacion.obtenerUnidad(unidad));
            }
            return "academico/programacion";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/academico/cursos";
        }
    }

    @PostMapping("/unidades/guardar")
    public String guardarUnidad(@PathVariable int cursoId, @RequestParam(name = "anio") int año,
                                @RequestParam(defaultValue = "0") int id, @RequestParam int numero,
                                @RequestParam String titulo, @RequestParam(required = false) String descripcion,
                                @RequestParam int bimestre, RedirectAttributes ra) {
        try {
            programacion.guardarUnidad(año, cursoId, id, numero, titulo, descripcion, bimestre);
            ra.addFlashAttribute("ok", id == 0 ? "Unidad creada." : "Unidad actualizada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return volver(ra, cursoId, año);
    }

    @PostMapping("/unidades/{id}/eliminar")
    public String eliminarUnidad(@PathVariable int cursoId, @PathVariable int id,
                                 @RequestParam(name = "anio") int año, RedirectAttributes ra) {
        try {
            programacion.eliminarUnidad(id);
            ra.addFlashAttribute("ok", "Unidad eliminada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return volver(ra, cursoId, año);
    }

    /** Campos del formulario: s_{semana}_{n} (título de la sesión) y u_{semana}_{n} (unidad). */
    @PostMapping("/sesiones/guardar")
    public String guardarSesiones(@PathVariable int cursoId, @RequestParam(name = "anio") int año,
                                  @RequestParam Map<String, String> params, RedirectAttributes ra) {
        try {
            int n = programacion.guardarSesiones(año, cursoId, params);
            ra.addFlashAttribute("ok", "Programación guardada (" + n + " sesión(es) planificada(s)).");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return volver(ra, cursoId, año);
    }
}
