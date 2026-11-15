package com.suntur.dto.reporte;

import java.math.BigDecimal;

/** Indicadores generales del tablero (dashboard). */
public class ResumenDTO {
    private int estudiantes;
    private int matriculas;
    private int usuarios;
    private int pagosPendientesCantidad;
    private BigDecimal pagosPendientes;
    private BigDecimal pagosCobrados;
    private int presentesHoy;
    private int tardanzasHoy;
    private int faltasHoy;
    private int matriculasEnRevision;
    private int matriculasObservadas;
    private int expedientesIncompletos;

    public ResumenDTO() {}

    public int getEstudiantes() { return estudiantes; }
    public void setEstudiantes(int estudiantes) { this.estudiantes = estudiantes; }
    public int getMatriculas() { return matriculas; }
    public void setMatriculas(int matriculas) { this.matriculas = matriculas; }
    public int getUsuarios() { return usuarios; }
    public void setUsuarios(int usuarios) { this.usuarios = usuarios; }
    public int getPagosPendientesCantidad() { return pagosPendientesCantidad; }
    public void setPagosPendientesCantidad(int pagosPendientesCantidad) { this.pagosPendientesCantidad = pagosPendientesCantidad; }
    public BigDecimal getPagosPendientes() { return pagosPendientes; }
    public void setPagosPendientes(BigDecimal pagosPendientes) { this.pagosPendientes = pagosPendientes; }
    public BigDecimal getPagosCobrados() { return pagosCobrados; }
    public void setPagosCobrados(BigDecimal pagosCobrados) { this.pagosCobrados = pagosCobrados; }
    public int getPresentesHoy() { return presentesHoy; }
    public void setPresentesHoy(int presentesHoy) { this.presentesHoy = presentesHoy; }
    public int getTardanzasHoy() { return tardanzasHoy; }
    public void setTardanzasHoy(int tardanzasHoy) { this.tardanzasHoy = tardanzasHoy; }
    public int getFaltasHoy() { return faltasHoy; }
    public void setFaltasHoy(int faltasHoy) { this.faltasHoy = faltasHoy; }
    public int getMatriculasEnRevision() { return matriculasEnRevision; }
    public void setMatriculasEnRevision(int matriculasEnRevision) { this.matriculasEnRevision = matriculasEnRevision; }
    public int getMatriculasObservadas() { return matriculasObservadas; }
    public void setMatriculasObservadas(int matriculasObservadas) { this.matriculasObservadas = matriculasObservadas; }
    public int getExpedientesIncompletos() { return expedientesIncompletos; }
    public void setExpedientesIncompletos(int expedientesIncompletos) { this.expedientesIncompletos = expedientesIncompletos; }

    /** Alumnos con asistencia registrada hoy (presentes + tardanzas + faltas). */
    public int getRegistradosHoy() { return presentesHoy + tardanzasHoy + faltasHoy; }

    /** Porcentaje de asistencia de hoy (presentes y tardanzas cuentan como asistió); 0 si no hay registros. */
    public int getPorcentajeAsistenciaHoy() {
        int total = getRegistradosHoy();
        return total == 0 ? 0 : Math.round(100f * (presentesHoy + tardanzasHoy) / total);
    }
}
