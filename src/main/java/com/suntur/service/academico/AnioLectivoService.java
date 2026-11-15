package com.suntur.service.academico;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AnioLectivoDAO;
import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.AnioLectivo;

/** Años lectivos: año vigente, apertura, cierre y validación de que un año admita cambios. */
@Service
public class AnioLectivoService {

    private final AnioLectivoDAO anioLectivoDAO;
    private final MatriculaDAO matriculaDAO;
    private final AsignacionDAO asignacionDAO;
    private final String anioConfigurado;

    public AnioLectivoService(AnioLectivoDAO anioLectivoDAO,
            MatriculaDAO matriculaDAO,
            AsignacionDAO asignacionDAO,
            @Value("${suntur.anio:}") String anioConfigurado) {
        this.anioLectivoDAO = anioLectivoDAO;
        this.matriculaDAO = matriculaDAO;
        this.asignacionDAO = asignacionDAO;
        this.anioConfigurado = anioConfigurado;
    }

    public int anioActual() {
        if (anioFijadoPorConfiguracion()) {
            return Integer.parseInt(anioConfigurado);
        }
        AnioLectivo actual = anioLectivoDAO.actual();
        return actual != null ? actual.getAnio() : Year.now().getValue();
    }

    /** true si application.properties fija el año (suntur.anio) y por tanto ignora el año marcado como actual. */
    public boolean anioFijadoPorConfiguracion() {
        return anioConfigurado != null && anioConfigurado.matches("\\d{4}");
    }

    public List<AnioLectivo> listarAnios() {
        return anioLectivoDAO.listar();
    }

    public AnioLectivo obtenerAnio(int anio) {
        AnioLectivo a = anioLectivoDAO.buscar(anio);
        if (a == null) {
            throw new NegocioException("El año lectivo no existe.");
        }
        return a;
    }

    public void guardarAnio(int anio, LocalDate inicio, LocalDate fin, boolean nuevo) {
        if (anio < 2000 || anio > 2100) {
            throw new NegocioException("El año debe estar entre 2000 y 2100.");
        }
        if (inicio == null || fin == null) {
            throw new NegocioException("Indica la fecha de inicio y de fin de clases.");
        }
        if (!fin.isAfter(inicio)) {
            throw new NegocioException("La fecha de fin debe ser posterior a la de inicio.");
        }
        if (inicio.getYear() != anio) {
            throw new NegocioException("El inicio de clases debe caer dentro del año " + anio + ".");
        }
        if (nuevo) {
            if (anioLectivoDAO.buscar(anio) != null) {
                throw new NegocioException("Ya existe el año lectivo " + anio + ".");
            }
            AnioLectivo a = new AnioLectivo();
            a.setAnio(anio);
            a.setFechaInicio(inicio);
            a.setFechaFin(fin);
            a.setActual(anioLectivoDAO.contar() == 0);
            anioLectivoDAO.insertar(a);
        } else {
            obtenerAnio(anio);
            anioLectivoDAO.actualizarFechas(anio, inicio, fin);
        }
    }

    public void marcarAnioActual(int anio) {
        if (!obtenerAnio(anio).isAbierto()) {
            throw new NegocioException("Reabre el año " + anio + " antes de marcarlo como actual.");
        }
        anioLectivoDAO.marcarActual(anio);
    }

    public void cambiarEstadoAnio(int anio, boolean cerrar) {
        AnioLectivo a = obtenerAnio(anio);
        if (cerrar && a.isActual()) {
            throw new NegocioException("No puedes cerrar el año actual; marca primero otro año como actual.");
        }
        anioLectivoDAO.cambiarEstado(anio, cerrar ? "CERRADO" : "ABIERTO");
    }

    public void eliminarAnio(int anio) {
        AnioLectivo a = obtenerAnio(anio);
        if (a.isActual()) {
            throw new NegocioException("No puedes eliminar el año actual.");
        }
        if (matriculaDAO.contarActivas(anio) > 0 || asignacionDAO.contarPorAnio(anio) > 0) {
            throw new NegocioException("El año " + anio + " tiene matrículas o asignaciones; ciérralo en lugar de eliminarlo.");
        }
        anioLectivoDAO.eliminar(anio);
    }

    /** Año usable para asignaciones: debe existir como año lectivo abierto (o no estar registrado). */
    public void exigirAnioAbierto(int anio) {
        AnioLectivo a = anioLectivoDAO.buscar(anio);
        if (a != null && !a.isAbierto()) {
            throw new NegocioException("El año lectivo " + anio + " está cerrado.");
        }
    }

}
