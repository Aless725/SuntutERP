package com.suntur.dto.docente;

import java.util.ArrayList;
import java.util.List;

import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;

/** Ficha central del docente en un año: datos personales, cursos asignados, carga y horario semanal. */
public class FichaDocenteDTO {

    private DocenteDTO docente;
    private int año;
    private int horas;
    private int maximo;
    private final List<AsignacionDTO> asignaciones = new ArrayList<>();
    private final List<BloqueHorarioDTO> horario = new ArrayList<>();
    private final List<String> secciones = new ArrayList<>();

    public DocenteDTO getDocente() { return docente; }
    public void setDocente(DocenteDTO docente) { this.docente = docente; }
    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }
    public int getHoras() { return horas; }
    public void setHoras(int horas) { this.horas = horas; }
    public int getMaximo() { return maximo; }
    public void setMaximo(int maximo) { this.maximo = maximo; }
    public List<AsignacionDTO> getAsignaciones() { return asignaciones; }
    public List<BloqueHorarioDTO> getHorario() { return horario; }
    /** Secciones donde el docente dicta al menos un curso. */
    public List<String> getSecciones() { return secciones; }
    public int getPorcentaje() { return maximo == 0 ? 0 : Math.min(100, Math.round(100f * horas / maximo)); }
    public boolean isSobrecargado() { return horas > maximo; }

    /** Bloques del horario de un día (1 = lunes ... 5 = viernes), ordenados por hora. */
    public List<BloqueHorarioDTO> bloquesDelDia(int dia) {
        return horario.stream().filter(b -> b.getDia() == dia)
                .sorted(java.util.Comparator.comparing(BloqueHorarioDTO::getInicio)).toList();
    }
}
