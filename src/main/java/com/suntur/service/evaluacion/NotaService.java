package com.suntur.service.evaluacion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.CursoDAO;
import com.suntur.dao.evaluacion.NotaDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.evaluacion.BoletaFilaDTO;
import com.suntur.dto.evaluacion.NotaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.exception.NegocioException;

/** Calificaciones y boleta de notas. */
@Service
public class NotaService {

    private final NotaDAO notaDAO;
    private final CursoDAO cursoDAO;
    private final MatriculaDAO matriculaDAO;

    public NotaService(NotaDAO notaDAO,
            CursoDAO cursoDAO,
            MatriculaDAO matriculaDAO) {
        this.notaDAO = notaDAO;
        this.cursoDAO = cursoDAO;
        this.matriculaDAO = matriculaDAO;
    }

    public List<NotaDTO> listarNotas(int seccionId, int cursoId, int bimestre, int anio) {
        return notaDAO.listarPorSeccion(seccionId, anio, cursoId, bimestre);
    }

    /**
     * Guarda las notas enviadas (clave = id de matrícula, valor = texto). Los campos vacíos se ignoran.
     * @return cantidad de notas guardadas
     */
    public int guardarNotas(Map<Integer, String> notasPorMatricula, int cursoId, int bimestre) {
        if (bimestre < 1 || bimestre > 4) {
            throw new NegocioException("El bimestre debe estar entre 1 y 4.");
        }
        if (cursoDAO.buscarPorId(cursoId) == null) {
            throw new NegocioException("Selecciona un curso válido.");
        }
        // Se valida todo antes de guardar para no dejar el registro a medias.
        Map<Integer, Integer> validas = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> en : notasPorMatricula.entrySet()) {
            String txt = en.getValue() == null ? "" : en.getValue().trim();
            if (txt.isEmpty()) {
                continue;
            }
            int valor;
            try {
                valor = Integer.parseInt(txt);
            } catch (NumberFormatException ex) {
                throw new NegocioException("Las notas deben ser números enteros entre 0 y 20.");
            }
            if (valor < 0 || valor > 20) {
                throw new NegocioException("Las notas deben estar entre 0 y 20.");
            }
            validas.put(en.getKey(), valor);
        }
        validas.forEach((matriculaId, valor) -> notaDAO.guardar(matriculaId, cursoId, bimestre, valor));
        return validas.size();
    }

    public BoletaDTO boleta(int matriculaId) {
        MatriculaDTO mat = matriculaDAO.buscarDTO(matriculaId);
        if (mat == null) {
            throw new NegocioException("La matrícula no existe.");
        }
        Map<String, Integer[]> porCurso = new LinkedHashMap<>();
        for (Object[] fila : notaDAO.notasDeMatricula(matriculaId)) {
            Integer[] b = porCurso.computeIfAbsent((String) fila[0], k -> new Integer[4]);
            if (fila[1] != null && fila[2] != null) {
                b[(Integer) fila[1] - 1] = (Integer) fila[2];
            }
        }
        List<BoletaFilaDTO> filas = new ArrayList<>();
        double suma = 0;
        int conNota = 0;
        for (Map.Entry<String, Integer[]> en : porCurso.entrySet()) {
            Integer[] b = en.getValue();
            BoletaFilaDTO f = new BoletaFilaDTO();
            f.setCurso(en.getKey());
            f.setB1(b[0]);
            f.setB2(b[1]);
            f.setB3(b[2]);
            f.setB4(b[3]);
            f.setPromedio(promedio(b));
            if (f.getPromedio() != null) {
                suma += f.getPromedio();
                conNota++;
            }
            filas.add(f);
        }
        BoletaDTO boleta = new BoletaDTO();
        boleta.setMatricula(mat);
        boleta.setFilas(filas);
        boleta.setPromedioGeneral(conNota == 0 ? null : suma / conNota);
        return boleta;
    }

    private static Double promedio(Integer[] notas) {
        double suma = 0;
        int n = 0;
        for (Integer v : notas) {
            if (v != null) {
                suma += v;
                n++;
            }
        }
        return n == 0 ? null : suma / n;
    }

}
