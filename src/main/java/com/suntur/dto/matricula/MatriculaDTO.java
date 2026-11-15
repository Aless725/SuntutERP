package com.suntur.dto.matricula;

import java.time.LocalDate;

/** Matrícula con datos del estudiante, la sección y el expediente, lista para mostrar en pantalla. */
public class MatriculaDTO {
    private int id;
    private int anio;
    private int seccionId;
    private int estudianteId;
    private String dni;
    private String estudiante;
    private String seccion;
    private String nivel;
    private int grado;
    private String seccionNombre;
    private String estado;
    private LocalDate fecha;
    private String apoderado;
    private String telefonoApoderado;
    private boolean docDni;
    private boolean docPartida;
    private boolean docCertificado;
    private String observacion;

    public MatriculaDTO() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getGrado() { return grado; }
    public void setGrado(int grado) { this.grado = grado; }
    public String getSeccionNombre() { return seccionNombre; }
    public void setSeccionNombre(String seccionNombre) { this.seccionNombre = seccionNombre; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getApoderado() { return apoderado; }
    public void setApoderado(String apoderado) { this.apoderado = apoderado; }
    public String getTelefonoApoderado() { return telefonoApoderado; }
    public void setTelefonoApoderado(String telefonoApoderado) { this.telefonoApoderado = telefonoApoderado; }
    public boolean isDocDni() { return docDni; }
    public void setDocDni(boolean docDni) { this.docDni = docDni; }
    public boolean isDocPartida() { return docPartida; }
    public void setDocPartida(boolean docPartida) { this.docPartida = docPartida; }
    public boolean isDocCertificado() { return docCertificado; }
    public void setDocCertificado(boolean docCertificado) { this.docCertificado = docCertificado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    /** Cantidad de requisitos entregados (0 a 3). */
    public int getDocsEntregados() { return (docDni ? 1 : 0) + (docPartida ? 1 : 0) + (docCertificado ? 1 : 0); }
    public boolean isExpedienteCompleto() { return getDocsEntregados() == 3; }
    public boolean isAnulada() { return "ANULADA".equals(estado); }

    /** Estado legible: EN_REVISION se muestra como "En revisión". */
    public String getEstadoEtiqueta() {
        if ("EN_REVISION".equals(estado)) return "En revisión";
        if ("OBSERVADA".equals(estado)) return "Observada";
        if ("ANULADA".equals(estado)) return "Anulada";
        return "Activa";
    }

    /** Requisitos que faltan, para reclamarlos al apoderado. */
    public String getFaltantes() {
        StringBuilder sb = new StringBuilder();
        if (!docDni) sb.append("Copia de DNI");
        if (!docPartida) sb.append(sb.length() > 0 ? ", " : "").append("Partida de nacimiento");
        if (!docCertificado) sb.append(sb.length() > 0 ? ", " : "").append("Ficha única / Certificado de estudios");
        return sb.toString();
    }
}
