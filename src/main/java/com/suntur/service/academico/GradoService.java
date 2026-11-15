package com.suntur.service.academico;

import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.GradoDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.Grado;

/** Catálogo de grados. */
@Service
public class GradoService {

    private static final List<String> NIVELES = List.of("Primaria", "Secundaria");

    private final GradoDAO gradoDAO;

    public GradoService(GradoDAO gradoDAO) {
        this.gradoDAO = gradoDAO;
    }

    public List<Grado> listarGrados() {
        return gradoDAO.listar();
    }

    public void crearGrado(String nivel, int numero) {
        if (!NIVELES.contains(nivel)) {
            throw new NegocioException("Elige un nivel válido.");
        }
        int maximo = "Primaria".equals(nivel) ? 6 : 5;
        if (numero < 1 || numero > maximo) {
            throw new NegocioException("En " + nivel + " el grado debe estar entre 1 y " + maximo + ".");
        }
        if (gradoDAO.existe(nivel, numero)) {
            throw new NegocioException("Ese grado ya está registrado.");
        }
        gradoDAO.insertar(nivel, numero);
    }

    public void eliminarGrado(int id) {
        Grado g = gradoDAO.buscar(id);
        if (g == null) {
            throw new NegocioException("El grado no existe.");
        }
        if (gradoDAO.contarSecciones(g.getNivel(), g.getNumero()) > 0) {
            throw new NegocioException("El grado " + g.getEtiqueta() + " tiene secciones; elimínalas primero.");
        }
        gradoDAO.eliminar(id);
    }

}
