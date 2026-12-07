package com.suntur.dto.evaluacion;

/** Tarea de un docente que todavía tiene alumnos sin nota (para el tablero). */
public class TareaPendienteDTO {
    private int id;
    private String titulo;
    private String curso;
    private String seccion;
    private int calificadas;
    private int totalAlumnos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }
    public int getCalificadas() { return calificadas; }
    public void setCalificadas(int calificadas) { this.calificadas = calificadas; }
    public int getTotalAlumnos() { return totalAlumnos; }
    public void setTotalAlumnos(int totalAlumnos) { this.totalAlumnos = totalAlumnos; }

    public int getFaltan() { return Math.max(0, totalAlumnos - calificadas); }
    public int getPorcentaje() { return totalAlumnos == 0 ? 0 : Math.round(100f * calificadas / totalAlumnos); }
}
