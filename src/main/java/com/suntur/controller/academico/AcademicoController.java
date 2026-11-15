package com.suntur.controller.academico;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Curso;

/**
 * Módulo de estructura académica: años lectivos, grados, secciones (con aforo) y cursos.
 * La asignación de docentes vive en {@link AsignacionController}. Toda la lógica está en SunturFacade.
 */
@Controller
@RequestMapping("/academico")
public class AcademicoController {

    private final SunturFacade facade;

    public AcademicoController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public String inicio() {
        return "redirect:/academico/anios";
    }

    // ------------------------------------------------------------------ Años lectivos
    @GetMapping("/anios")
    public String años(Model model) {
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("anioFijado", facade.añoFijadoPorConfiguracion());
        return "academico/anios";
    }

    @PostMapping("/anios/guardar")
    public String guardarAño(@RequestParam(name = "anio") int año,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                              @RequestParam(defaultValue = "true") boolean nuevo, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/anios", nuevo ? "Año lectivo creado." : "Fechas actualizadas.",
                () -> facade.guardarAño(año, inicio, fin, nuevo));
    }

    @PostMapping("/anios/{anio}/actual")
    public String marcarActual(@PathVariable("anio") int año, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/anios", "El año " + año + " es ahora el año actual.",
                () -> facade.marcarAñoActual(año));
    }

    @PostMapping("/anios/{anio}/cerrar")
    public String cerrar(@PathVariable("anio") int año, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/anios", "Año " + año + " cerrado.", () -> facade.cambiarEstadoAño(año, true));
    }

    @PostMapping("/anios/{anio}/reabrir")
    public String reabrir(@PathVariable("anio") int año, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/anios", "Año " + año + " reabierto.", () -> facade.cambiarEstadoAño(año, false));
    }

    @PostMapping("/anios/{anio}/eliminar")
    public String eliminarAño(@PathVariable("anio") int año, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/anios", "Año " + año + " eliminado.", () -> facade.eliminarAño(año));
    }

    // ------------------------------------------------------------------ Grados
    @GetMapping("/grados")
    public String grados(Model model) {
        model.addAttribute("grados", facade.listarGrados());
        return "academico/grados";
    }

    @PostMapping("/grados/guardar")
    public String crearGrado(@RequestParam String nivel, @RequestParam int numero, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/grados", "Grado registrado.", () -> facade.crearGrado(nivel, numero));
    }

    @PostMapping("/grados/{id}/eliminar")
    public String eliminarGrado(@PathVariable int id, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/grados", "Grado eliminado.", () -> facade.eliminarGrado(id));
    }

    // ------------------------------------------------------------------ Secciones y aforo
    @GetMapping("/secciones")
    public String secciones(@RequestParam(name = "anio", required = false) Integer año, Model model) {
        int a = año != null ? año : facade.añoActual();
        model.addAttribute("secciones", facade.listarSeccionesAforo(a));
        model.addAttribute("grados", facade.listarGrados());
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("anioFiltro", a);
        return "academico/secciones";
    }

    @GetMapping("/secciones/nueva")
    public String seccionNueva(Model model) {
        model.addAttribute("s", new SeccionAforoDTO());
        return formSeccion(model, true);
    }

    @GetMapping("/secciones/{id}/editar")
    public String seccionEditar(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("s", facade.obtenerSeccionAforo(id, facade.añoActual()));
            return formSeccion(model, false);
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/academico/secciones";
        }
    }

    private String formSeccion(Model model, boolean nueva) {
        model.addAttribute("grados", facade.listarGrados());
        model.addAttribute("nueva", nueva);
        return "academico/seccion-form";
    }

    @PostMapping("/secciones/guardar")
    public String guardarSeccion(@RequestParam(defaultValue = "0") int id, @RequestParam String nivel,
                                 @RequestParam int grado, @RequestParam String nombre,
                                 @RequestParam int vacantes, Model model, RedirectAttributes ra) {
        try {
            facade.guardarSeccionConAforo(id, nivel, grado, nombre, vacantes);
            ra.addFlashAttribute("ok", id == 0 ? "Sección creada." : "Sección actualizada.");
            return "redirect:/academico/secciones";
        } catch (NegocioException e) {
            SeccionAforoDTO s = new SeccionAforoDTO();
            s.setId(id);
            s.setNivel(nivel);
            s.setGrado(grado);
            s.setNombre(nombre);
            s.setVacantes(vacantes);
            model.addAttribute("s", s);
            model.addAttribute("error", e.getMessage());
            return formSeccion(model, id == 0);
        }
    }

    @PostMapping("/secciones/generar")
    public String generarSecciones(@RequestParam String nivel, @RequestParam int grado,
                                   @RequestParam int cantidad, @RequestParam int vacantes, RedirectAttributes ra) {
        try {
            int creadas = facade.generarSecciones(nivel, grado, cantidad, vacantes);
            ra.addFlashAttribute("ok", creadas + " sección(es) creada(s) en " + nivel + " " + grado + "°.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/academico/secciones";
    }

    @PostMapping("/secciones/{id}/eliminar")
    public String eliminarSeccion(@PathVariable int id, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/secciones", "Sección eliminada.", () -> facade.eliminarSeccion(id));
    }

    // ------------------------------------------------------------------ Cursos
    @GetMapping("/cursos")
    public String cursos(Model model) {
        model.addAttribute("cursos", facade.listarCursos());
        return "academico/cursos";
    }

    @GetMapping("/cursos/{id}/editar")
    public String cursoEditar(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("cursos", facade.listarCursos());
            model.addAttribute("edicion", facade.obtenerCurso(id));
            return "academico/cursos";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/academico/cursos";
        }
    }

    @PostMapping("/cursos/guardar")
    public String guardarCurso(@RequestParam(defaultValue = "0") int id, @RequestParam String nombre,
                               Model model, RedirectAttributes ra) {
        try {
            facade.guardarCurso(id, nombre);
            ra.addFlashAttribute("ok", id == 0 ? "Curso creado." : "Curso actualizado.");
            return "redirect:/academico/cursos";
        } catch (NegocioException e) {
            Curso c = new Curso();
            c.setId(id);
            c.setNombre(nombre);
            model.addAttribute("cursos", facade.listarCursos());
            model.addAttribute("edicion", c);
            model.addAttribute("error", e.getMessage());
            return "academico/cursos";
        }
    }

    @PostMapping("/cursos/{id}/eliminar")
    public String eliminarCurso(@PathVariable int id, RedirectAttributes ra) {
        return ejecutar(ra, "/academico/cursos", "Curso eliminado.", () -> facade.eliminarCurso(id));
    }

    // ------------------------------------------------------------------ utilidades
    private String ejecutar(RedirectAttributes ra, String destino, String exito, Runnable accion) {
        try {
            accion.run();
            ra.addFlashAttribute("ok", exito);
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + destino;
    }
}
