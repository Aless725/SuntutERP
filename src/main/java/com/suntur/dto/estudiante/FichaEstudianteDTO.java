package com.suntur.dto.estudiante;

import java.math.BigDecimal;
import java.util.List;

import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.model.estudiante.Estudiante;

/** Vista central de un estudiante: datos, historial de matrículas, asistencia del año y pagos. */
public class FichaEstudianteDTO {
    private Estudiante estudiante;
    private Integer edad;
    private List<MatriculaDTO> matriculas;
    private int presentes;
    private int tardanzas;
    private int faltas;
    private List<PagoDTO> pagos;
    private BigDecimal pendiente = BigDecimal.ZERO;

    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public Integer getEdad() { return edad; }
    public void setEdad(Integer edad) { this.edad = edad; }
    public List<MatriculaDTO> getMatriculas() { return matriculas; }
    public void setMatriculas(List<MatriculaDTO> matriculas) { this.matriculas = matriculas; }
    public int getPresentes() { return presentes; }
    public void setPresentes(int presentes) { this.presentes = presentes; }
    public int getTardanzas() { return tardanzas; }
    public void setTardanzas(int tardanzas) { this.tardanzas = tardanzas; }
    public int getFaltas() { return faltas; }
    public void setFaltas(int faltas) { this.faltas = faltas; }
    public List<PagoDTO> getPagos() { return pagos; }
    public void setPagos(List<PagoDTO> pagos) { this.pagos = pagos; }
    public BigDecimal getPendiente() { return pendiente; }
    public void setPendiente(BigDecimal pendiente) { this.pendiente = pendiente; }

    public int getTotalAsistencias() { return presentes + tardanzas + faltas; }
    /** Porcentaje de asistencia (presente + tardanza) sobre los días registrados; null si no hay registros. */
    public Integer getPorcentajeAsistencia() {
        int total = getTotalAsistencias();
        return total == 0 ? null : Math.round(100f * (presentes + tardanzas) / total);
    }
}
