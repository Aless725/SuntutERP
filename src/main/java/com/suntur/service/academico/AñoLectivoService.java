package com.suntur.service.academico;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.suntur.dao.academico.AñoLectivoDAO;
import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.AñoLectivo;

/** Años lectivos: año vigente, apertura, cierre y validación de que un año admita cambios. */
@Service
public class AñoLectivoService {

    private final AñoLectivoDAO añoLectivoDAO;
    private final MatriculaDAO matriculaDAO;
    private final AsignacionDAO asignacionDAO;
    private final String añoConfigurado;

    public AñoLectivoService(AñoLectivoDAO añoLectivoDAO,
            MatriculaDAO matriculaDAO,
            AsignacionDAO asignacionDAO,
            @Value("${suntur.anio:}") String añoConfigurado) {
        this.añoLectivoDAO = añoLectivoDAO;
        this.matriculaDAO = matriculaDAO;
        this.asignacionDAO = asignacionDAO;
        this.añoConfigurado = añoConfigurado;
    }

    public int añoActual() {
        if (añoFijadoPorConfiguracion()) {
            return Integer.parseInt(añoConfigurado);
        }
        AñoLectivo actual = añoLectivoDAO.actual();
        return actual != null ? actual.getAño() : Year.now().getValue();
    }

    /** true si application.properties fija el año (suntur.anio) y por tanto ignora el año marcado como actual. */
    public boolean añoFijadoPorConfiguracion() {
        return añoConfigurado != null && añoConfigurado.matches("\\d{4}");
    }

    public List<AñoLectivo> listarAños() {
        return añoLectivoDAO.listar();
    }

    public AñoLectivo obtenerAño(int año) {
        AñoLectivo a = añoLectivoDAO.buscar(año);
        if (a == null) {
            throw new NegocioException("El año lectivo no existe.");
        }
        return a;
    }

    public void guardarAño(int año, LocalDate inicio, LocalDate fin, boolean nuevo) {
        if (año < 2000 || año > 2100) {
            throw new NegocioException("El año debe estar entre 2000 y 2100.");
        }
        if (inicio == null || fin == null) {
            throw new NegocioException("Indica la fecha de inicio y de fin de clases.");
        }
        if (!fin.isAfter(inicio)) {
            throw new NegocioException("La fecha de fin debe ser posterior a la de inicio.");
        }
        if (inicio.getYear() != año) {
            throw new NegocioException("El inicio de clases debe caer dentro del año " + año + ".");
        }
        if (nuevo) {
            if (añoLectivoDAO.buscar(año) != null) {
                throw new NegocioException("Ya existe el año lectivo " + año + ".");
            }
            AñoLectivo a = new AñoLectivo();
            a.setAño(año);
            a.setFechaInicio(inicio);
            a.setFechaFin(fin);
            a.setActual(añoLectivoDAO.contar() == 0);
            añoLectivoDAO.insertar(a);
        } else {
            obtenerAño(año);
            añoLectivoDAO.actualizarFechas(año, inicio, fin);
        }
    }

    public void marcarAñoActual(int año) {
        if (!obtenerAño(año).isAbierto()) {
            throw new NegocioException("Reabre el año " + año + " antes de marcarlo como actual.");
        }
        añoLectivoDAO.marcarActual(año);
    }

    public void cambiarEstadoAño(int año, boolean cerrar) {
        AñoLectivo a = obtenerAño(año);
        if (cerrar && a.isActual()) {
            throw new NegocioException("No puedes cerrar el año actual; marca primero otro año como actual.");
        }
        añoLectivoDAO.cambiarEstado(año, cerrar ? "CERRADO" : "ABIERTO");
    }

    public void eliminarAño(int año) {
        AñoLectivo a = obtenerAño(año);
        if (a.isActual()) {
            throw new NegocioException("No puedes eliminar el año actual.");
        }
        if (matriculaDAO.contarActivas(año) > 0 || asignacionDAO.contarPorAño(año) > 0) {
            throw new NegocioException("El año " + año + " tiene matrículas o asignaciones; ciérralo en lugar de eliminarlo.");
        }
        añoLectivoDAO.eliminar(año);
    }

    /** Año usable para asignaciones: debe existir como año lectivo abierto (o no estar registrado). */
    public void exigirAñoAbierto(int año) {
        AñoLectivo a = añoLectivoDAO.buscar(año);
        if (a != null && !a.isAbierto()) {
            throw new NegocioException("El año lectivo " + año + " está cerrado.");
        }
    }

}
