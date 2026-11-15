package com.suntur.service.finanzas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.finanzas.ActividadDAO;
import com.suntur.dao.finanzas.PagoDAO;
import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.finanzas.Actividad;

import static com.suntur.util.Validaciones.*;

/** Actividades y cobros. */
@Service
public class PagoService {

    private final ActividadDAO actividadDAO;
    private final PagoDAO pagoDAO;
    private final SeccionDAO seccionDAO;

    public PagoService(ActividadDAO actividadDAO,
            PagoDAO pagoDAO,
            SeccionDAO seccionDAO) {
        this.actividadDAO = actividadDAO;
        this.pagoDAO = pagoDAO;
        this.seccionDAO = seccionDAO;
    }

    public List<Actividad> listarActividades() {
        return actividadDAO.listar();
    }

    public void crearActividad(String nombre, String descripcion, String monto, LocalDate fecha) {
        if (esVacio(nombre)) {
            throw new NegocioException("El nombre de la actividad es obligatorio.");
        }
        BigDecimal valor;
        try {
            valor = new BigDecimal(monto == null ? "" : monto.trim());
        } catch (NumberFormatException ex) {
            throw new NegocioException("El monto no es un número válido.");
        }
        if (valor.signum() <= 0) {
            throw new NegocioException("El monto debe ser mayor que cero.");
        }
        Actividad a = new Actividad();
        a.setNombre(nombre.trim());
        a.setDescripcion(esVacio(descripcion) ? null : descripcion.trim());
        a.setMonto(valor.setScale(2, RoundingMode.HALF_UP));
        a.setFecha(fecha);
        actividadDAO.guardar(a);
    }

    /** Genera el cobro de la actividad para toda la sección. @return cobros creados */
    public int asignarActividad(int actividadId, int seccionId, int anio) {
        if (actividadDAO.buscarPorId(actividadId) == null || seccionDAO.buscarPorId(seccionId) == null) {
            throw new NegocioException("Selecciona una actividad y una sección válidas.");
        }
        return pagoDAO.asignarASeccion(actividadId, seccionId, anio);
    }

    public List<PagoDTO> listarPagos(int anio, String estado) {
        return pagoDAO.listar(anio, estado);
    }

    public void registrarPago(int pagoId) {
        if (!pagoDAO.marcarPagado(pagoId, LocalDate.now())) {
            throw new NegocioException("El pago no existe o ya estaba registrado.");
        }
    }

}
