package com.suntur.config;

import java.util.Arrays;
import java.util.Map;

/** Módulos del sistema. Cada uno cubre una ruta base; los permisos se asignan por rol en Seguridad. */
public enum Modulo {
    TABLERO("Tablero", "/dashboard"),
    ESTUDIANTES("Estudiantes", "/estudiantes"),
    MATRICULAS("Matrículas", "/matriculas"),
    TRAMITES("Trámites", "/tramites"),
    NOTAS("Calificaciones", "/notas"),
    PROGRAMACION("Programación", "/programacion"),
    SESIONES("Sesiones", "/sesiones"),
    ASISTENCIAS("Asistencias", "/asistencias"),
    PAGOS("Pagos y actividades", "/pagos"),
    REPORTES("Reportes", "/reportes"),
    DOCENTES("Docentes", "/docentes"),
    ACADEMICO("Estructura académica", "/academico"),
    SEGURIDAD("Seguridad", "/seguridad"),
    CONFIGURACION("Configuración", "/configuracion");

    private final String etiqueta;
    private final String ruta;

    Modulo(String etiqueta, String ruta) {
        this.etiqueta = etiqueta;
        this.ruta = ruta;
    }

    public String getCodigo() { return name(); }
    public String getEtiqueta() { return etiqueta; }
    public String getRuta() { return ruta; }

    /** Qué permite hacer el módulo (se muestra al configurar roles). */
    public String getDescripcion() {
        return switch (this) {
            case TABLERO -> "Resumen general y pendientes del día.";
            case ESTUDIANTES -> "Directorio y ficha de estudiantes; importación desde Excel.";
            case MATRICULAS -> "Matrículas, expedientes, traslados de sección y promoción.";
            case TRAMITES -> "Constancias, certificados, traslados y otras solicitudes.";
            case NOTAS -> "Tareas, calificaciones y cierre de bimestre.";
            case PROGRAMACION -> "Unidades de aprendizaje de los cursos: crear, ordenar y consultar.";
            case SESIONES -> "Planificación semanal de sesiones de clase por curso.";
            case ASISTENCIAS -> "Registro diario de asistencia y reportes.";
            case PAGOS -> "Cobros y actividades con costo.";
            case REPORTES -> "Reportes, libretas y exportaciones a Excel.";
            case DOCENTES -> "Directorio y ficha del personal docente.";
            case ACADEMICO -> "Años, grados, secciones, cursos y asignación docente.";
            case SEGURIDAD -> "Usuarios, roles y permisos. Concede con cuidado.";
            case CONFIGURACION -> "Datos de la institución, parámetros, bimestres y API. Concede con cuidado.";
        };
    }

    /** Módulos delicados: dan control sobre el resto del sistema. */
    public boolean isSensible() {
        return this == SEGURIDAD || this == CONFIGURACION;
    }

    /** Primer módulo (en orden del menú) al que el rol tiene acceso, o null si no tiene ninguno. */
    public static Modulo primero(Map<String, String> permisos) {
        if (permisos == null) {
            return null;
        }
        return Arrays.stream(values()).filter(m -> permisos.get(m.name()) != null).findFirst().orElse(null);
    }

    /** Módulo al que pertenece una ruta, o null si la ruta no está protegida por módulo. */
    public static Modulo de(String ruta) {
        return Arrays.stream(values())
                .filter(m -> ruta.equals(m.ruta) || ruta.startsWith(m.ruta + "/"))
                .findFirst()
                .orElse(null);
    }
}
