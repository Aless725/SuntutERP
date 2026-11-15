package com.suntur.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Seccion;

/** Tablero: indicadores del año, asistencia de hoy, pendientes, ocupación de aforo y rendimiento por sección. */
@Controller
public class DashboardController {

    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-PE"));

    private final SunturFacade facade;
    private final com.suntur.service.tramite.TramiteService tramites;

    public DashboardController(SunturFacade facade, com.suntur.service.tramite.TramiteService tramites) {
        this.facade = facade;
        this.tramites = tramites;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String acceso, HttpServletRequest request, Model model) {
        int año = facade.añoActual();
        Set<Integer> permitidas = AuthInterceptor.permitidas(request);
        List<PromedioSeccionDTO> promedios = facade.promediosPorSeccion(año);
        List<SeccionAforoDTO> aforo = facade.listarSeccionesAforo(año);
        if (permitidas != null) {
            // Rol sin alcance total: solo ve sus secciones y no los totales generales.
            Set<String> etiquetas = facade.listarSeccionesPara(permitidas).stream()
                    .map(Seccion::getEtiqueta).collect(Collectors.toSet());
            promedios = promedios.stream().filter(p -> etiquetas.contains(p.getSeccion())).toList();
            aforo = aforo.stream().filter(s -> permitidas.contains(s.getId())).toList();
        }
        // Solo secciones con alumnos ocupan espacio en el gráfico de aforo.
        List<SeccionAforoDTO> ocupacion = aforo.stream().filter(s -> s.getMatriculados() > 0 || s.isLlena()).toList();

        model.addAttribute("alcanceTotal", permitidas == null);
        model.addAttribute("tramitesPendientes", tramites.contarPendientes());
        model.addAttribute("tramitesVencidos", tramites.contarVencidos());
        model.addAttribute("resumen", facade.resumen(año));
        model.addAttribute("promedios", promedios);
        model.addAttribute("aforo", ocupacion);
        model.addAttribute("vacantesDisponibles", aforo.stream().mapToInt(SeccionAforoDTO::getDisponibles).sum());
        model.addAttribute("seccionesLlenas", aforo.stream().filter(s -> s.isLlena()).count());
        model.addAttribute("fechaHoy", LocalDate.now().format(FECHA_LARGA));
        if ("denegado".equals(acceso)) {
            model.addAttribute("error", "No tienes permiso para acceder a esa sección.");
        }
        return "dashboard";
    }
}
