package com.suntur.dto.configuracion;

/** Parámetro configurable del sistema, listo para mostrarse en el formulario de Configuración. */
public class ParametroDTO {
    private final String clave;
    private final String grupo;
    private final String etiqueta;
    private final String ayuda;
    private final String tipo;      // texto | numero | hora
    private final String valor;
    private final String porDefecto;
    private final int min;
    private final int max;

    public ParametroDTO(String clave, String grupo, String etiqueta, String ayuda, String tipo,
                        String valor, String porDefecto, int min, int max) {
        this.clave = clave;
        this.grupo = grupo;
        this.etiqueta = etiqueta;
        this.ayuda = ayuda;
        this.tipo = tipo;
        this.valor = valor;
        this.porDefecto = porDefecto;
        this.min = min;
        this.max = max;
    }

    public String getClave() { return clave; }
    public String getGrupo() { return grupo; }
    public String getEtiqueta() { return etiqueta; }
    public String getAyuda() { return ayuda; }
    public String getTipo() { return tipo; }
    public String getValor() { return valor; }
    public String getPorDefecto() { return porDefecto; }
    public int getMin() { return min; }
    public int getMax() { return max; }
    /** Nombre del campo HTML: la clave con puntos cambiados por guion bajo. */
    public String getCampo() { return clave.replace('.', '_'); }
    public boolean isModificado() { return !valor.equals(porDefecto); }
}
