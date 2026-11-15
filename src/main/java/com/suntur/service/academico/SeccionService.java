package com.suntur.service.academico;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.GradoDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.Seccion;

/** Secciones y aforo (vacantes). */
@Service
public class SeccionService {

    private final SeccionDAO seccionDAO;
    private final GradoDAO gradoDAO;
    private final AnioLectivoService anios;

    public SeccionService(SeccionDAO seccionDAO,
            GradoDAO gradoDAO,
            AnioLectivoService anios) {
        this.seccionDAO = seccionDAO;
        this.gradoDAO = gradoDAO;
        this.anios = anios;
    }

    public List<Seccion> listarSecciones() {
        return seccionDAO.listar();
    }

    /** Secciones visibles para el usuario; si permitidas es null devuelve todas. */
    public List<Seccion> listarSeccionesPara(Set<Integer> permitidas) {
        List<Seccion> todas = seccionDAO.listar();
        return permitidas == null ? todas : todas.stream().filter(s -> permitidas.contains(s.getId())).toList();
    }

    public List<SeccionAforoDTO> listarSeccionesAforo(int anio) {
        return seccionDAO.listarConAforo(anio);
    }

    public SeccionAforoDTO obtenerSeccionAforo(int id, int anio) {
        SeccionAforoDTO s = seccionDAO.buscarConAforo(id, anio);
        if (s == null) {
            throw new NegocioException("La sección no existe.");
        }
        return s;
    }

    private void validarSeccion(String nivel, int grado, String nombre, int vacantes) {
        if (!gradoDAO.existe(nivel, grado)) {
            throw new NegocioException("El grado " + nivel + " " + grado + "° no está en el catálogo; créalo en Grados.");
        }
        if (nombre == null || !nombre.trim().toUpperCase().matches("[A-Z]{1,2}")) {
            throw new NegocioException("El nombre de la sección debe ser una o dos letras (por ejemplo A, B).");
        }
        if (vacantes < 1 || vacantes > 60) {
            throw new NegocioException("El aforo debe estar entre 1 y 60 vacantes.");
        }
    }

    public void guardarSeccionConAforo(int id, String nivel, int grado, String nombre, int vacantes) {
        validarSeccion(nivel, grado, nombre, vacantes);
        String nom = nombre.trim().toUpperCase();
        if (seccionDAO.existe(nivel, grado, nom, id)) {
            throw new NegocioException("Ya existe la sección " + nivel + " " + grado + "° " + nom + ".");
        }
        Seccion s = new Seccion();
        s.setId(id);
        s.setNivel(nivel);
        s.setGrado(grado);
        s.setNombre(nom);
        if (id == 0) {
            seccionDAO.crearConVacantes(s, vacantes);
            return;
        }
        Seccion previa = seccionDAO.buscarPorId(id);
        if (previa == null) {
            throw new NegocioException("La sección no existe.");
        }
        boolean cambiaIdentidad = !previa.getNivel().equals(nivel) || previa.getGrado() != grado;
        if (cambiaIdentidad && seccionDAO.contarMatriculas(id) > 0) {
            throw new NegocioException("La sección tiene matrículas; no se puede cambiar su nivel ni grado.");
        }
        int ocupadas = seccionDAO.contarMatriculasActivas(id, anios.anioActual());
        if (vacantes < ocupadas) {
            throw new NegocioException("El aforo no puede ser menor a los " + ocupadas + " alumnos matriculados.");
        }
        seccionDAO.actualizarConVacantes(s, vacantes);
    }

    /** Crea las secciones A, B, C... de un grado de una sola vez (todo o nada). */
    public int generarSecciones(String nivel, int grado, int cantidad, int vacantes) {
        validarSeccion(nivel, grado, "A", vacantes);
        if (cantidad < 1 || cantidad > 8) {
            throw new NegocioException("Puedes generar de 1 a 8 secciones a la vez.");
        }
        List<Seccion> nuevas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            String nombre = String.valueOf((char) ('A' + i));
            if (seccionDAO.existe(nivel, grado, nombre, 0)) {
                continue;
            }
            Seccion s = new Seccion();
            s.setNivel(nivel);
            s.setGrado(grado);
            s.setNombre(nombre);
            nuevas.add(s);
        }
        if (nuevas.isEmpty()) {
            throw new NegocioException("Todas esas secciones ya existen.");
        }
        return seccionDAO.crearVarias(nuevas, vacantes);
    }

    public void eliminarSeccion(int id) {
        Seccion s = seccionDAO.buscarPorId(id);
        if (s == null) {
            throw new NegocioException("La sección no existe.");
        }
        if (seccionDAO.contarMatriculas(id) > 0) {
            throw new NegocioException("La sección " + s.getEtiqueta() + " tiene matrículas registradas y no puede eliminarse.");
        }
        if (seccionDAO.contarAsignaciones(id) > 0) {
            throw new NegocioException("La sección " + s.getEtiqueta() + " tiene docentes asignados; quítalos primero.");
        }
        seccionDAO.eliminar(id);
    }

}
