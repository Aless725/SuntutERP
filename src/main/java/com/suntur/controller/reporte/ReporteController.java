package com.suntur.controller.reporte;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.util.Pagina;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Reportes e informes: resumen general, rendimiento, boletas y pagos pendientes (cada listado paginado
 * de 10, 20 o 30 filas), más boleta individual y libretas por sección. Las descargas son en Excel
 * (ver {@code DatosController}).
 */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final SunturFacade facade;

    public ReporteController(SunturFacade facade) {
        this.facade = facade;
    }

    /**
     * pS, pB y pP son la página actual de cada tabla (rendimiento, boletas y pagos); tam es el tamaño
     * de página compartido. Cada tabla se pagina por separado para no perder el lugar en las otras.
     */
    @GetMapping
    public String reportes(@RequestParam(required = false) Integer tam,
                           @RequestParam(required = false, defaultValue = "1") int pS,
                           @RequestParam(required = false, defaultValue = "1") int pB,
                           @RequestParam(required = false, defaultValue = "1") int pP,
                           Model model) {
        int año = facade.añoActual();
        int t = Pagina.tamañoValido(tam);
        Pagina<?> rendimiento = Pagina.de(facade.promediosPorSeccion(año), pS, t);
        Pagina<?> boletas = Pagina.de(facade.listarMatriculas(año), pB, t);
        Pagina<?> pagos = Pagina.de(facade.listarPagos(año, "PENDIENTE"), pP, t);
        model.addAttribute("resumen", facade.resumen(año));
        model.addAttribute("rendimiento", rendimiento);
        model.addAttribute("boletas", boletas);
        model.addAttribute("pagosPend", pagos);
        model.addAttribute("tam", t);
        model.addAttribute("pS", rendimiento.getPagina());
        model.addAttribute("pB", boletas.getPagina());
        model.addAttribute("pP", pagos.getPagina());
        return "reportes/index";
    }

    @GetMapping("/boleta/{matriculaId}")
    public String boleta(@PathVariable int matriculaId, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("boleta", facade.boleta(matriculaId));
            return "reportes/boleta";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/reportes";
        }
    }

    /** Libretas de notas de toda una sección (una página por estudiante), listas para imprimir. */
    @GetMapping("/libretas")
    public String libretas(@RequestParam(required = false) Integer seccionId, HttpServletRequest request, Model model) {
        int año = facade.añoActual();
        model.addAttribute("secciones", facade.listarSeccionesPara(AuthInterceptor.permitidas(request)));
        model.addAttribute("seccionId", seccionId);
        if (seccionId != null) {
            List<BoletaDTO> libretas = new ArrayList<>();
            for (MatriculaDTO m : facade.listarMatriculas(año)) {
                if (m.getSeccionId() == seccionId && !m.isAnulada()) {
                    libretas.add(facade.boleta(m.getId()));
                }
            }
            libretas.sort(Comparator.comparing(b -> b.getMatricula().getEstudiante()));
            model.addAttribute("libretas", libretas);
        }
        return "reportes/libretas";
    }
}
