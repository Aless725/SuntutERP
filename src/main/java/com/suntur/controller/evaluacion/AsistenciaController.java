package com.suntur.controller.evaluacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.evaluacion.ReporteAsistenciaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.evaluacion.AsistenciaService;
import com.suntur.util.LibroExcel;

import jakarta.servlet.http.HttpServletRequest;

/** Registro diario de asistencia por sección, reporte por rango de fechas y exportación a Excel. */
@Controller
@RequestMapping("/asistencias")
public class AsistenciaController {

    private final SunturFacade facade;
    private final AsistenciaService asistencia;
    private final ConfiguracionService configuracion;

    public AsistenciaController(SunturFacade facade, AsistenciaService asistencia, ConfiguracionService configuracion) {
        this.facade = facade;
        this.asistencia = asistencia;
        this.configuracion = configuracion;
    }

    @GetMapping
    public String formulario(@RequestParam(required = false) Integer seccionId,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                             Model model, HttpServletRequest request) {
        LocalDate dia = fecha != null ? fecha : LocalDate.now();
        model.addAttribute("secciones", facade.listarSeccionesPara(AuthInterceptor.permitidas(request)));
        model.addAttribute("seccionId", seccionId);
        model.addAttribute("fecha", dia);
        model.addAttribute("hoy", LocalDate.now());
        if (seccionId != null) {
            model.addAttribute("filas", asistencia.listarAsistencia(seccionId, dia, facade.añoActual()));
        }
        return "asistencias/registro";
    }

    /** Los campos del formulario se llaman asis_{idMatricula} (P, T, F o J) y obs_{idMatricula} (observación). */
    @PostMapping("/guardar")
    public String guardar(@RequestParam int seccionId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam Map<String, String> params, RedirectAttributes ra) {
        Map<Integer, String> estados = new LinkedHashMap<>();
        Map<Integer, String> observaciones = new LinkedHashMap<>();
        params.forEach((clave, valor) -> {
            try {
                if (clave.startsWith("asis_")) {
                    estados.put(Integer.parseInt(clave.substring(5)), valor);
                } else if (clave.startsWith("obs_")) {
                    observaciones.put(Integer.parseInt(clave.substring(4)), valor);
                }
            } catch (NumberFormatException ignorar) {
                // campo ajeno al formulario: se ignora
            }
        });
        try {
            int n = asistencia.guardarAsistencia(estados, observaciones, fecha);
            ra.addFlashAttribute("ok", "Asistencia guardada (" + n + " alumno(s)).");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        ra.addAttribute("seccionId", seccionId);
        ra.addAttribute("fecha", fecha.toString());
        return "redirect:/asistencias";
    }

    // ------------------------------------------------------------------ Reporte
    @GetMapping("/reporte")
    public String reporte(@RequestParam(required = false) Integer seccionId,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                          Model model, HttpServletRequest request) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate ini = desde != null ? desde : fin.withDayOfMonth(1);
        model.addAttribute("secciones", facade.listarSeccionesPara(AuthInterceptor.permitidas(request)));
        model.addAttribute("seccionId", seccionId);
        model.addAttribute("desde", ini);
        model.addAttribute("hasta", fin);
        model.addAttribute("hoy", LocalDate.now());
        if (seccionId != null) {
            try {
                model.addAttribute("r", asistencia.reporte(seccionId, facade.añoActual(), ini, fin));
            } catch (NegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "asistencias/reporte";
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam int seccionId,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        ReporteAsistenciaDTO r = asistencia.reporte(seccionId, facade.añoActual(), desde, hasta);
        List<String> cab = new ArrayList<>(List.of("N°", "Estudiante"));
        r.getFechas().forEach(f -> cab.add(f.getDayOfMonth() + "/" + f.getMonthValue()));
        cab.addAll(List.of("Presentes", "Tardanzas", "Faltas", "Justificadas", "% asistencia", "En riesgo"));
        List<List<Object>> filas = new ArrayList<>();
        int n = 1;
        for (ReporteAsistenciaDTO.Fila f : r.getFilas()) {
            List<Object> fila = new ArrayList<>(List.of(n++, f.getEstudiante()));
            fila.addAll(f.getMarcas());
            fila.add(f.getPresentes());
            fila.add(f.getTardanzas());
            fila.add(f.getFaltas());
            fila.add(f.getJustificadas());
            fila.add(f.getPorcentaje() == null ? "" : (Object) (Math.round(f.getPorcentaje() * 10) / 10.0));
            fila.add(f.isEnRiesgo() ? "Sí" : "No");
            filas.add(fila);
        }
        String ie = configuracion.texto(ConfiguracionService.IE_NOMBRE);
        byte[] datos = new LibroExcel().hoja("Asistencia", ie + " · Asistencia",
                "Del " + LibroExcel.fecha(desde) + " al " + LibroExcel.fecha(hasta)
                        + " · P presente, T tardanza, F falta, J justificada", cab, filas).bytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"asistencia.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, LibroExcel.TIPO_XLSX)
                .body(datos);
    }
}
