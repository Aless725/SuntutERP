package com.suntur.controller.datos;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.datos.FilaImportacionDTO;
import com.suntur.dto.datos.ResultadoImportacionDTO;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.service.datos.ExportacionService;
import com.suntur.service.datos.ImportacionEstudiantesService;
import com.suntur.service.estudiante.EstudianteService;
import com.suntur.util.LibroExcel;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Importación masiva de estudiantes (plantilla de Excel) y exportación de estudiantes, matrículas, pagos,
 * notas y docentes a Excel. Cada ruta cuelga del módulo al que pertenece, así que hereda sus permisos.
 */
@Controller
public class DatosController {

    private static final String SESION_VISTA_PREVIA = "importacionEstudiantes";

    private final ImportacionEstudiantesService importacion;
    private final ExportacionService exportacion;
    private final EstudianteService estudiantes;

    public DatosController(ImportacionEstudiantesService importacion, ExportacionService exportacion,
                           EstudianteService estudiantes) {
        this.importacion = importacion;
        this.exportacion = exportacion;
        this.estudiantes = estudiantes;
    }

    // ------------------------------------------------------------------ Importar estudiantes
    @GetMapping("/estudiantes/importar")
    @SuppressWarnings("unchecked")
    public String importar(HttpSession sesion, Model model) {
        List<FilaImportacionDTO> filas = (List<FilaImportacionDTO>) sesion.getAttribute(SESION_VISTA_PREVIA);
        if (filas != null) {
            model.addAttribute("filas", filas);
            model.addAttribute("listas", filas.stream().filter(FilaImportacionDTO::isLista).count());
            model.addAttribute("errores", filas.stream().filter(FilaImportacionDTO::isError).count());
            model.addAttribute("existentes", filas.stream().filter(FilaImportacionDTO::isExiste).count());
            model.addAttribute("conSeccion", filas.stream().filter(f -> f.isLista() && f.getSeccionId() != null).count());
        }
        model.addAttribute("maxFilas", ImportacionEstudiantesService.MAX_FILAS);
        model.addAttribute("anioActual", exportacion.añoActual());
        return "estudiantes/importar";
    }

    @GetMapping("/estudiantes/importar/plantilla")
    public ResponseEntity<byte[]> plantilla() {
        return descarga(importacion.plantilla(), "plantilla-estudiantes.xlsx");
    }

    @PostMapping("/estudiantes/importar/analizar")
    public String analizar(@RequestParam("archivo") MultipartFile archivo, HttpSession sesion, RedirectAttributes ra) {
        try {
            if (archivo.isEmpty() || archivo.getOriginalFilename() == null
                    || !archivo.getOriginalFilename().toLowerCase().endsWith(".xlsx")) {
                throw new NegocioException("Selecciona un archivo de Excel (.xlsx). Usa la plantilla descargable.");
            }
            sesion.setAttribute(SESION_VISTA_PREVIA, importacion.analizar(archivo.getInputStream()));
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            ra.addFlashAttribute("error", "No se pudo leer el archivo.");
        }
        return "redirect:/estudiantes/importar";
    }

    @PostMapping("/estudiantes/importar/cancelar")
    public String cancelar(HttpSession sesion) {
        sesion.removeAttribute(SESION_VISTA_PREVIA);
        return "redirect:/estudiantes/importar";
    }

    @PostMapping("/estudiantes/importar/confirmar")
    @SuppressWarnings("unchecked")
    public String confirmar(HttpSession sesion, RedirectAttributes ra) {
        List<FilaImportacionDTO> filas = (List<FilaImportacionDTO>) sesion.getAttribute(SESION_VISTA_PREVIA);
        if (filas == null) {
            ra.addFlashAttribute("error", "No hay un archivo analizado. Súbelo de nuevo.");
            return "redirect:/estudiantes/importar";
        }
        sesion.removeAttribute(SESION_VISTA_PREVIA);
        ResultadoImportacionDTO r = importacion.ejecutar(filas, exportacion.añoActual());
        ra.addFlashAttribute("ok", "Importación terminada: " + r.getCreados() + " estudiante(s) creado(s)"
                + (r.getMatriculados() > 0 ? " y " + r.getMatriculados() + " matriculado(s)" : "") + ".");
        if (!r.getAvisos().isEmpty()) {
            ra.addFlashAttribute("avisos", r.getAvisos());
        }
        return "redirect:/estudiantes";
    }

    // ------------------------------------------------------------------ Exportar a Excel
    @GetMapping("/estudiantes/exportar")
    public ResponseEntity<byte[]> exportarEstudiantes(@RequestParam(required = false, defaultValue = "") String q,
                                                      @RequestParam(required = false, defaultValue = "ACTIVO") String estado,
                                                      @RequestParam(name = "anio", required = false) Integer año,
                                                      @RequestParam(required = false) Integer seccionId,
                                                      @RequestParam(required = false) Integer cursoId,
                                                      HttpServletRequest request) {
        Set<Integer> permitidas = AuthInterceptor.permitidas(request);
        List<EstudianteListaDTO> lista = estudiantes.buscarEstudiantes(q, estado,
                año != null ? año : exportacion.añoActual(), seccionId, cursoId, permitidas);
        return descarga(exportacion.estudiantes(lista), "estudiantes.xlsx");
    }

    @GetMapping("/reportes/excel/matriculas")
    public ResponseEntity<byte[]> exportarMatriculas() {
        int año = exportacion.añoActual();
        return descarga(exportacion.matriculas(año), "matriculas-" + año + ".xlsx");
    }

    @GetMapping("/reportes/excel/pagos")
    public ResponseEntity<byte[]> exportarPagos() {
        int año = exportacion.añoActual();
        return descarga(exportacion.pagos(año), "pagos-" + año + ".xlsx");
    }

    @GetMapping("/reportes/excel/notas")
    public ResponseEntity<byte[]> exportarNotas(@RequestParam int seccionId) {
        int año = exportacion.añoActual();
        return descarga(exportacion.notasSeccion(seccionId, año), "notas-" + año + ".xlsx");
    }

    @GetMapping("/reportes/excel/institucional")
    public ResponseEntity<byte[]> exportarInstitucional(HttpServletRequest request) {
        int año = exportacion.añoActual();
        boolean verPagos = AuthInterceptor.permisosDe(request).get("PAGOS") != null;
        return descarga(exportacion.institucional(año, AuthInterceptor.permitidas(request), verPagos),
                "reporte-institucional-" + año + ".xlsx");
    }

    @GetMapping("/docentes/exportar")
    public ResponseEntity<byte[]> exportarDocentes(@RequestParam(required = false, defaultValue = "") String q,
                                                   @RequestParam(required = false, defaultValue = "") String estado) {
        return descarga(exportacion.docentes(q, estado), "docentes.xlsx");
    }

    private static ResponseEntity<byte[]> descarga(byte[] datos, String nombre) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .header(HttpHeaders.CONTENT_TYPE, LibroExcel.TIPO_XLSX)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(datos);
    }
}
