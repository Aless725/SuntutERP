package com.suntur.controller.api;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.evaluacion.BoletaFilaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.facade.SunturFacade;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.configuracion.ConfiguracionService;

/**
 * API de integración v1 (solo lectura, JSON). Se autentica con una clave en el encabezado X-API-Key;
 * las claves se administran en Configuración > API. Los nombres de campo son ASCII para facilitar la integración.
 */
@RestController
@RequestMapping("/api/v1")
public class ApiV1Controller {

    private final SunturFacade facade;
    private final PeriodoService periodos;
    private final ConfiguracionService configuracion;

    public ApiV1Controller(SunturFacade facade, PeriodoService periodos, ConfiguracionService configuracion) {
        this.facade = facade;
        this.periodos = periodos;
        this.configuracion = configuracion;
    }

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("servicio", "Suntur ERP API");
        m.put("version", "v1");
        m.put("institucion", configuracion.texto(ConfiguracionService.IE_NOMBRE));
        m.put("anio_academico", facade.añoActual());
        m.put("fecha_hora", LocalDateTime.now().toString());
        return m;
    }

    // ------------------------------------------------------------------ Estudiantes
    @GetMapping("/estudiantes")
    public List<Map<String, Object>> estudiantes(@RequestParam(required = false, defaultValue = "") String texto) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Estudiante e : facade.listarEstudiantes(texto)) {
            lista.add(estudiante(e));
        }
        return lista;
    }

    @GetMapping("/estudiantes/{dni}")
    public ResponseEntity<Object> estudiantePorDni(@PathVariable String dni) {
        for (Estudiante e : facade.listarEstudiantes(dni)) {
            if (dni.equals(e.getDni())) {
                return ResponseEntity.ok(estudiante(e));
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No existe un estudiante con DNI " + dni + "."));
    }

    private static Map<String, Object> estudiante(Estudiante e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("dni", e.getDni());
        m.put("nombres", e.getNombres());
        m.put("apellidos", e.getApellidos());
        m.put("fecha_nacimiento", e.getFechaNacimiento());
        m.put("direccion", e.getDireccion());
        m.put("apoderado", e.getApoderado());
        m.put("telefono_apoderado", e.getTelefonoApoderado());
        m.put("estado", e.getEstado());
        return m;
    }

    // ------------------------------------------------------------------ Estructura académica
    @GetMapping("/periodos")
    public List<Map<String, Object>> periodos(@RequestParam(name = "anio", required = false) Integer año) {
        int a = año != null ? año : facade.añoActual();
        List<Map<String, Object>> lista = new ArrayList<>();
        periodos.periodos(a).forEach(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("anio", p.getAño());
            m.put("numero", p.getNumero());
            m.put("nombre", p.getNombre());
            m.put("fecha_inicio", p.getFechaInicio());
            m.put("fecha_fin", p.getFechaFin());
            m.put("estado", p.getEstado());
            lista.add(m);
        });
        return lista;
    }

    @GetMapping("/cursos")
    public List<Map<String, Object>> cursos() {
        List<Map<String, Object>> lista = new ArrayList<>();
        facade.listarCursos().forEach(c -> lista.add(Map.of("id", c.getId(), "nombre", c.getNombre())));
        return lista;
    }

    @GetMapping("/secciones")
    public List<Map<String, Object>> secciones(@RequestParam(name = "anio", required = false) Integer año) {
        int a = año != null ? año : facade.añoActual();
        List<Map<String, Object>> lista = new ArrayList<>();
        facade.listarSeccionesAforo(a).forEach(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("nivel", s.getNivel());
            m.put("grado", s.getGrado());
            m.put("seccion", s.getNombre());
            m.put("vacantes", s.getVacantes());
            m.put("matriculados", s.getMatriculados());
            m.put("disponibles", s.getDisponibles());
            lista.add(m);
        });
        return lista;
    }

    @GetMapping("/docentes")
    public List<Map<String, Object>> docentes() {
        List<Map<String, Object>> lista = new ArrayList<>();
        facade.listarDocentes("", "").forEach(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", d.getId());
            m.put("dni", d.getDni());
            m.put("nombres", d.getNombres());
            m.put("apellidos", d.getApellidos());
            m.put("correo", d.getCorreo());
            m.put("especialidad", d.getEspecialidad());
            m.put("activo", d.isActivo());
            lista.add(m);
        });
        return lista;
    }

    // ------------------------------------------------------------------ Matrículas y notas
    @GetMapping("/matriculas")
    public List<Map<String, Object>> matriculas(@RequestParam(name = "anio", required = false) Integer año,
                                                @RequestParam(required = false) String estado) {
        int a = año != null ? año : facade.añoActual();
        List<Map<String, Object>> lista = new ArrayList<>();
        for (MatriculaDTO m : facade.listarMatriculas(a)) {
            if (estado != null && !estado.isBlank() && !estado.equalsIgnoreCase(m.getEstado())) {
                continue;
            }
            lista.add(matricula(m));
        }
        return lista;
    }

    private static Map<String, Object> matricula(MatriculaDTO m) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", m.getId());
        r.put("anio", m.getAño());
        r.put("fecha", m.getFecha());
        r.put("estado", m.getEstado());
        r.put("estudiante_dni", m.getDni());
        r.put("estudiante", m.getEstudiante());
        r.put("nivel", m.getNivel());
        r.put("grado", m.getGrado());
        r.put("seccion", m.getSeccionNombre());
        r.put("apoderado", m.getApoderado());
        r.put("telefono_apoderado", m.getTelefonoApoderado());
        r.put("expediente_completo", m.isExpedienteCompleto());
        return r;
    }

    @GetMapping("/matriculas/{id}/boleta")
    public Map<String, Object> boleta(@PathVariable int id) {
        BoletaDTO b = facade.boleta(id);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("matricula", matricula(b.getMatricula()));
        List<Map<String, Object>> cursos = new ArrayList<>();
        for (BoletaFilaDTO f : b.getFilas()) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("curso", f.getCurso());
            c.put("bimestre_1", f.getB1());
            c.put("bimestre_2", f.getB2());
            c.put("bimestre_3", f.getB3());
            c.put("bimestre_4", f.getB4());
            c.put("promedio", f.getPromedio());
            cursos.add(c);
        }
        r.put("cursos", cursos);
        r.put("promedio_general", b.getPromedioGeneral());
        return r;
    }
}
