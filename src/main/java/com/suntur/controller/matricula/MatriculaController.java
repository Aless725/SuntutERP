package com.suntur.controller.matricula;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.dto.matricula.PromocionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.AñoLectivo;

/**
 * Módulo de matrícula: registro con checklist de expediente, estados, constancia imprimible,
 * traslado interno de sección y promoción masiva al abrir un nuevo año lectivo.
 */
@Controller
@RequestMapping("/matriculas")
public class MatriculaController {

    private final SunturFacade facade;

    public MatriculaController(SunturFacade facade) {
        this.facade = facade;
    }

    // ------------------------------------------------------------------ Listado
    @GetMapping
    public String listar(@RequestParam(name = "anio", required = false) Integer año, Model model) {
        int a = año != null ? año : facade.añoActual();
        List<MatriculaDTO> lista = facade.listarMatriculas(a);
        model.addAttribute("anio", a);
        model.addAttribute("matriculas", lista);
        model.addAttribute("total", lista.stream().filter(m -> !m.isAnulada()).count());
        model.addAttribute("nActivas", lista.stream().filter(m -> "ACTIVA".equals(m.getEstado())).count());
        model.addAttribute("nRevision", lista.stream().filter(m -> "EN_REVISION".equals(m.getEstado())).count());
        model.addAttribute("nObservadas", lista.stream().filter(m -> "OBSERVADA".equals(m.getEstado())).count());
        model.addAttribute("nAnuladas", lista.stream().filter(MatriculaDTO::isAnulada).count());
        model.addAttribute("nPendientesDoc", lista.stream().filter(m -> !m.isAnulada() && !m.isExpedienteCompleto()).count());
        return "matriculas/lista";
    }

    // ------------------------------------------------------------------ Nueva matrícula
    private void cargarFormulario(Model model, int año) {
        model.addAttribute("anioForm", año);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("estudiantes", facade.listarEstudiantes(""));
        model.addAttribute("secciones", facade.listarSeccionesAforo(año));
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(name = "anio", required = false) Integer año,
                        @RequestParam(required = false) Integer estudianteId, Model model) {
        cargarFormulario(model, año != null ? año : facade.añoActual());
        model.addAttribute("estudianteSel", estudianteId);
        return "matriculas/form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam int estudianteId, @RequestParam int seccionId, @RequestParam(name = "anio") int año,
                          @RequestParam(defaultValue = "false") boolean docDni,
                          @RequestParam(defaultValue = "false") boolean docPartida,
                          @RequestParam(defaultValue = "false") boolean docCertificado,
                          @RequestParam(required = false) String observacion,
                          Model model, RedirectAttributes ra) {
        try {
            facade.matricular(estudianteId, seccionId, año, docDni, docPartida, docCertificado, observacion);
            boolean completo = docDni && docPartida && docCertificado;
            ra.addFlashAttribute("ok", completo ? "Matrícula registrada y activa."
                    : "Matrícula registrada En revisión: faltan documentos del expediente.");
            ra.addAttribute("anio", año);
            return "redirect:/matriculas";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            cargarFormulario(model, año);
            model.addAttribute("estudianteSel", estudianteId);
            model.addAttribute("seccionSel", seccionId);
            model.addAttribute("docDni", docDni);
            model.addAttribute("docPartida", docPartida);
            model.addAttribute("docCertificado", docCertificado);
            model.addAttribute("observacion", observacion);
            return "matriculas/form";
        }
    }

