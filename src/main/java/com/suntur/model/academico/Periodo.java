package com.suntur.model.academico;

import java.time.LocalDate;

/** Periodo (bimestre) de un año lectivo (tabla periodo). */
public class Periodo {
    private int año;
    private int numero;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado = "ABIERTO";

    public Periodo() {}

    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean isAbierto() { return "ABIERTO".equals(estado); }

    /** true si la fecha cae dentro del periodo (ambos extremos incluidos). */
    public boolean contiene(LocalDate f) {
        return f != null && !f.isBefore(fechaInicio) && !f.isAfter(fechaFin);
    }
}
