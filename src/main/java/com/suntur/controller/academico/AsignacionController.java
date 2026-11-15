package com.suntur.controller.academico;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.CoberturaSeccionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;

/** Matriz de asignación Docente x Curso x Sección y edición de las franjas horarias de cada asignación. */
@Controller
@RequestMapping("/academico/asignaciones")
public class AsignacionController {

    private final SunturFacade facade;

    public AsignacionController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public String matriz(@RequestParam(name = "anio", required = false) Integer año,
                         @RequestParam(required = false, defaultValue = "Primaria") String nivel,
                         @RequestParam(required = false) Integer grado,
                         @RequestParam(required = false) Integer seccion, Model model) {
        int a = año != null ? año : facade.añoActual();
        List<AsignacionDTO> asignaciones = facade.listarAsignaciones(a);
        List<CoberturaSeccionDTO> cobertura = facade.coberturaSecciones(a, nivel, grado, asignaciones);
        // Sección en edición: la pedida si está en el filtro; si no, la primera con pendientes o la primera.
        CoberturaSeccionDTO actual = cobertura.stream()
                .filter(c -> seccion != null && c.getSeccion().getId() == seccion).findFirst()
                .orElse(cobertura.stream().filter(c -> !c.isCompleta()).findFirst()
                        .orElse(cobertura.isEmpty() ? null : cobertura.get(0)));
        Map<String, AsignacionDTO> mapa = new HashMap<>();
        for (AsignacionDTO d : asignaciones) {
            mapa.put(d.getSeccionId() + "-" + d.getCursoId(), d);
        }
        model.addAttribute("anioFiltro", a);
        model.addAttribute("nivel", nivel);
        model.addAttribute("grado", grado);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("grados", facade.listarGrados());
        model.addAttribute("cobertura", cobertura);
        model.addAttribute("actual", actual);
        model.addAttribute("cursos", facade.listarCursos());
        model.addAttribute("mapa", mapa);
        model.addAttribute("cargas", facade.cargasDocentes(a));
        model.addAttribute("cargaMaxima", facade.cargaMaximaHoras());
        return "academico/asignaciones";
    }

    /** Parámetros por celda: doc_{seccion}_{curso} = id de docente (vacío = sin asignar), hrs_{seccion}_{curso}. */
    @PostMapping("/guardar")
    public String guardar(@RequestParam(name = "anio") int año, @RequestParam String nivel,
                          @RequestParam(required = false) Integer grado,
                          @RequestParam(required = false) Integer seccion,
                          @RequestParam(name = "seccionIds") List<Integer> seccionIds,
                          @RequestParam Map<String, String> params, RedirectAttributes ra) {
        String volver = redirigir(año, nivel, grado, seccion);
        List<AsignacionDTO> deseadas = new ArrayList<>();
        try {
            for (Map.Entry<String, String> e : params.entrySet()) {
                if (!e.getKey().startsWith("doc_") || e.getValue() == null || e.getValue().isBlank()) {
                    continue;
                }
                String[] partes = e.getKey().split("_");
                if (partes.length != 3) {
                    continue;
                }
                AsignacionDTO d = new AsignacionDTO();
                d.setAño(año);
                d.setSeccionId(entero(partes[1]));
                d.setCursoId(entero(partes[2]));
                d.setUsuarioId(entero(e.getValue()));
                String horas = params.get("hrs_" + partes[1] + "_" + partes[2]);
                d.setHorasSemanales(horas == null || horas.isBlank() ? 2 : entero(horas));
                deseadas.add(d);
            }
            int cambios = facade.guardarMatrizAsignacion(año, seccionIds, deseadas);
            ra.addFlashAttribute("ok", cambios == 0 ? "No había cambios que guardar." : cambios + " cambio(s) guardado(s).");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage() + " No se guardó ningún cambio.");
        }
        return volver;
    }

    @PostMapping("/copiar")
    public String copiar(@RequestParam int origen, @RequestParam int destino, @RequestParam String nivel,
                         @RequestParam(required = false) Integer grado,
                         @RequestParam(required = false) Integer seccion, RedirectAttributes ra) {
        try {
            int n = facade.copiarAsignaciones(origen, destino);
            ra.addFlashAttribute("ok", n + " asignación(es) copiada(s) de " + origen + " a " + destino + ".");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return redirigir(destino, nivel, grado, seccion);
    }

    // ------------------------------------------------------------------ Horario de una asignación
    @GetMapping("/{id}/horario")
    public String horario(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            AsignacionDTO a = facade.obtenerAsignacion(id);
            model.addAttribute("a", a);
            model.addAttribute("bloques", facade.bloquesDeAsignacion(id));
            model.addAttribute("semanaDocente", facade.horarioDelDocente(a.getAño(), a.getUsuarioId()));
            return "academico/horario";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/academico/asignaciones";
        }
    }

    @PostMapping("/{id}/horario/agregar")
    public String agregarBloque(@PathVariable int id, @RequestParam int dia,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime inicio,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime fin,
                                RedirectAttributes ra) {
        try {
            facade.agregarBloque(id, dia, inicio, fin);
            ra.addFlashAttribute("ok", "Franja agregada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/academico/asignaciones/" + id + "/horario";
    }

    @PostMapping("/{id}/horario/{bloqueId}/eliminar")
    public String eliminarBloque(@PathVariable int id, @PathVariable int bloqueId, RedirectAttributes ra) {
        try {
            facade.eliminarBloque(bloqueId);
            ra.addFlashAttribute("ok", "Franja eliminada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/academico/asignaciones/" + id + "/horario";
    }

    private static int entero(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            throw new NegocioException("Hay un dato numérico no válido en la matriz.");
        }
    }

    private static String redirigir(int año, String nivel, Integer grado, Integer seccion) {
        return "redirect:/academico/asignaciones?anio=" + año + "&nivel=" + nivel + (grado != null ? "&grado=" + grado : "")
                + (seccion != null ? "&seccion=" + seccion : "");
    }
}
