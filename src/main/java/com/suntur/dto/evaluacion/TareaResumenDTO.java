package com.suntur.dto.evaluacion;

import java.time.LocalDate;

/** Tarea con su avance de calificación (cuántos alumnos ya tienen nota) y su promedio. */
public class TareaResumenDTO {
    private int id;
    private String titulo;
    private String descripcion;
    private String unidad;
    private LocalDate fechaEntrega;
    private int peso;
    private int calificadas;
    private int totalAlumnos;
    private Double promedio;

    public TareaResumenDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public int getPeso() { return peso; }
    public void setPeso(int peso) { this.peso = peso; }
    public int getCalificadas() { return calificadas; }
    public void setCalificadas(int calificadas) { this.calificadas = calificadas; }
    public int getTotalAlumnos() { return totalAlumnos; }
    public void setTotalAlumnos(int totalAlumnos) { this.totalAlumnos = totalAlumnos; }
    public Double getPromedio() { return promedio; }
    public void setPromedio(Double promedio) { this.promedio = promedio; }

    public boolean isCompleta() { return totalAlumnos > 0 && calificadas >= totalAlumnos; }
    public int getPorcentaje() { return totalAlumnos == 0 ? 0 : Math.round(100f * calificadas / totalAlumnos); }
}
