package com.suntur.dto.academico;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.suntur.model.academico.SesionClase;

/** Una semana del año lectivo con sus sesiones de clase (programación semanal de un curso). */
public class SemanaDTO {
    private int numero;
    private LocalDate inicio;
    private LocalDate fin;
    private int bimestre;
    private List<SesionClase> sesiones = new ArrayList<>();

    public SemanaDTO() {}

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public LocalDate getFin() { return fin; }
    public void setFin(LocalDate fin) { this.fin = fin; }
    public int getBimestre() { return bimestre; }
    public void setBimestre(int bimestre) { this.bimestre = bimestre; }
    public List<SesionClase> getSesiones() { return sesiones; }
    public void setSesiones(List<SesionClase> sesiones) { this.sesiones = sesiones; }

    /** Cantidad de sesiones con título. */
    public long getPlanificadas() {
        return sesiones.stream().filter(s -> s.getTitulo() != null && !s.getTitulo().isBlank()).count();
    }
}
