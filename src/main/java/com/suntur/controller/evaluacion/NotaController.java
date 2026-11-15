package com.suntur.controller.evaluacion;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Curso;
import com.suntur.model.academico.Periodo;
import com.suntur.model.evaluacion.Tarea;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.academico.ProgramacionService;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.evaluacion.TareaService;

/**
 * Calificaciones por tareas. Flujo del docente: elige sección, curso y bimestre; crea tareas, califica a sus
 * alumnos y cierra las notas del bimestre (que alimentan boletas y libretas). Solo ve sus cursos asignados.
 */
@Controller
@RequestMapping("/notas")
public class NotaController {

    private final SunturFacade facade;
    private final TareaService tareas;
    private final PeriodoService periodos;
    private final ProgramacionService programacion;
    private final ConfiguracionService configuracion;

    public NotaController(SunturFacade facade, TareaService tareas, PeriodoService periodos, ProgramacionService programacion,
                          ConfiguracionService configuracion) {
        this.configuracion = configuracion;
        this.facade = facade;
        this.tareas = tareas;
        this.periodos = periodos;
        this.programacion = programacion;
    }

    private static Usuario usuario(HttpSession sesion) {
        return (Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO);
    }

    private static String volver(RedirectAttributes ra, int seccionId, int cursoId, int bimestre) {
        ra.addAttribute("seccionId", seccionId);
        ra.addAttribute("cursoId", cursoId);
        ra.addAttribute("bimestre", bimestre);
        return "redirect:/notas";
    }

