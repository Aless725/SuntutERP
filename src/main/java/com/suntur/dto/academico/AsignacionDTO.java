package com.suntur.dto.academico;
/** Docente asignado a un curso en una sección durante un año lectivo. */
public class AsignacionDTO {
    private int id;
    private int anio;
    private int usuarioId;
    private String docente;
    private int seccionId;
    private String seccion;
    private int cursoId;
    private String curso;
    private int horasSemanales;
    private int bloques;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getDocente() { return docente; }
    public void setDocente(String docente) { this.docente = docente; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }
    public int getCursoId() { return cursoId; }
    public void setCursoId(int cursoId) { this.cursoId = cursoId; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public int getHorasSemanales() { return horasSemanales; }
    public void setHorasSemanales(int horasSemanales) { this.horasSemanales = horasSemanales; }
    public int getBloques() { return bloques; }
    public void setBloques(int bloques) { this.bloques = bloques; }
}
