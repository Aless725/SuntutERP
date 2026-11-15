package com.suntur.controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Seccion;

@Controller
public class DashboardController {

    private final SunturFacade facade;

    public DashboardController(SunturFacade facade) {
        this.facade = facade;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String acceso, HttpServletRequest request, Model model) {
        int anio = facade.anioActual();
        Set<Integer> permitidas = AuthInterceptor.permitidas(request);
        List<PromedioSeccionDTO> promedios = facade.promediosPorSeccion(anio);
        if (permitidas != null) {
            // Rol sin alcance total: solo ve sus secciones y no los totales generales.
            Set<String> etiquetas = facade.listarSeccionesPara(permitidas).stream()
                    .map(Seccion::getEtiqueta).collect(Collectors.toSet());
            promedios = promedios.stream().filter(p -> etiquetas.contains(p.getSeccion())).toList();
        }
        model.addAttribute("alcanceTotal", permitidas == null);
        model.addAttribute("resumen", facade.resumen(anio));
        model.addAttribute("promedios", promedios);
        if ("denegado".equals(acceso)) {
            model.addAttribute("error", "No tienes permiso para acceder a esa sección.");
        }
        return "dashboard";
    }
}
