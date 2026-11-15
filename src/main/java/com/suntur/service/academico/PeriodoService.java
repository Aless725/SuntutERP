package com.suntur.service.academico;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.DaoException;
import com.suntur.dao.academico.PeriodoDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.AñoLectivo;
import com.suntur.model.academico.Periodo;

/** Periodos (bimestres) del año lectivo: se generan solos (4 partes iguales) y se pueden ajustar y cerrar. */
@Service
public class PeriodoService {

    private static final String[] NOMBRES = { "I Bimestre", "II Bimestre", "III Bimestre", "IV Bimestre" };

    private final PeriodoDAO periodoDAO;
    private final AñoLectivoService años;

    public PeriodoService(PeriodoDAO periodoDAO, AñoLectivoService años) {
        this.periodoDAO = periodoDAO;
        this.años = años;
    }

    /** Periodos del año; si aún no existen se crean dividiendo el año en 4 partes iguales. */
    public List<Periodo> periodos(int año) {
        List<Periodo> lista = periodoDAO.listar(año);
        if (!lista.isEmpty()) {
            return lista;
        }
        try {
            periodoDAO.insertarTodos(generar(año));
        } catch (DaoException e) {
            // otra petición los creó al mismo tiempo: se vuelve a leer
        }
        return periodoDAO.listar(año);
    }

    private List<Periodo> generar(int año) {
        LocalDate inicio = LocalDate.of(año, 3, 1);
        LocalDate fin = LocalDate.of(año, 12, 20);
        for (AñoLectivo a : años.listarAños()) {
            if (a.getAño() == año) {
                inicio = a.getFechaInicio();
                fin = a.getFechaFin();
            }
        }
        long total = java.time.temporal.ChronoUnit.DAYS.between(inicio, fin) + 1;
        List<Periodo> lista = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Periodo p = new Periodo();
            p.setAño(año);
            p.setNumero(i + 1);
            p.setNombre(NOMBRES[i]);
            p.setFechaInicio(inicio.plusDays(total * i / 4));
            p.setFechaFin(i == 3 ? fin : inicio.plusDays(total * (i + 1) / 4 - 1));
            lista.add(p);
        }
        return lista;
    }

    public Periodo obtener(int año, int numero) {
        return periodos(año).stream().filter(p -> p.getNumero() == numero).findFirst()
                .orElseThrow(() -> new NegocioException("El bimestre " + numero + " no existe."));
    }

    /** Periodo que contiene la fecha; si cae fuera del año, el más cercano. */
    public Periodo vigente(int año, LocalDate fecha) {
        List<Periodo> lista = periodos(año);
        for (Periodo p : lista) {
            if (p.contiene(fecha)) {
                return p;
            }
        }
        return fecha.isBefore(lista.get(0).getFechaInicio()) ? lista.get(0) : lista.get(lista.size() - 1);
    }

    public void exigirAbierto(int año, int bimestre) {
        Periodo p = obtener(año, bimestre);
        if (!p.isAbierto()) {
            throw new NegocioException("El " + p.getNombre() + " está cerrado: ya no admite cambios en tareas ni notas.");
        }
    }

    /** Reemplaza nombres y fechas de los 4 periodos. Deben ser consecutivos, sin cruces y dentro del año lectivo. */
    public void actualizar(int año, List<Periodo> nuevos) {
        List<Periodo> actuales = periodos(año);
        if (nuevos.size() != actuales.size()) {
            throw new NegocioException("Se esperaban " + actuales.size() + " periodos.");
        }
        LocalDate limiteInicio = LocalDate.of(año, 1, 1);
        LocalDate limiteFin = LocalDate.of(año, 12, 31);
        for (AñoLectivo a : años.listarAños()) {
            if (a.getAño() == año) {
                limiteInicio = a.getFechaInicio();
                limiteFin = a.getFechaFin();
            }
        }
        Periodo anterior = null;
        for (int i = 0; i < nuevos.size(); i++) {
            Periodo p = nuevos.get(i);
            p.setAño(año);
            p.setNumero(i + 1);
            if (p.getNombre() == null || p.getNombre().isBlank() || p.getNombre().trim().length() > 40) {
                throw new NegocioException("El nombre de cada bimestre es obligatorio (máximo 40 caracteres).");
            }
            p.setNombre(p.getNombre().trim());
            if (p.getFechaInicio() == null || p.getFechaFin() == null) {
                throw new NegocioException("Indica las fechas de inicio y fin de cada bimestre.");
            }
            if (!p.getFechaFin().isAfter(p.getFechaInicio())) {
                throw new NegocioException(p.getNombre() + ": la fecha de fin debe ser posterior a la de inicio.");
            }
            if (p.getFechaInicio().isBefore(limiteInicio) || p.getFechaFin().isAfter(limiteFin)) {
                throw new NegocioException(p.getNombre() + " debe estar dentro del año lectivo ("
                        + limiteInicio + " a " + limiteFin + ").");
            }
            if (anterior != null && !p.getFechaInicio().isAfter(anterior.getFechaFin())) {
                throw new NegocioException(p.getNombre() + " debe empezar después de que termine " + anterior.getNombre() + ".");
            }
            anterior = p;
        }
        periodoDAO.actualizarTodos(nuevos);
    }

    public void cambiarEstado(int año, int numero, boolean cerrar) {
        obtener(año, numero);
        periodoDAO.cambiarEstado(año, numero, cerrar ? "CERRADO" : "ABIERTO");
    }
}
