package com.suntur.dto.docente;

import java.time.LocalDate;

/** Usuario con su perfil de docente (el perfil puede estar vacío). */
public class DocenteDTO {
    private int id;
    private String nombres;
    private String apellidos;
    private String correo;
    private String rol;
    private boolean activo;
    private String dni;
    private String telefono;
    private String especialidad;
    private LocalDate fechaIngreso;
    private String direccion;
    private int numSecciones;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public int getNumSecciones() { return numSecciones; }
    public void setNumSecciones(int numSecciones) { this.numSecciones = numSecciones; }

    public String getNombreCompleto() { return apellidos + ", " + nombres; }
}
