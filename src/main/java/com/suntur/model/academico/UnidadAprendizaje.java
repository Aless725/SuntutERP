package com.suntur.model.academico;

/** Unidad de aprendizaje de un curso en un año lectivo (tabla unidad_aprendizaje). */
public class UnidadAprendizaje {
    private int id;
    private int año;
    private int cursoId;
    private int numero;
    private String titulo;
    private String descripcion;
    private int bimestre;

    public UnidadAprendizaje() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getBimestre() { return bimestre; }
    public void setBimestre(int bimestre) { this.bimestre = bimestre; }

    /** "Unidad 2: Título". */
    public String getEtiqueta() { return "Unidad " + numero + ": " + titulo; }
}
