package com.suntur.config;

import java.util.Arrays;
import java.util.Map;

/** Módulos del sistema. Cada uno cubre una ruta base; los permisos se asignan por rol en Seguridad. */
public enum Modulo {
    TABLERO("Tablero", "/dashboard"),
    ESTUDIANTES("Estudiantes", "/estudiantes"),
    MATRICULAS("Matrículas", "/matriculas"),
    NOTAS("Calificaciones", "/notas"),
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
