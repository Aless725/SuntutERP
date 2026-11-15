package com.suntur.controller.docente;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.dto.docente.DocenteDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;

/** Módulo de docentes: directorio del personal y ficha central (datos personales y secciones asignadas). */
@Controller
@RequestMapping("/docentes")
public class DocenteController {

    private final SunturFacade facade;

    public DocenteController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public String listar(@RequestParam(required = false, defaultValue = "") String q,
                         @RequestParam(required = false, defaultValue = "ACTIVO") String estado, Model model) {
        model.addAttribute("docentes", facade.listarDocentes(q, estado));
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        return "docentes/lista";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            cargarFormulario(model, facade.obtenerDocente(id));
            return "docentes/form";
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/docentes";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam int id,
                          @RequestParam(required = false) String dni,
                          @RequestParam(required = false) String telefono,
                          @RequestParam(required = false) String especialidad,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaIngreso,
                          @RequestParam(required = false) String direccion,
                          @RequestParam(required = false) Set<Integer> secciones,
                          Model model, RedirectAttributes ra) {
        try {
            facade.guardarPerfilDocente(id, dni, telefono, especialidad, fechaIngreso, direccion,
                    secciones == null ? new HashSet<>() : secciones);
            ra.addFlashAttribute("ok", "Datos del docente actualizados.");
            return "redirect:/docentes";
        } catch (NegocioException ex) {
            DocenteDTO d = facade.obtenerDocente(id);
            d.setDni(dni);
            d.setTelefono(telefono);
            d.setEspecialidad(especialidad);
            d.setFechaIngreso(fechaIngreso);
            d.setDireccion(direccion);
            cargarFormulario(model, d);
            model.addAttribute("seccionesDocente", secciones == null ? new HashSet<Integer>() : secciones);
            model.addAttribute("error", ex.getMessage());
            return "docentes/form";
        }
    }

    private void cargarFormulario(Model model, DocenteDTO d) {
        model.addAttribute("d", d);
        model.addAttribute("alcanceTotal", facade.alcanceTotal(d.getRol()));
        model.addAttribute("secciones", facade.listarSeccionesPara(null));
        if (!model.containsAttribute("seccionesDocente")) {
            model.addAttribute("seccionesDocente", facade.seccionesDeUsuario(d.getId()));
        }
    }
}
