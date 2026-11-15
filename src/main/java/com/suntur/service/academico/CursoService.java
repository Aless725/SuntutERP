package com.suntur.service.academico;

import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.CursoDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.Curso;

import static com.suntur.util.Validaciones.*;

/** Catálogo de cursos. */
@Service
public class CursoService {

    private final CursoDAO cursoDAO;

    public CursoService(CursoDAO cursoDAO) {
        this.cursoDAO = cursoDAO;
    }

    public List<Curso> listarCursos() {
        return cursoDAO.listar();
    }

    public Curso obtenerCurso(int id) {
        Curso c = cursoDAO.buscarPorId(id);
        if (c == null) {
            throw new NegocioException("El curso no existe.");
        }
        return c;
    }

    public void guardarCurso(int id, String nombre) {
        if (esVacio(nombre) || nombre.trim().length() < 3 || nombre.trim().length() > 80) {
            throw new NegocioException("El nombre del curso debe tener entre 3 y 80 caracteres.");
        }
        String n = nombre.trim();
        if (cursoDAO.existeNombre(n, id)) {
            throw new NegocioException("Ya existe un curso con ese nombre.");
        }
        if (id != 0) {
            obtenerCurso(id);
        }
        Curso c = new Curso();
        c.setId(id);
        c.setNombre(n);
        cursoDAO.guardar(c);
    }

    public void eliminarCurso(int id) {
        Curso c = obtenerCurso(id);
        if (cursoDAO.contarUso(id) > 0) {
            throw new NegocioException("El curso " + c.getNombre() + " tiene notas o docentes asignados y no puede eliminarse.");
        }
        cursoDAO.eliminar(id);
    }

}
