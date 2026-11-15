package com.suntur.model.evaluacion;

import java.time.LocalDate;

/** Tarea (evaluación) que un docente crea en su curso y sección durante un bimestre (tabla tarea). */
public class Tarea {
    private int id;
    private int año;
    private int seccionId;
    private int cursoId;
    private int bimestre;
    private Integer unidadId;
    private String titulo;
    private String descripcion;
    private LocalDate fechaEntrega;
    private int peso = 1;
    private int creadoPor;

    public Tarea() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public int getBimestre() { return bimestre; }
    public void setBimestre(int bimestre) { this.bimestre = bimestre; }
    public Integer getUnidadId() { return unidadId; }
    public void setUnidadId(Integer unidadId) { this.unidadId = unidadId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public int getPeso() { return peso; }
    public void setPeso(int peso) { this.peso = peso; }
    public int getCreadoPor() { return creadoPor; }
    public void setCreadoPor(int creadoPor) { this.creadoPor = creadoPor; }
}
