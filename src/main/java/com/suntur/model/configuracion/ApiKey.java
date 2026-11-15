package com.suntur.model.configuracion;

import java.time.LocalDateTime;

/** Clave de acceso a la API de integración (tabla api_key). El hash nunca se expone. */
public class ApiKey {
    private int id;
    private String nombre;
    private String prefijo;
    private boolean activo;
    private LocalDateTime creadoEn;
    private LocalDateTime ultimoUso;

    public ApiKey() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPrefijo() { return prefijo; }
    public void setPrefijo(String prefijo) { this.prefijo = prefijo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
    public LocalDateTime getUltimoUso() { return ultimoUso; }
    public void setUltimoUso(LocalDateTime ultimoUso) { this.ultimoUso = ultimoUso; }
}
