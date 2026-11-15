package com.suntur.dto.academico;
/** Horas semanales asignadas a un docente en un año frente al máximo permitido. */
public class CargaDocenteDTO {
    private int usuarioId;
    private String docente;
    private int horas;
    private int maximo;

    public CargaDocenteDTO(int usuarioId, String docente, int horas, int maximo) {
        this.usuarioId = usuarioId;
        this.docente = docente;
        this.horas = horas;
        this.maximo = maximo;
    }

    public int getUsuarioId() { return usuarioId; }
    public String getDocente() { return docente; }
    public int getHoras() { return horas; }
    public int getMaximo() { return maximo; }
    public int getPorcentaje() { return maximo == 0 ? 0 : Math.min(100, Math.round(100f * horas / maximo)); }
    public boolean isExcedida() { return horas > maximo; }
}
