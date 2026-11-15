package com.suntur.dto.tramite;

import java.time.LocalDateTime;

/** Un cambio de estado de un trámite, con quién lo hizo y su comentario. */
public class HistorialTramiteDTO {

    private String estado;
    private String comentario;
    private String usuario;
    private LocalDateTime fecha;

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
