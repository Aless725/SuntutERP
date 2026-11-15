package com.suntur.model.seguridad;

import java.util.LinkedHashMap;
import java.util.Map;

/** Rol configurable (tabla rol). Permisos: módulo -> LECTURA | EDICION. */
public class Rol {
    private String codigo;
    private String nombre;
    private String descripcion;
    private boolean totalSecciones;
    private boolean sistema;
    private Map<String, String> permisos = new LinkedHashMap<>();

    public Rol() {}

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isTotalSecciones() { return totalSecciones; }
    public void setTotalSecciones(boolean totalSecciones) { this.totalSecciones = totalSecciones; }
    public boolean isSistema() { return sistema; }
    public void setSistema(boolean sistema) { this.sistema = sistema; }
    public Map<String, String> getPermisos() { return permisos; }
    public void setPermisos(Map<String, String> permisos) { this.permisos = permisos; }
}
