package com.suntur.dto.configuracion;

/** Datos de la institución para el menú, los documentos imprimibles y las firmas. */
public class InstitucionDTO {

    private String nombre;
    private String codigoModular;
    private String nivel;
    private String ugel;
    private String resolucion;
    private String direccion;
    private String ciudad;
    private String telefono;
    private String correo;
    private String director;
    private String lema;
    private String logoUrl;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCodigoModular() { return codigoModular; }
    public void setCodigoModular(String codigoModular) { this.codigoModular = codigoModular; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public String getUgel() { return ugel; }
    public void setUgel(String ugel) { this.ugel = ugel; }
    public String getResolucion() { return resolucion; }
    public void setResolucion(String resolucion) { this.resolucion = resolucion; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public String getLema() { return lema; }
    public void setLema(String lema) { this.lema = lema; }
    /** URL relativa al contexto del logo, o vacía si no se cargó ninguno. */
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public boolean isTieneLogo() { return logoUrl != null && !logoUrl.isEmpty(); }
}