    // ------------------------------------------------------------------ Pantalla principal
    @GetMapping
    public String inicio(@RequestParam(required = false) Integer seccionId,
                         @RequestParam(required = false) Integer cursoId,
                         @RequestParam(required = false) Integer bimestre,
                         HttpSession sesion, Model model) {
        Usuario u = usuario(sesion);
        int año = facade.añoActual();
        var secciones = tareas.seccionesDe(u, año);
        if (seccionId == null && secciones.size() == 1) {
            seccionId = secciones.get(0).getId();
        }
        List<Curso> cursos = seccionId == null ? List.of() : tareas.cursosDe(u, año, seccionId);
        if (cursoId == null && cursos.size() == 1) {
            cursoId = cursos.get(0).getId();
        }
        List<Periodo> bimestres = periodos.periodos(año);
        int b = bimestre != null ? bimestre : periodos.vigente(año, LocalDate.now()).getNumero();

        model.addAttribute("secciones", secciones);
        model.addAttribute("cursos", cursos);
        model.addAttribute("bimestres", bimestres);
        model.addAttribute("seccionId", seccionId);
        model.addAttribute("cursoId", cursoId);
        model.addAttribute("bimestre", b);
        model.addAttribute("sinAsignaciones", secciones.isEmpty());
        model.addAttribute("notaMinima", configuracion.entero(ConfiguracionService.NOTA_MINIMA));
        if (seccionId != null && cursoId != null) {
            try {
                tareas.exigirAcceso(u, año, seccionId, cursoId);
                model.addAttribute("periodo", periodos.obtener(año, b));
                model.addAttribute("matriz", tareas.matriz(año, seccionId, cursoId, b));
                final int cursoElegido = cursoId;
                model.addAttribute("curso", cursos.stream().filter(c -> c.getId() == cursoElegido).findFirst().orElse(null));
            } catch (NegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "notas/registro";
    }

    // ------------------------------------------------------------------ Crear y editar tareas
    @GetMapping("/tareas/nueva")
    public String nuevaTarea(@RequestParam int seccionId, @RequestParam int cursoId, @RequestParam int bimestre,
                             HttpSession sesion, Model model, RedirectAttributes ra) {
        int año = facade.añoActual();
        try {
            tareas.exigirAcceso(usuario(sesion), año, seccionId, cursoId);
            Tarea t = new Tarea();
            t.setAño(año);
            t.setSeccionId(seccionId);
            t.setCursoId(cursoId);
            t.setBimestre(bimestre);
            cargarFormulario(model, t);
            return "notas/tarea-form";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notas";
        }
    }

    @GetMapping("/tareas/{id}/editar")
    public String editarTarea(@PathVariable int id, HttpSession sesion, Model model, RedirectAttributes ra) {
        try {
            Tarea t = tareas.obtenerPara(usuario(sesion), id);
            cargarFormulario(model, t);
            return "notas/tarea-form";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notas";
        }
    }

    private void cargarFormulario(Model model, Tarea t) {
        model.addAttribute("tarea", t);
        nombres(model, t);
        model.addAttribute("unidades", programacion.unidades(t.getAño(), t.getCursoId()));
        model.addAttribute("periodo", periodos.obtener(t.getAño(), t.getBimestre()));
    }

    @PostMapping("/tareas/guardar")
    public String guardarTarea(@RequestParam(defaultValue = "0") int id, @RequestParam int seccionId,
                               @RequestParam int cursoId, @RequestParam int bimestre,
                               @RequestParam String titulo, @RequestParam(required = false) String descripcion,
                               @RequestParam(required = false) Integer unidadId,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrega,
                               @RequestParam(defaultValue = "1") int peso,
                               HttpSession sesion, Model model, RedirectAttributes ra) {
        Tarea t = new Tarea();
        t.setId(id);
        t.setAño(facade.añoActual());
        t.setSeccionId(seccionId);
        t.setCursoId(cursoId);
        t.setBimestre(bimestre);
        t.setTitulo(titulo);
        t.setDescripcion(descripcion);
        t.setUnidadId(unidadId);
        t.setFechaEntrega(fechaEntrega);
        t.setPeso(peso);
        try {
            Usuario u = usuario(sesion);
            if (id == 0) {
                int nueva = tareas.crear(u, t);
                ra.addFlashAttribute("ok", "Tarea creada. Ahora puedes calificar a tus alumnos.");
                return "redirect:/notas/tareas/" + nueva;
            }
            tareas.actualizar(u, t);
            ra.addFlashAttribute("ok", "Tarea actualizada.");
            return volver(ra, seccionId, cursoId, bimestre);
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            cargarFormulario(model, t);
            return "notas/tarea-form";
        }
    }

    @PostMapping("/tareas/{id}/eliminar")
    public String eliminarTarea(@PathVariable int id, HttpSession sesion, RedirectAttributes ra) {
        try {
            Tarea t = tareas.obtenerPara(usuario(sesion), id);
            tareas.eliminar(usuario(sesion), id);
            ra.addFlashAttribute("ok", "Tarea eliminada junto con sus notas.");
            return volver(ra, t.getSeccionId(), t.getCursoId(), t.getBimestre());
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notas";
        }
    }

    /** Etiquetas legibles de la sección, el curso y la unidad de una tarea. */
    private void nombres(Model model, Tarea t) {
        model.addAttribute("seccionNombre", facade.listarSecciones().stream()
                .filter(s -> s.getId() == t.getSeccionId()).map(s -> s.getEtiqueta()).findFirst().orElse(""));
        model.addAttribute("cursoNombre", facade.obtenerCurso(t.getCursoId()).getNombre());
        if (t.getUnidadId() != null) {
            programacion.unidades(t.getAño(), t.getCursoId()).stream()
                    .filter(u -> u.getId() == t.getUnidadId()).findFirst()
                    .ifPresent(u -> model.addAttribute("unidadEtiqueta", u.getEtiqueta()));
        }
    }

    // ------------------------------------------------------------------ Calificar una tarea
    @GetMapping("/tareas/{id}")
    public String calificar(@PathVariable int id, HttpSession sesion, Model model, RedirectAttributes ra) {
        try {
            Tarea t = tareas.obtenerPara(usuario(sesion), id);
            model.addAttribute("tarea", t);
            nombres(model, t);
            model.addAttribute("periodo", periodos.obtener(t.getAño(), t.getBimestre()));
            model.addAttribute("filas", tareas.notas(t));
            return "notas/tarea-calificar";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notas";
        }
    }

    /** Campos del formulario: nota_{matricula} y comentario_{matricula}. */
    @PostMapping("/tareas/{id}/calificar")
    public String guardarNotas(@PathVariable int id, @RequestParam Map<String, String> params,
                               HttpSession sesion, RedirectAttributes ra) {
        Map<Integer, String> valores = new LinkedHashMap<>();
        Map<Integer, String> comentarios = new LinkedHashMap<>();
        params.forEach((clave, valor) -> {
            try {
                if (clave.startsWith("nota_")) {
                    valores.put(Integer.parseInt(clave.substring(5)), valor);
                } else if (clave.startsWith("comentario_")) {
                    comentarios.put(Integer.parseInt(clave.substring(11)), valor);
                }
            } catch (NumberFormatException ignorar) {
                // campo ajeno al formulario
            }
        });
        try {
            int conNota = tareas.calificar(usuario(sesion), id, valores, comentarios);
            ra.addFlashAttribute("ok", "Notas guardadas (" + conNota + " alumno(s) con nota).");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/notas/tareas/" + id;
    }

    // ------------------------------------------------------------------ Cierre de notas del bimestre
    @PostMapping("/bimestre/cerrar")
    public String cerrarBimestre(@RequestParam int seccionId, @RequestParam int cursoId, @RequestParam int bimestre,
                                 HttpSession sesion, RedirectAttributes ra) {
        try {
            int n = tareas.cerrarNotasBimestre(usuario(sesion), facade.añoActual(), seccionId, cursoId, bimestre);
            ra.addFlashAttribute("ok", "Notas del bimestre registradas para " + n + " alumno(s). Ya aparecen en las boletas.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return volver(ra, seccionId, cursoId, bimestre);
    }

    // ------------------------------------------------------------------ Programación del curso (solo lectura)
    @GetMapping("/programacion")
    public String programacionDelCurso(@RequestParam int cursoId, HttpSession sesion, Model model, RedirectAttributes ra) {
        int año = facade.añoActual();
        try {
            programacion.exigirLectura(usuario(sesion), año, cursoId);
            model.addAttribute("curso", facade.listarCursos().stream().filter(c -> c.getId() == cursoId).findFirst().orElseThrow());
            model.addAttribute("anio", año);
            model.addAttribute("unidades", programacion.unidades(año, cursoId));
            model.addAttribute("semanas", programacion.semanas(año, cursoId));
            model.addAttribute("bimestres", periodos.periodos(año));
            model.addAttribute("sesionesPorSemana", programacion.sesionesPorSemana());
            model.addAttribute("semanasIniciales", programacion.semanasIniciales());
            model.addAttribute("soloLectura", true);
            return "academico/programacion";
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/notas";
        }
    }
}
