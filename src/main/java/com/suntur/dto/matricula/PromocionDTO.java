package com.suntur.dto.matricula;
/** Una fila de la vista previa de promoción masiva: qué pasaría con cada matrícula del año de origen. */
public class PromocionDTO {
    public static final String PROMUEVE = "PROMUEVE";
    public static final String RATIFICA = "RATIFICA";
    public static final String EGRESA = "EGRESA";
    public static final String DESAPROBADO = "DESAPROBADO";
    public static final String SIN_NOTAS = "SIN_NOTAS";
    public static final String YA_MATRICULADO = "YA_MATRICULADO";
    public static final String SIN_VACANTE = "SIN_VACANTE";

    private int matriculaId;
    private int estudianteId;
    private String dni;
    private String estudiante;
    private String seccionOrigen;
    private Double promedio;
    private String accion;
    private Integer seccionDestinoId;
    private String seccionDestino;

    public int getMatriculaId() { return matriculaId; }
    public void setMatriculaId(int matriculaId) { this.matriculaId = matriculaId; }
    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public String getSeccionOrigen() { return seccionOrigen; }
    public void setSeccionOrigen(String seccionOrigen) { this.seccionOrigen = seccionOrigen; }
    public Double getPromedio() { return promedio; }
    public void setPromedio(Double promedio) { this.promedio = promedio; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public Integer getSeccionDestinoId() { return seccionDestinoId; }
    public void setSeccionDestinoId(Integer seccionDestinoId) { this.seccionDestinoId = seccionDestinoId; }
    public String getSeccionDestino() { return seccionDestino; }
    public void setSeccionDestino(String seccionDestino) { this.seccionDestino = seccionDestino; }

    /** True si la acción genera una matrícula nueva. */
    public boolean isEjecutable() { return PROMUEVE.equals(accion) || RATIFICA.equals(accion); }
}