    // ------------------------------------------------------------------ Expediente (checklist + estado)
    @GetMapping("/{id}/editar")
    public String expediente(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("m", facade.obtenerMatricula(id));
            return "matriculas/expediente";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/matriculas";
        }
    }

    @PostMapping("/{id}/expediente")
    public String guardarExpediente(@PathVariable int id,
                                    @RequestParam(defaultValue = "false") boolean docDni,
                                    @RequestParam(defaultValue = "false") boolean docPartida,
                                    @RequestParam(defaultValue = "false") boolean docCertificado,
                                    @RequestParam(required = false) String observacion,
                                    @RequestParam String estado, Model model, RedirectAttributes ra) {
        try {
            facade.actualizarExpediente(id, docDni, docPartida, docCertificado, observacion, estado);
            MatriculaDTO m = facade.obtenerMatricula(id);
            ra.addFlashAttribute("ok", "Expediente actualizado. Estado: " + m.getEstadoEtiqueta() + ".");
            ra.addAttribute("anio", m.getAño());
            return "redirect:/matriculas";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            MatriculaDTO m = facade.obtenerMatricula(id);
            // Conserva lo que el usuario marcó para no perder su trabajo al corregir.
            m.setDocDni(docDni);
            m.setDocPartida(docPartida);
            m.setDocCertificado(docCertificado);
            m.setObservacion(observacion);
            m.setEstado(estado);
            model.addAttribute("m", m);
            return "matriculas/expediente";
        }
    }

    // ------------------------------------------------------------------ Traslado interno
    @GetMapping("/{id}/traslado/nuevo")
    public String traslado(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            MatriculaDTO m = facade.obtenerMatricula(id);
            if (m.isAnulada()) {
                throw new NegocioException("No se puede trasladar una matrícula anulada.");
            }
            model.addAttribute("m", m);
            model.addAttribute("destinos", facade.seccionesParaTraslado(m));
            return "matriculas/traslado";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/matriculas";
        }
    }

    @PostMapping("/{id}/traslado")
    public String trasladar(@PathVariable int id, @RequestParam int nuevaSeccionId, Model model, RedirectAttributes ra) {
        try {
            facade.cambiarSeccion(id, nuevaSeccionId);
            MatriculaDTO m = facade.obtenerMatricula(id);
            ra.addFlashAttribute("ok", m.getEstudiante() + " fue trasladado a " + m.getSeccion() + ".");
            ra.addAttribute("anio", m.getAño());
            return "redirect:/matriculas";
        } catch (NegocioException e) {
            MatriculaDTO m = facade.obtenerMatricula(id);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("m", m);
            model.addAttribute("destinos", facade.seccionesParaTraslado(m));
            return "matriculas/traslado";
        }
    }

    // ------------------------------------------------------------------ Constancia imprimible
    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-PE"));

    @GetMapping("/{id}/constancia")
    public String constancia(@PathVariable int id, Model model, RedirectAttributes ra) {
        try {
            MatriculaDTO m = facade.constanciaMatricula(id);
            AñoLectivo lectivo = facade.obtenerAño(m.getAño());
            model.addAttribute("m", m);
            model.addAttribute("lectivo", lectivo);
            model.addAttribute("fechaEmision", LocalDate.now().format(FECHA_LARGA));
            model.addAttribute("fechaMatricula", m.getFecha() == null ? "" : m.getFecha().format(FECHA_LARGA));
            model.addAttribute("inicioClases", lectivo.getFechaInicio() == null ? "" : lectivo.getFechaInicio().format(FECHA_LARGA));
            model.addAttribute("finClases", lectivo.getFechaFin() == null ? "" : lectivo.getFechaFin().format(FECHA_LARGA));
            return "matriculas/constancia";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/matriculas";
        }
    }

    // ------------------------------------------------------------------ Promoción masiva
    @GetMapping("/promocion/nueva")
    public String promocion(@RequestParam(required = false) Integer origen,
                            @RequestParam(required = false) Integer destino,
                            @RequestParam(required = false) Boolean ratificar,
                            @RequestParam(required = false) String enviado, Model model) {
        boolean rat = enviado == null || Boolean.TRUE.equals(ratificar);
        int d = destino != null ? destino : facade.añoActual();
        int o = origen != null ? origen : facade.listarAños().stream().mapToInt(a -> a.getAño())
                .filter(a -> a < d).max().orElse(d - 1);
        model.addAttribute("anios", facade.listarAños());
        model.addAttribute("origen", o);
        model.addAttribute("destino", d);
        model.addAttribute("ratificar", rat);
        try {
            List<PromocionDTO> filas = facade.previsualizarPromocion(o, d, rat);
            model.addAttribute("filas", filas);
            model.addAttribute("nPromueven", filas.stream().filter(f -> PromocionDTO.PROMUEVE.equals(f.getAccion())).count());
            model.addAttribute("nRatifican", filas.stream().filter(f -> PromocionDTO.RATIFICA.equals(f.getAccion())).count());
            model.addAttribute("nEgresan", filas.stream().filter(f -> PromocionDTO.EGRESA.equals(f.getAccion())).count());
            model.addAttribute("nOmitidos", filas.stream().filter(f -> !f.isEjecutable() && !PromocionDTO.EGRESA.equals(f.getAccion())).count());
            model.addAttribute("nEjecutables", filas.stream().filter(PromocionDTO::isEjecutable).count());
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "matriculas/promocion";
    }

    @PostMapping("/promocion/ejecutar")
    public String ejecutarPromocion(@RequestParam int origen, @RequestParam int destino,
                                    @RequestParam(defaultValue = "false") boolean ratificar,
                                    RedirectAttributes ra) {
        try {
            int[] r = facade.ejecutarPromocion(origen, destino, ratificar);
            ra.addFlashAttribute("ok", "Promoción " + origen + " → " + destino + " completada: " + r[0] + " promovidos, "
                    + r[1] + " ratificados, " + r[2] + " omitidos.");
            ra.addAttribute("anio", destino);
            return "redirect:/matriculas";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            ra.addAttribute("origen", origen);
            ra.addAttribute("destino", destino);
            ra.addAttribute("ratificar", ratificar);
            return "redirect:/matriculas/promocion/nueva";
        }
    }

    // ------------------------------------------------------------------ Anular
    @PostMapping("/{id}/anular")
    public String anular(@PathVariable int id, @RequestParam(name = "anio", required = false) Integer año, RedirectAttributes ra) {
        try {
            facade.anularMatricula(id);
            ra.addFlashAttribute("ok", "Matrícula anulada.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        if (año != null) {
            ra.addAttribute("anio", año);
        }
        return "redirect:/matriculas";
    }
}
