package com.suntur.dto.evaluacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reporte de asistencia de una sección en un rango de fechas: una fila por estudiante y una columna por día con registros. */
public class ReporteAsistenciaDTO {

    /** Fila de un estudiante: sus marcas alineadas con {@link #getFechas()} y los totales. */
    public static class Fila {
        private int matriculaId;
        private String estudiante;
        private final List<String> marcas = new ArrayList<>();
        private int presentes;
        private int tardanzas;
        private int faltas;
        private int justificadas;
        private boolean enRiesgo;

        public int getMatriculaId() { return matriculaId; }
        public void setMatriculaId(int matriculaId) { this.matriculaId = matriculaId; }
        public String getEstudiante() { return estudiante; }
        public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
        public List<String> getMarcas() { return marcas; }
        public int getPresentes() { return presentes; }
        public void setPresentes(int presentes) { this.presentes = presentes; }
        public int getTardanzas() { return tardanzas; }
        public void setTardanzas(int tardanzas) { this.tardanzas = tardanzas; }
        public int getFaltas() { return faltas; }
        public void setFaltas(int faltas) { this.faltas = faltas; }
        public int getJustificadas() { return justificadas; }
        public void setJustificadas(int justificadas) { this.justificadas = justificadas; }
        public boolean isEnRiesgo() { return enRiesgo; }
        public void setEnRiesgo(boolean enRiesgo) { this.enRiesgo = enRiesgo; }
        public int getRegistrados() { return presentes + tardanzas + faltas + justificadas; }

        /** Porcentaje de asistencia (presente o tardanza sobre los días registrados), o null si no hay registros. */
        public Double getPorcentaje() {
            int r = getRegistrados();
            return r == 0 ? null : (presentes + tardanzas) * 100.0 / r;
        }
    }

    private LocalDate desde;
    private LocalDate hasta;
    private final List<LocalDate> fechas = new ArrayList<>();
    private final List<Fila> filas = new ArrayList<>();
    private int minimoPorcentaje;
    private int alertaFaltas;

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }
    public LocalDate getHasta() { return hasta; }
    public void setHasta(LocalDate hasta) { this.hasta = hasta; }
    public List<LocalDate> getFechas() { return fechas; }
    public List<Fila> getFilas() { return filas; }
    public int getMinimoPorcentaje() { return minimoPorcentaje; }
    public void setMinimoPorcentaje(int minimoPorcentaje) { this.minimoPorcentaje = minimoPorcentaje; }
    public int getAlertaFaltas() { return alertaFaltas; }
    public void setAlertaFaltas(int alertaFaltas) { this.alertaFaltas = alertaFaltas; }

    public int getTotalPresentes() { return filas.stream().mapToInt(Fila::getPresentes).sum(); }
    public int getTotalTardanzas() { return filas.stream().mapToInt(Fila::getTardanzas).sum(); }
    public int getTotalFaltas() { return filas.stream().mapToInt(Fila::getFaltas).sum(); }
    public int getTotalJustificadas() { return filas.stream().mapToInt(Fila::getJustificadas).sum(); }
    public long getEnRiesgo() { return filas.stream().filter(Fila::isEnRiesgo).count(); }

    public Double getPorcentajeGeneral() {
        int reg = getTotalPresentes() + getTotalTardanzas() + getTotalFaltas() + getTotalJustificadas();
        return reg == 0 ? null : (getTotalPresentes() + getTotalTardanzas()) * 100.0 / reg;
    }
}
