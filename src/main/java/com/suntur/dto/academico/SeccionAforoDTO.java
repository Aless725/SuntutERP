package com.suntur.dto.academico;
/** Sección con su aforo (vacantes) y los matriculados activos del año consultado. */
public class SeccionAforoDTO {
    private int id;
    private String nivel;
    private int grado;
    private String nombre;
    private int vacantes;
    private int matriculados;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getGrado() { return grado; }
    public void setGrado(int grado) { this.grado = grado; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getVacantes() { return vacantes; }
    public void setVacantes(int vacantes) { this.vacantes = vacantes; }
    public int getMatriculados() { return matriculados; }
    public void setMatriculados(int matriculados) { this.matriculados = matriculados; }

    public String getEtiqueta() { return nivel + " " + grado + "° " + nombre; }
    public int getDisponibles() { return Math.max(0, vacantes - matriculados); }
    public int getPorcentaje() { return vacantes == 0 ? 0 : Math.min(100, Math.round(100f * matriculados / vacantes)); }
    public boolean isLlena() { return matriculados >= vacantes; }
}
