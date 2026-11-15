package com.suntur.dto.evaluacion;

/** Nota de un estudiante en una tarea (valor null = aún sin calificar). */
public class TareaNotaDTO {
    private int matriculaId;
    private String estudiante;
    private Integer valor;
    private String comentario;

    public TareaNotaDTO() {}

    public int getMatriculaId() { return matriculaId; }
    public void setMatriculaId(int matriculaId) { this.matriculaId = matriculaId; }
    public String getEstudiante() { return estudiante; }
    public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
    public Integer getValor() { return valor; }
    public void setValor(Integer valor) { this.valor = valor; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
