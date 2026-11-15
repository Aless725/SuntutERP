package com.suntur.dto.evaluacion;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuadro del bimestre de un curso y sección: una fila por estudiante, una columna por tarea,
 * el promedio ponderado calculado y la nota ya registrada en el registro oficial.
 */
public class MatrizBimestreDTO {

    /** Fila de un estudiante: notas alineadas con la lista de tareas (null = sin nota). */
    public static class Fila {
        private int matriculaId;
        private String estudiante;
        private List<Integer> valores = new ArrayList<>();
        private Double promedio;
        private Integer notaRegistrada;

        public int getMatriculaId() { return matriculaId; }
        public void setMatriculaId(int matriculaId) { this.matriculaId = matriculaId; }
        public String getEstudiante() { return estudiante; }
        public void setEstudiante(String estudiante) { this.estudiante = estudiante; }
        public List<Integer> getValores() { return valores; }
        public void setValores(List<Integer> valores) { this.valores = valores; }
        public Double getPromedio() { return promedio; }
        public void setPromedio(Double promedio) { this.promedio = promedio; }
        public Integer getNotaRegistrada() { return notaRegistrada; }
        public void setNotaRegistrada(Integer notaRegistrada) { this.notaRegistrada = notaRegistrada; }

        /** Promedio redondeado, que es lo que se guarda como nota del bimestre. */
        public Integer getPromedioRedondeado() { return promedio == null ? null : (int) Math.round(promedio); }
        /** true si la nota registrada no coincide con el promedio actual (hay que volver a cerrar). */
        public boolean isDesactualizada() {
            return promedio != null && (notaRegistrada == null || !notaRegistrada.equals(getPromedioRedondeado()));
        }
    }

    private List<TareaResumenDTO> tareas = new ArrayList<>();
    private List<Fila> filas = new ArrayList<>();

    public List<TareaResumenDTO> getTareas() { return tareas; }
    public void setTareas(List<TareaResumenDTO> tareas) { this.tareas = tareas; }
    public List<Fila> getFilas() { return filas; }
    public void setFilas(List<Fila> filas) { this.filas = filas; }

    /** Alumnos cuya nota registrada está pendiente o desactualizada. */
    public long getPendientesDeCierre() { return filas.stream().filter(Fila::isDesactualizada).count(); }
}
