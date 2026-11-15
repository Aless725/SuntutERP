package com.suntur.controller.estudiante;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.estudiante.Estudiante;

/** Módulo de estudiantes: directorio con filtros por año, sección y curso; alta, edición y baja lógica. */
@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    private static final int TAM_PAGINA = 25;

    private final SunturFacade facade;

    public EstudianteController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public String listar(@RequestParam(required = false, defaultValue = "") String q,
                         @RequestParam(required = false, defaultValue = "ACTIVO") String estado,
                         @RequestParam(name = "anio", required = false) Integer año,
                         @RequestParam(required = false) Integer seccionId,
                         @RequestParam(required = false) Integer cursoId,
                         @RequestParam(required = false, defaultValue = "1") int pagina,
                         HttpServletRequest request, Model model) {
        int añoFiltro = año != null ? año : facade.añoActual();
        Set<Integer> permitidas = AuthInterceptor.permitidas(request);
        List<EstudianteListaDTO> todos = facade.buscarEstudiantes(q, estado, añoFiltro, seccionId, cursoId, permitidas);

        int total = todos.size();
        int totalPaginas = Math.max(1, (total + TAM_PAGINA - 1) / TAM_PAGINA);
        int pag = Math.min(Math.max(pagina, 1), totalPaginas);
        int desde = (pag - 1) * TAM_PAGINA;

        model.addAttribute("estudiantes", todos.subList(desde, Math.min(desde + TAM_PAGINA, total)));
        model.addAttribute("total", total);
        model.addAttribute("pagina", pag);
        model.addAttribute("totalPaginas", totalPaginas);
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        model.addAttribute("anioFiltro", añoFiltro);
        model.addAttribute("seccionId", seccionId);
        model.addAttribute("cursoId", cursoId);
        model.addAttribute("secciones", facade.listarSeccionesPara(permitidas));
        model.addAttribute("cursos", facade.listarCursos());
        return "estudiantes/lista";
    }

    @GetMapping("/{id:\\d+}")
    public String ficha(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("f", facade.fichaEstudiante(id));
            return "estudiantes/ficha";
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/estudiantes";
        }
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable int id, RedirectAttributes ra) {
        try {
            facade.reactivarEstudiante(id);
            ra.addFlashAttribute("ok", "Estudiante reactivado.");
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/estudiantes/" + id;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("e", new Estudiante());
        return "estudiantes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("e", facade.obtenerEstudiante(id));
            return "estudiantes/form";
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/estudiantes";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(defaultValue = "0") int id,
                          @RequestParam String dni, @RequestParam String nombres, @RequestParam String apellidos,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaNacimiento,
                          @RequestParam(required = false) String direccion,
                          @RequestParam(required = false) String apoderado,
                          @RequestParam(required = false) String telefonoApoderado,
                          Model model, RedirectAttributes ra) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setDni(dni);
        e.setNombres(nombres);
        e.setApellidos(apellidos);
        e.setFechaNacimiento(fechaNacimiento);
        e.setDireccion(direccion);
        e.setApoderado(apoderado);
        e.setTelefonoApoderado(telefonoApoderado);
        try {
            facade.guardarEstudiante(e);
            ra.addFlashAttribute("ok", id == 0 ? "Estudiante registrado correctamente." : "Datos actualizados.");
            return "redirect:/estudiantes";
        } catch (NegocioException ex) {
            model.addAttribute("e", e);
            model.addAttribute("error", ex.getMessage());
            return "estudiantes/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable int id, RedirectAttributes ra) {
        facade.eliminarEstudiante(id);
        ra.addFlashAttribute("ok", "Estudiante dado de baja.");
        return "redirect:/estudiantes";
    }
}
