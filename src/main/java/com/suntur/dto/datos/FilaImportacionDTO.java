package com.suntur.dto.datos;

import java.time.LocalDate;

/** Una fila de la plantilla de estudiantes ya analizada: lista para importar, con error o ya existente. */
public class FilaImportacionDTO {

    public static final String LISTA = "LISTA";
    public static final String ERROR = "ERROR";
    public static final String EXISTE = "EXISTE";

    private int fila;
    private String dni;
    private String apellidos;
    private String nombres;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String apoderado;
    private String telefono;
    private String seccionTexto;
    private Integer seccionId;
    private String estado = LISTA;
    private String mensaje = "";

    public int getFila() { return fila; }
    public void setFila(int fila) { this.fila = fila; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getApoderado() { return apoderado; }
    public void setApoderado(String apoderado) { this.apoderado = apoderado; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getSeccionTexto() { return seccionTexto; }
    public void setSeccionTexto(String seccionTexto) { this.seccionTexto = seccionTexto; }
    public Integer getSeccionId() { return seccionId; }
    public void setSeccionId(Integer seccionId) { this.seccionId = seccionId; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public boolean isLista() { return LISTA.equals(estado); }
    public boolean isError() { return ERROR.equals(estado); }
    public boolean isExiste() { return EXISTE.equals(estado); }
}
