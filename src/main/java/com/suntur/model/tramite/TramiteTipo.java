package com.suntur.model.tramite;

import java.math.BigDecimal;

/** Tipo de trámite del catálogo (constancia de estudios, certificado, traslado...). */
public class TramiteTipo {

    private String codigo;
    private String nombre;
    private String descripcion;
    private BigDecimal costo = BigDecimal.ZERO;
    private int diasAtencion = 3;
    private boolean activo = true;
    private int orden;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public int getDiasAtencion() { return diasAtencion; }
    public void setDiasAtencion(int diasAtencion) { this.diasAtencion = diasAtencion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
    public boolean isGratuito() { return costo == null || costo.signum() == 0; }

    /** Etiqueta del dato adicional que se pide al solicitar este trámite. */
    public String getEtiquetaDetalle() {
        return switch (codigo == null ? "" : codigo) {
            case "TRASLADO" -> "Institución de destino";
            case "MATRICULA" -> "Año o grado al que se matricula";
            case "CONDUCTA" -> "Calificativo de conducta (AD, A, B o C)";
            case "CERTIFICADO" -> "Motivo o institución que lo solicita (opcional)";
            default -> "Detalle (opcional)";
        };
    }
}
