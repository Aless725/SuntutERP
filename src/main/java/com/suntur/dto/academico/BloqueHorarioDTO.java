package com.suntur.dto.academico;

import java.time.Duration;
import java.time.LocalTime;

/** Franja semanal de una asignación (día 1 = lunes ... 5 = viernes). */
public class BloqueHorarioDTO {
    private static final String[] DIAS = {"", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};

    private int id;
    private int asignacionId;
    private int dia;
    private LocalTime inicio;
    private LocalTime fin;
    // Datos de la asignación, para validar cruces y mostrar el horario.
    private int usuarioId;
    private int seccionId;
    private String curso;
    private String seccion;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAsignacionId() { return asignacionId; }
    public void setAsignacionId(int asignacionId) { this.asignacionId = asignacionId; }
    public int getDia() { return dia; }
    public void setDia(int dia) { this.dia = dia; }
    public LocalTime getInicio() { return inicio; }
    public void setInicio(LocalTime inicio) { this.inicio = inicio; }
    public LocalTime getFin() { return fin; }
    public void setFin(LocalTime fin) { this.fin = fin; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public String getDiaNombre() { return dia >= 1 && dia <= 5 ? DIAS[dia] : ""; }
    public long getMinutos() { return Duration.between(inicio, fin).toMinutes(); }
    public boolean cruzaCon(BloqueHorarioDTO otro) {
        return dia == otro.dia && inicio.isBefore(otro.fin) && otro.inicio.isBefore(fin);
    }
    public String getRango() { return inicio + " - " + fin; }
}
