package com.suntur.dto.academico;
/** Avance de la asignación docente de una sección: cursos con docente y cursos sin horario definido. */
public class CoberturaSeccionDTO {
    private final SeccionAforoDTO seccion;
    private final int totalCursos;
    private final int asignados;
    private final int sinHorario;

    public CoberturaSeccionDTO(SeccionAforoDTO seccion, int totalCursos, int asignados, int sinHorario) {
        this.seccion = seccion;
        this.totalCursos = totalCursos;
        this.asignados = asignados;
        this.sinHorario = sinHorario;
    }

    public SeccionAforoDTO getSeccion() { return seccion; }
    public int getTotalCursos() { return totalCursos; }
    public int getAsignados() { return asignados; }
    public int getSinHorario() { return sinHorario; }
    public int getPendientes() { return Math.max(0, totalCursos - asignados); }
    public int getPorcentaje() { return totalCursos == 0 ? 0 : Math.min(100, Math.round(100f * asignados / totalCursos)); }
    /** Todos los cursos tienen docente y horario. */
    public boolean isCompleta() { return totalCursos > 0 && asignados >= totalCursos && sinHorario == 0; }
}
