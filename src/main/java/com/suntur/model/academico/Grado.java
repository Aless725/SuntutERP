package com.suntur.model.academico;
/** Grado del catálogo (tabla grado): por ejemplo Primaria 3°. */
public class Grado {
    private int id;
    private String nivel;
    private int numero;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getEtiqueta() { return nivel + " " + numero + "°"; }
}
