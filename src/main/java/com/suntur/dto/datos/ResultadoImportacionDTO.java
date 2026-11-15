package com.suntur.dto.datos;

import java.util.ArrayList;
import java.util.List;

/** Resumen de una importación ya ejecutada. */
public class ResultadoImportacionDTO {

    private int creados;
    private int matriculados;
    private final List<String> avisos = new ArrayList<>();

    public int getCreados() { return creados; }
    public void setCreados(int creados) { this.creados = creados; }
    public int getMatriculados() { return matriculados; }
    public void setMatriculados(int matriculados) { this.matriculados = matriculados; }
    public List<String> getAvisos() { return avisos; }
}
