package com.suntur.controller.reporte;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;

/** Reportes e informes: resumen general, boleta de notas y exportación a CSV. */
@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final SunturFacade facade;

    public ReporteController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public String reportes(Model model) {
        int año = facade.añoActual();
        model.addAttribute("resumen", facade.resumen(año));
        model.addAttribute("promedios", facade.promediosPorSeccion(año));
        model.addAttribute("matriculas", facade.listarMatriculas(año));
        model.addAttribute("pendientes", facade.listarPagos(año, "PENDIENTE"));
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
    public String libretas(@org.springframework.web.bind.annotation.RequestParam(required = false) Integer seccionId,
                           jakarta.servlet.http.HttpServletRequest request, Model model) {
        int año = facade.añoActual();
        model.addAttribute("secciones", facade.listarSeccionesPara(com.suntur.config.AuthInterceptor.permitidas(request)));
        model.addAttribute("seccionId", seccionId);
        if (seccionId != null) {
            List<com.suntur.dto.evaluacion.BoletaDTO> libretas = new java.util.ArrayList<>();
            for (MatriculaDTO m : facade.listarMatriculas(año)) {
                if (m.getSeccionId() == seccionId && !m.isAnulada()) {
                    libretas.add(facade.boleta(m.getId()));
                }
            }
            libretas.sort(java.util.Comparator.comparing(b -> b.getMatricula().getEstudiante()));
            model.addAttribute("libretas", libretas);
        }
        return "reportes/libretas";
    }

    @GetMapping("/matriculas.csv")
    public void matriculasCsv(HttpServletResponse response) throws IOException {
        List<MatriculaDTO> lista = facade.listarMatriculas(facade.añoActual());
        PrintWriter out = abrirCsv(response, "matriculas-" + facade.añoActual() + ".csv");
        out.println("DNI;Estudiante;Seccion;Anio;Fecha;Estado");
        for (MatriculaDTO m : lista) {
            out.println(String.join(";", csv(m.getDni()), csv(m.getEstudiante()), csv(m.getSeccion()),
                    String.valueOf(m.getAño()), String.valueOf(m.getFecha()), csv(m.getEstado())));
        }
        out.flush();
    }

    @GetMapping("/pagos.csv")
    public void pagosCsv(HttpServletResponse response) throws IOException {
        List<PagoDTO> lista = facade.listarPagos(facade.añoActual(), "");
        PrintWriter out = abrirCsv(response, "pagos-" + facade.añoActual() + ".csv");
        out.println("Estudiante;Seccion;Actividad;Monto;Estado;FechaPago");
        for (PagoDTO p : lista) {
            out.println(String.join(";", csv(p.getEstudiante()), csv(p.getSeccion()), csv(p.getActividad()),
                    String.valueOf(p.getMonto()), csv(p.getEstado()),
                    p.getFechaPago() == null ? "" : p.getFechaPago().toString()));
        }
        out.flush();
    }

    private PrintWriter abrirCsv(HttpServletResponse response, String nombre) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
        PrintWriter out = response.getWriter();
        out.print('﻿'); // BOM para que Excel reconozca UTF-8
        return out;
    }

    /** Escapa un campo CSV y neutraliza fórmulas (=, +, -, @) para evitar inyección en Excel. */
    private static String csv(String valor) {
        if (valor == null) {
            return "";
        }
        String v = valor;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
