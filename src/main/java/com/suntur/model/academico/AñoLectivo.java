package com.suntur.model.academico;

import java.time.LocalDate;

/** Año lectivo (tabla anio_lectivo). Solo uno puede estar marcado como actual. */
public class AñoLectivo {
    private int año;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean actual;
    private String estado = "ABIERTO";

    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public boolean isActual() { return actual; }
    public void setActual(boolean actual) { this.actual = actual; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean isAbierto() { return "ABIERTO".equals(estado); }
}
