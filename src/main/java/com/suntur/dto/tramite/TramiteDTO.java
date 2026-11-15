package com.suntur.dto.tramite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Trámite con los datos del tipo y del estudiante ya unidos, listo para mostrar. */
public class TramiteDTO {

    private int id;
    private String codigo;
    private String tipo;
    private String tipoNombre;
    private int estudianteId;
    private String dni;
    private String estudiante;
    private String solicitante;
    private String detalle;
    private String estado;
    private BigDecimal costo;
    private boolean pagado;
    private LocalDate fechaPago;
    private LocalDateTime fechaSolicitud;
    private LocalDate fechaLimite;
    private LocalDateTime fechaEntrega;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getTipoNombre() { return tipoNombre; }
    public void setTipoNombre(String tipoNombre) { this.tipoNombre = tipoNombre; }
    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public String getSolicitante() { return solicitante; }
    public void setSolicitante(String solicitante) { this.solicitante = solicitante; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public boolean isPagado() { return pagado; }
    public void setPagado(boolean pagado) { this.pagado = pagado; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public boolean isFinalizado() { return "ENTREGADO".equals(estado) || "RECHAZADO".equals(estado); }
    public boolean isGratuito() { return costo == null || costo.signum() == 0; }
    public boolean isVencido() { return !isFinalizado() && fechaLimite != null && fechaLimite.isBefore(LocalDate.now()); }
    /** Se puede entregar cuando el trámite no tiene costo o ya se cobró. */
    public boolean isPagoCompleto() { return isGratuito() || pagado; }

    public String getEstadoEtiqueta() {
        return switch (estado == null ? "" : estado) {
            case "SOLICITADO" -> "Solicitado";
            case "EN_PROCESO" -> "En proceso";
            case "LISTO" -> "Listo para entregar";
            case "ENTREGADO" -> "Entregado";
            case "RECHAZADO" -> "Rechazado";
            default -> estado;
        };
    }
}
