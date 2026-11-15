package com.suntur.controller.configuracion;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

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
import com.suntur.model.academico.Periodo;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.configuracion.ApiKeyService;
import com.suntur.service.configuracion.ConfiguracionService;

/** Configuración del sistema: parámetros generales, bimestres del año y claves de la API de integración. */
@Controller
@RequestMapping("/configuracion")
public class ConfiguracionController {

    private final SunturFacade facade;
    private final ConfiguracionService configuracion;
    private final PeriodoService periodos;
    private final ApiKeyService apiKeys;

    public ConfiguracionController(SunturFacade facade, ConfiguracionService configuracion,
                                   PeriodoService periodos, ApiKeyService apiKeys) {
        this.facade = facade;
        this.configuracion = configuracion;
        this.periodos = periodos;
        this.apiKeys = apiKeys;
    }

    // ------------------------------------------------------------------ General
    @GetMapping
    public String general(Model model) {
        model.addAttribute("parametros", configuracion.listar());
        return "configuracion/general";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Map<String, String> params, RedirectAttributes ra) {
        try {
            configuracion.guardar(params);
            ra.addFlashAttribute("ok", "Configuración guardada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion";
    }

    @PostMapping("/restablecer")
    public String restablecer(RedirectAttributes ra) {
        configuracion.restablecerTodo();
        ra.addFlashAttribute("ok", "Se restablecieron los valores por defecto.");
        return "redirect:/configuracion";
    }

    // ------------------------------------------------------------------ Periodos (bimestres)
    @GetMapping("/periodos")
    public String periodos(@RequestParam(name = "anio", required = false) Integer año, Model model) {
        int a = año != null ? año : facade.añoActual();
        model.addAttribute("anio", a);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("periodos", periodos.periodos(a));
        return "configuracion/periodos";
    }

    /** Campos: nombre_1..4, inicio_1..4, fin_1..4. */
    @PostMapping("/periodos/guardar")
    public String guardarPeriodos(@RequestParam(name = "anio") int año, @RequestParam Map<String, String> params,
                                  RedirectAttributes ra) {
        try {
            List<Periodo> nuevos = new ArrayList<>();
            for (int i = 1; i <= 4; i++) {
                Periodo p = new Periodo();
                p.setNombre(params.get("nombre_" + i));
                p.setFechaInicio(fecha(params.get("inicio_" + i), i));
                p.setFechaFin(fecha(params.get("fin_" + i), i));
                nuevos.add(p);
            }
            periodos.actualizar(año, nuevos);
            ra.addFlashAttribute("ok", "Bimestres actualizados.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("anio", año);
        return "redirect:/configuracion/periodos";
    }

    private static LocalDate fecha(String texto, int periodo) {
        try {
            return texto == null || texto.isBlank() ? null : LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new NegocioException("Bimestre " + periodo + ": fecha no válida.");
        }
    }

    @PostMapping("/periodos/{numero}/cerrar")
    public String cerrarPeriodo(@PathVariable int numero, @RequestParam(name = "anio") int año, RedirectAttributes ra) {
        return cambiarEstado(numero, año, true, ra);
    }

    @PostMapping("/periodos/{numero}/abrir")
    public String abrirPeriodo(@PathVariable int numero, @RequestParam(name = "anio") int año, RedirectAttributes ra) {
        return cambiarEstado(numero, año, false, ra);
    }

    private String cambiarEstado(int numero, int año, boolean cerrar, RedirectAttributes ra) {
        try {
            periodos.cambiarEstado(año, numero, cerrar);
            ra.addFlashAttribute("ok", cerrar
                    ? "Bimestre cerrado: ya no se pueden crear ni calificar tareas en él."
                    : "Bimestre reabierto.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("anio", año);
        return "redirect:/configuracion/periodos";
    }

    // ------------------------------------------------------------------ API de integración
    @GetMapping("/api")
    public String api(HttpServletRequest request, Model model) {
        String base = request.getScheme() + "://" + request.getServerName()
                + (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort())
                + request.getContextPath();
        model.addAttribute("claves", apiKeys.listar());
        model.addAttribute("urlBase", base + "/api/v1");
        return "configuracion/api";
    }

    @PostMapping("/api/crear")
    public String crearClave(@RequestParam String nombre, RedirectAttributes ra) {
        try {
            ra.addFlashAttribute("nuevaClave", apiKeys.crear(nombre));
            ra.addFlashAttribute("ok", "Clave creada. Cópiala ahora: no se volverá a mostrar completa.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion/api";
    }

    @PostMapping("/api/{id}/activar")
    public String activar(@PathVariable int id, RedirectAttributes ra) {
        return cambiarClave(id, true, ra);
    }

    @PostMapping("/api/{id}/desactivar")
    public String desactivar(@PathVariable int id, RedirectAttributes ra) {
        return cambiarClave(id, false, ra);
    }

    private String cambiarClave(int id, boolean activo, RedirectAttributes ra) {
        try {
            apiKeys.cambiarActivo(id, activo);
            ra.addFlashAttribute("ok", activo ? "Clave activada." : "Clave desactivada: el sistema que la usaba ya no podrá consultar.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion/api";
    }

    @PostMapping("/api/{id}/eliminar")
    public String eliminarClave(@PathVariable int id, RedirectAttributes ra) {
        try {
            apiKeys.eliminar(id);
            ra.addFlashAttribute("ok", "Clave eliminada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion/api";
    }
}
