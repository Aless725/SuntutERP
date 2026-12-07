package com.suntur.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.suntur.config.AuthInterceptor;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.dto.evaluacion.AsistenciaDTO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.dto.tramite.TramiteDTO;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Periodo;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.evaluacion.TareaService;
import com.suntur.service.tramite.TramiteService;

/**
 * Tablero según el alcance del rol: gestión (dirección, secretaría, tesorería...) ve la institución
 * completa; los roles limitados a sus secciones (docentes) ven su jornada, sus cursos y sus pendientes.
 */
@Controller
public class DashboardController {

    private static final Locale ES_PE = Locale.forLanguageTag("es-PE");
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", ES_PE);
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("d MMM", ES_PE);

    private final SunturFacade facade;
    private final TramiteService tramites;
    private final TareaService tareas;
    private final PeriodoService periodos;

    public DashboardController(SunturFacade facade, TramiteService tramites, TareaService tareas, PeriodoService periodos) {
        this.facade = facade;
        this.tramites = tramites;
        this.tareas = tareas;
        this.periodos = periodos;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String acceso, HttpServletRequest request,
                            HttpSession sesion, Model model) {
        int año = facade.añoActual();
        LocalDate hoy = LocalDate.now();
        Set<Integer> permitidas = AuthInterceptor.permitidas(request);

        Periodo periodo = periodos.vigente(año, hoy);
        long dias = ChronoUnit.DAYS.between(periodo.getFechaInicio(), periodo.getFechaFin()) + 1;
        long pasados = Math.max(0, Math.min(dias, ChronoUnit.DAYS.between(periodo.getFechaInicio(), hoy) + 1));
        model.addAttribute("periodo", periodo);
        model.addAttribute("periodoAvance", Math.round(100f * pasados / dias));
        model.addAttribute("periodoRango", periodo.getFechaInicio().format(FECHA_CORTA) + " – "
                + periodo.getFechaFin().format(FECHA_CORTA));
        model.addAttribute("periodoRestan", dias - pasados);
        model.addAttribute("fechaHoy", hoy.format(FECHA_LARGA));
        model.addAttribute("hoyIso", hoy.toString());
        if ("denegado".equals(acceso)) {
            model.addAttribute("error", "No tienes permiso para acceder a esa sección.");
        }

        if (permitidas == null) {
            gestion(año, AuthInterceptor.permisosDe(request), model);
            return "dashboard";
        }
        Usuario usuario = (Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO);
        docente(año, hoy, usuario, permitidas, periodo, model);
        return "dashboard-docente";
    }

    private void gestion(int año, Map<String, String> permisos, Model model) {
        List<SeccionAforoDTO> aforo = facade.listarSeccionesAforo(año);
        model.addAttribute("resumen", facade.resumen(año));
        model.addAttribute("promedios", facade.promediosPorSeccion(año));
        // Solo secciones con alumnos ocupan espacio en el gráfico de aforo.
        model.addAttribute("aforo", aforo.stream().filter(s -> s.getMatriculados() > 0 || s.isLlena()).toList());
        model.addAttribute("vacantesDisponibles", aforo.stream().mapToInt(SeccionAforoDTO::getDisponibles).sum());
        model.addAttribute("seccionesLlenas", aforo.stream().filter(SeccionAforoDTO::isLlena).count());
        if (permisos.containsKey("TRAMITES")) {
            model.addAttribute("tramitesPendientes", tramites.contarPendientes());
            model.addAttribute("tramitesVencidos", tramites.contarVencidos());
            // Los que vencen antes van primero.
            model.addAttribute("tramitesProximos", tramites.listar(null, null, null).stream()
                    .filter(t -> !t.isFinalizado())
                    .sorted(Comparator.comparing(TramiteDTO::getFechaLimite, Comparator.nullsLast(Comparator.naturalOrder())))
                    .limit(5)
                    .map(t -> Map.<String, Object>of(
                            "id", t.getId(),
                            "tipo", t.getTipoNombre(),
                            "estudiante", t.getEstudiante(),
                            "estado", t.getEstadoEtiqueta(),
                            "vencido", t.isVencido(),
                            "limite", t.getFechaLimite() == null ? "" : t.getFechaLimite().format(FECHA_CORTA)))
                    .toList());
        }
    }

    private void docente(int año, LocalDate hoy, Usuario usuario, Set<Integer> permitidas, Periodo periodo, Model model) {
        List<SeccionAforoDTO> secciones = facade.listarSeccionesAforo(año).stream()
                .filter(s -> permitidas.contains(s.getId())).toList();
        Map<Integer, Integer> alumnosPorSeccion = secciones.stream()
                .collect(Collectors.toMap(SeccionAforoDTO::getId, SeccionAforoDTO::getMatriculados));
        Set<String> etiquetas = secciones.stream().map(SeccionAforoDTO::getEtiqueta).collect(Collectors.toSet());

        List<AsignacionDTO> cursos = facade.listarAsignaciones(año).stream()
                .filter(a -> a.getUsuarioId() == usuario.getId()).toList();

        // Asistencia de hoy en cada sección que tiene alumnos.
        List<Map<String, Object>> asistencia = new ArrayList<>();
        int sinAsistencia = 0;
        for (SeccionAforoDTO s : secciones) {
            if (s.getMatriculados() == 0) {
                continue;
            }
            List<AsistenciaDTO> lista = facade.listarAsistencia(s.getId(), hoy, año);
            long marcados = lista.stream().filter(a -> a.getEstado() != null).count();
            if (marcados < lista.size()) {
                sinAsistencia++;
            }
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("id", s.getId());
            fila.put("seccion", s.getEtiqueta());
            fila.put("marcados", marcados);
            fila.put("total", lista.size());
            fila.put("completa", marcados == lista.size());
            asistencia.add(fila);
        }

        // Clases de hoy; si hoy no hay, las del siguiente día con horario.
        List<BloqueHorarioDTO> horario = facade.horarioDelDocente(año, usuario.getId());
        int diaHoy = hoy.getDayOfWeek().getValue();
        List<BloqueHorarioDTO> clases = List.of();
        boolean clasesSonDeHoy = false;
        for (int salto = 0; salto < 7 && clases.isEmpty(); salto++) {
            int dia = (diaHoy - 1 + salto) % 7 + 1;
            clases = horario.stream().filter(b -> b.getDia() == dia)
                    .sorted(Comparator.comparing(BloqueHorarioDTO::getInicio)).toList();
            clasesSonDeHoy = salto == 0 && !clases.isEmpty();
        }

        List<PromedioSeccionDTO> promedios = facade.promediosPorSeccion(año).stream()
                .filter(p -> etiquetas.contains(p.getSeccion())).toList();

        model.addAttribute("cursos", cursos);
        model.addAttribute("alumnosPorSeccion", alumnosPorSeccion);
        model.addAttribute("totalSecciones", secciones.size());
        model.addAttribute("totalAlumnos", secciones.stream().mapToInt(SeccionAforoDTO::getMatriculados).sum());
        model.addAttribute("asistencia", asistencia);
        model.addAttribute("sinAsistencia", sinAsistencia);
        model.addAttribute("clases", clases);
        model.addAttribute("clasesSonDeHoy", clasesSonDeHoy);
        model.addAttribute("porCalificar", tareas.pendientesDeDocente(año, usuario.getId(), periodo.getNumero()));
        model.addAttribute("promedios", promedios);
    }
}
