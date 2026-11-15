package com.suntur.dto.academico;

/** Unidad de aprendizaje con el nombre de su curso y cuánto trabajo cuelga de ella (sesiones y tareas). */
public class UnidadResumenDTO {

    private int id;
    private int cursoId;
    private String curso;
    private int numero;
    private String titulo;
    private String descripcion;
    private int bimestre;
    private int sesiones;
    private int tareas;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getBimestre() { return bimestre; }
    public void setBimestre(int bimestre) { this.bimestre = bimestre; }
    public int getSesiones() { return sesiones; }
    public void setSesiones(int sesiones) { this.sesiones = sesiones; }
    public int getTareas() { return tareas; }
    public void setTareas(int tareas) { this.tareas = tareas; }
}
