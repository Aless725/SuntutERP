package com.suntur.model.matricula;

import java.time.LocalDate;

/** Matrícula de un estudiante en una sección para un año (tabla matricula), con su checklist de expediente. */
public class Matricula {
    public static final String ACTIVA = "ACTIVA";
    public static final String EN_REVISION = "EN_REVISION";
    public static final String OBSERVADA = "OBSERVADA";
    public static final String ANULADA = "ANULADA";

    private int id;
    private int estudianteId;
    private int seccionId;
    private int anio;
    private LocalDate fecha;
    private String estado = ACTIVA;
    private boolean docDni;
    private boolean docPartida;
    private boolean docCertificado;
    private String observacion;

    public Matricula() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean isDocDni() { return docDni; }
    public void setDocDni(boolean docDni) { this.docDni = docDni; }
    public boolean isDocPartida() { return docPartida; }
    public void setDocPartida(boolean docPartida) { this.docPartida = docPartida; }
    public boolean isDocCertificado() { return docCertificado; }
    public void setDocCertificado(boolean docCertificado) { this.docCertificado = docCertificado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
