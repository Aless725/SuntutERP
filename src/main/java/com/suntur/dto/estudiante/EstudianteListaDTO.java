package com.suntur.dto.estudiante;
/** Fila del listado de estudiantes con su sección del año consultado. */
public class EstudianteListaDTO {
    private int id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String apoderado;
    private String telefonoApoderado;
    private Integer seccionId;
    private String seccion;
    private String estado;

    public EstudianteListaDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getApoderado() { return apoderado; }
    public void setApoderado(String apoderado) { this.apoderado = apoderado; }
    public String getTelefonoApoderado() { return telefonoApoderado; }
    public void setTelefonoApoderado(String telefonoApoderado) { this.telefonoApoderado = telefonoApoderado; }
    public Integer getSeccionId() { return seccionId; }
    public void setSeccionId(Integer seccionId) { this.seccionId = seccionId; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean isActivo() { return "ACTIVO".equals(estado); }

    public String getNombreCompleto() { return apellidos + ", " + nombres; }
}
