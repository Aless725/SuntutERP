package com.suntur.model.academico;

/** Sesión de clase de una semana del año para un curso (tabla sesion_clase). */
public class SesionClase {
    private int id;
    private int año;
    private int cursoId;
    private int semana;
    private int numero;
    private String titulo;
    private Integer unidadId;

    public SesionClase() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public int getSemana() { return semana; }
    public void setSemana(int semana) { this.semana = semana; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getUnidadId() { return unidadId; }
    public void setUnidadId(Integer unidadId) { this.unidadId = unidadId; }
}
