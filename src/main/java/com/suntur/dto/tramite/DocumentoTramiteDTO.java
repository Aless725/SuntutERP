package com.suntur.dto.tramite;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.model.estudiante.Estudiante;

/** Datos necesarios para imprimir el documento que resulta de un trámite. */
public class DocumentoTramiteDTO {

    private TramiteDTO tramite;
    private Estudiante estudiante;
    private MatriculaDTO matricula;
    private final List<BoletaDTO> boletas = new ArrayList<>();
    private int añoReferencia;
    private int puesto;
    private int total;
    private boolean enTercio;
    private Double promedio;
    private String conducta = "";
    private String conductaTexto = "";
    private int notaMinima;
    private LocalDate emision = LocalDate.now();

    public TramiteDTO getTramite() { return tramite; }
    public void setTramite(TramiteDTO tramite) { this.tramite = tramite; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    /** Matrícula vigente (o la más reciente) del estudiante; puede ser null si nunca estuvo matriculado. */
    public MatriculaDTO getMatricula() { return matricula; }
    public void setMatricula(MatriculaDTO matricula) { this.matricula = matricula; }
    public List<BoletaDTO> getBoletas() { return boletas; }
    /** Año usado como referencia (año de la matrícula o del cuadro de mérito). */
    public int getAñoReferencia() { return añoReferencia; }
    public void setAñoReferencia(int añoReferencia) { this.añoReferencia = añoReferencia; }
    public int getPuesto() { return puesto; }
    public void setPuesto(int puesto) { this.puesto = puesto; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public boolean isEnTercio() { return enTercio; }
    public void setEnTercio(boolean enTercio) { this.enTercio = enTercio; }
    public Double getPromedio() { return promedio; }
    public void setPromedio(Double promedio) { this.promedio = promedio; }
    public String getConducta() { return conducta; }
    public void setConducta(String conducta) { this.conducta = conducta; }
    public String getConductaTexto() { return conductaTexto; }
    public void setConductaTexto(String conductaTexto) { this.conductaTexto = conductaTexto; }
    public int getNotaMinima() { return notaMinima; }
    public void setNotaMinima(int notaMinima) { this.notaMinima = notaMinima; }
    public LocalDate getEmision() { return emision; }
    public void setEmision(LocalDate emision) { this.emision = emision; }
}
