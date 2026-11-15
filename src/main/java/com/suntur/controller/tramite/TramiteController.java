package com.suntur.controller.tramite;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.tramite.TramiteDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.estudiante.EstudianteService;
import com.suntur.service.tramite.TramiteService;
import com.suntur.util.LibroExcel;

import jakarta.servlet.http.HttpSession;

/** Trámites de la institución: solicitud, seguimiento, documento imprimible y entrega. */
@Controller
@RequestMapping("/tramites")
public class TramiteController {

    private final TramiteService tramites;
    private final EstudianteService estudiantes;
    private final ConfiguracionService configuracion;

    public TramiteController(TramiteService tramites, EstudianteService estudiantes,
                             ConfiguracionService configuracion) {
        this.tramites = tramites;
        this.estudiantes = estudiantes;
        this.configuracion = configuracion;
    }

    private static int usuarioId(HttpSession sesion) {
        Usuario u = (Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO);
        return u == null ? 0 : u.getId();
    }

    // ------------------------------------------------------------------ Bandeja
    @GetMapping
    public String bandeja(@RequestParam(required = false, defaultValue = "PENDIENTES") String estado,
                          @RequestParam(required = false, defaultValue = "") String tipo,
                          @RequestParam(required = false, defaultValue = "") String q, Model model) {
        List<TramiteDTO> lista = tramites.listar("TODOS".equals(estado) ? "" : estado, tipo, q);
        model.addAttribute("tramites", lista);
        model.addAttribute("conteo", tramites.contarPorEstado());
        model.addAttribute("pendientes", tramites.contarPendientes());
        model.addAttribute("vencidos", tramites.contarVencidos());
        model.addAttribute("tipos", tramites.tipos(false));
        model.addAttribute("estado", estado);
        model.addAttribute("tipo", tipo);
        model.addAttribute("q", q);
        return "tramites/lista";
    }

    // ------------------------------------------------------------------ Solicitud
    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) String tipo, @RequestParam(required = false) Integer estudianteId,
                        Model model) {
        model.addAttribute("tipos", tramites.tipos(true));
        model.addAttribute("tipoSel", tipo);
        List<Estudiante> activos = estudiantes.listarEstudiantes("").stream()
                .filter(e -> "ACTIVO".equals(e.getEstado())).limit(2000).toList();
        model.addAttribute("estudiantes", activos);
        if (estudianteId != null) {
            activos.stream().filter(e -> e.getId() == estudianteId).findFirst()
                    .ifPresent(e -> model.addAttribute("dniSel", e.getDni() + " · " + e.getApellidos() + ", " + e.getNombres()));
        }
        return "tramites/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String tipo, @RequestParam String estudiante,
                          @RequestParam(required = false) String solicitante,
                          @RequestParam(required = false) String detalle, HttpSession sesion, RedirectAttributes ra) {
        try {
            int id = tramites.crear(tipo, estudiante, solicitante, detalle, usuarioId(sesion));
            ra.addFlashAttribute("ok", "Trámite registrado: " + tramites.obtener(id).getCodigo() + ".");
            return "redirect:/tramites/" + id;
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            ra.addAttribute("tipo", tipo);
            return "redirect:/tramites/nuevo";
        }
    }

    // ------------------------------------------------------------------ Detalle y atención
    @GetMapping("/{id:\\d+}")
    public String detalle(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            TramiteDTO t = tramites.obtener(id);
            model.addAttribute("t", t);
            model.addAttribute("tipoT", tramites.tipo(t.getTipo()));
            model.addAttribute("historial", tramites.historial(id));
            return "tramites/detalle";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/tramites";
        }
    }

    @PostMapping("/{id:\\d+}/atender")
    public String atender(@PathVariable int id, HttpSession sesion, RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.atender(id, usuarioId(sesion));
            return "Atención iniciada.";
        });
    }

    @PostMapping("/{id:\\d+}/listo")
    public String listo(@PathVariable int id, @RequestParam(required = false) String comentario, HttpSession sesion,
                        RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.marcarListo(id, comentario, usuarioId(sesion));
            return "Trámite listo para entregar.";
        });
    }

    @PostMapping("/{id:\\d+}/detalle")
    public String guardarDetalle(@PathVariable int id, @RequestParam(required = false) String detalle, HttpSession sesion,
                                 RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.guardarDetalle(id, detalle, usuarioId(sesion));
            return "Detalle actualizado.";
        });
    }

    @PostMapping("/{id:\\d+}/pago")
    public String pago(@PathVariable int id, HttpSession sesion, RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.registrarPago(id, usuarioId(sesion));
            return "Pago registrado.";
        });
    }

    @PostMapping("/{id:\\d+}/entregar")
    public String entregar(@PathVariable int id, @RequestParam(defaultValue = "false") boolean anularMatricula,
                           HttpSession sesion, RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.entregar(id, anularMatricula, usuarioId(sesion));
            return "Trámite entregado.";
        });
    }

    @PostMapping("/{id:\\d+}/rechazar")
    public String rechazar(@PathVariable int id, @RequestParam String motivo, HttpSession sesion, RedirectAttributes ra) {
        return accion(id, ra, () -> {
            tramites.rechazar(id, motivo, usuarioId(sesion));
            return "Trámite rechazado.";
        });
    }

    private interface Accion {
        String ejecutar();
    }

    private String accion(int id, RedirectAttributes ra, Accion accion) {
        try {
            ra.addFlashAttribute("ok", accion.ejecutar());
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tramites/" + id;
    }

    // ------------------------------------------------------------------ Documento imprimible
    @GetMapping("/{id:\\d+}/documento")
    public String documento(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("d", tramites.documento(id));
            model.addAttribute("emisionTexto", java.time.LocalDate.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", java.util.Locale.forLanguageTag("es-PE"))));
            model.addAttribute("tipoDoc", tramites.obtener(id).getTipo());
            return "tramites/documento";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/tramites/" + id;
        }
    }

    // ------------------------------------------------------------------ Exportar
    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam(required = false, defaultValue = "") String estado,
                                           @RequestParam(required = false, defaultValue = "") String tipo,
                                           @RequestParam(required = false, defaultValue = "") String q) {
        List<List<Object>> filas = new java.util.ArrayList<>();
        for (TramiteDTO t : tramites.listar("TODOS".equals(estado) ? "" : estado, tipo, q)) {
            filas.add(new java.util.ArrayList<>(java.util.Arrays.asList(t.getCodigo(), t.getTipoNombre(), t.getDni(),
                    t.getEstudiante(), t.getSolicitante(), t.getDetalle(), t.getEstadoEtiqueta(), t.getFechaSolicitud(),
                    t.getFechaLimite(), t.getCosto(), t.isPagado(), t.getFechaEntrega())));
        }
        byte[] datos = new LibroExcel().hoja("Trámites", configuracion.texto(ConfiguracionService.IE_NOMBRE) + " · Trámites",
                filas.size() + " registro(s) · Generado el " + LibroExcel.fecha(java.time.LocalDate.now()),
                List.of("Código", "Trámite", "DNI", "Estudiante", "Solicitante", "Detalle", "Estado", "Solicitado",
                        "Fecha límite", "Costo (S/)", "Pagado", "Entregado"), filas).bytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tramites.xlsx\"")
                .header(HttpHeaders.CONTENT_TYPE, LibroExcel.TIPO_XLSX)
                .body(datos);
    }
}
