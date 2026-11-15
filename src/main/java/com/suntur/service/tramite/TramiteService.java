package com.suntur.service.tramite;

import static com.suntur.util.Validaciones.esVacio;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dao.estudiante.EstudianteDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dao.tramite.TramiteDAO;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.dto.tramite.DocumentoTramiteDTO;
import com.suntur.dto.tramite.HistorialTramiteDTO;
import com.suntur.dto.tramite.TramiteDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.model.tramite.TramiteTipo;
import com.suntur.service.academico.AñoLectivoService;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.evaluacion.NotaService;
import com.suntur.service.matricula.MatriculaService;

/**
 * Trámites administrativos centralizados (constancias, certificados, traslados, matrícula).
 * Flujo: SOLICITADO -> EN_PROCESO -> LISTO -> ENTREGADO, o RECHAZADO desde cualquier estado abierto.
 * Cada cambio queda en el historial con el usuario que lo hizo.
 */
@Service
public class TramiteService {

    private static final Set<String> CONDUCTAS = Set.of("AD", "A", "B", "C");

    private final TramiteDAO tramiteDAO;
    private final EstudianteDAO estudianteDAO;
    private final MatriculaDAO matriculaDAO;
    private final MatriculaService matriculas;
    private final NotaService notas;
    private final ConfiguracionService configuracion;
    private final AñoLectivoService años;

    public TramiteService(TramiteDAO tramiteDAO, EstudianteDAO estudianteDAO, MatriculaDAO matriculaDAO,
                          MatriculaService matriculas, NotaService notas, ConfiguracionService configuracion,
                          AñoLectivoService años) {
        this.tramiteDAO = tramiteDAO;
        this.estudianteDAO = estudianteDAO;
        this.matriculaDAO = matriculaDAO;
        this.matriculas = matriculas;
        this.notas = notas;
        this.configuracion = configuracion;
        this.años = años;
    }

    // ------------------------------------------------------------------ Catálogo
    /** Crea los tipos de trámite iniciales la primera vez. */
    public void sembrarCatalogo() {
        if (tramiteDAO.contarTipos() > 0) {
            return;
        }
        crearTipo("MATRICULA", "Matrícula y ratificación", "Solicitud de matrícula o ratificación para el siguiente año.", "0", 3, 1);
        crearTipo("TRASLADO", "Traslado de matrícula", "Retiro del estudiante para continuar en otra institución.", "0", 5, 2);
        crearTipo("CERTIFICADO", "Certificado oficial de estudios", "Certificado con las notas finales de todos los grados cursados.", "15.00", 7, 3);
        crearTipo("CONSTANCIA_ESTUDIOS", "Constancia de estudios", "Acredita que el estudiante cursa estudios en la institución.", "5.00", 2, 4);
        crearTipo("CONDUCTA", "Constancia de conducta", "Acredita el calificativo de conducta del estudiante.", "5.00", 3, 5);
        crearTipo("TERCIO", "Constancia de tercio superior", "Acredita que el estudiante pertenece al tercio superior de su grado.", "8.00", 5, 6);
    }

    private void crearTipo(String codigo, String nombre, String descripcion, String costo, int dias, int orden) {
        TramiteTipo t = new TramiteTipo();
        t.setCodigo(codigo);
        t.setNombre(nombre);
        t.setDescripcion(descripcion);
        t.setCosto(new BigDecimal(costo));
        t.setDiasAtencion(dias);
        t.setOrden(orden);
        tramiteDAO.crearTipo(t);
    }

    public List<TramiteTipo> tipos(boolean soloActivos) {
        return tramiteDAO.tipos().stream().filter(t -> !soloActivos || t.isActivo()).toList();
    }

    public void configurarTipo(String codigo, String descripcion, String costo, int dias, boolean activo) {
        if (tramiteDAO.tipo(codigo) == null) {
            throw new NegocioException("El tipo de trámite no existe.");
        }
        BigDecimal c;
        try {
            c = new BigDecimal(costo == null ? "" : costo.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new NegocioException("El costo debe ser un número (ejemplo: 5.00).");
        }
        if (c.signum() < 0 || c.compareTo(new BigDecimal("9999")) > 0) {
            throw new NegocioException("El costo debe estar entre 0 y 9999.");
        }
        if (dias < 1 || dias > 60) {
            throw new NegocioException("Los días de atención deben estar entre 1 y 60.");
        }
        if (descripcion != null && descripcion.length() > 200) {
            throw new NegocioException("La descripción no puede superar los 200 caracteres.");
        }
        tramiteDAO.actualizarTipo(codigo, esVacio(descripcion) ? null : descripcion.trim(), c, dias, activo);
    }

    // ------------------------------------------------------------------ Consulta
    public List<TramiteDTO> listar(String estado, String tipo, String texto) {
        return tramiteDAO.listar(estado, tipo, texto);
    }

    public TramiteDTO obtener(int id) {
        TramiteDTO t = tramiteDAO.buscar(id);
        if (t == null) {
            throw new NegocioException("El trámite no existe.");
        }
        return t;
    }

    public List<HistorialTramiteDTO> historial(int id) {
        return tramiteDAO.historial(id);
    }

    public Map<String, Integer> contarPorEstado() {
        return tramiteDAO.contarPorEstado();
    }

    public int contarPendientes() {
        Map<String, Integer> m = tramiteDAO.contarPorEstado();
        return m.get("SOLICITADO") + m.get("EN_PROCESO") + m.get("LISTO");
    }

    public int contarVencidos() {
        return tramiteDAO.contarVencidos();
    }

    public TramiteTipo tipo(String codigo) {
        TramiteTipo t = tramiteDAO.tipo(codigo);
        if (t == null) {
            throw new NegocioException("El tipo de trámite no existe.");
        }
        return t;
    }

    // ------------------------------------------------------------------ Solicitud
    /** El estudiante se identifica por su DNI (los 8 primeros dígitos del texto enviado). */
    public int crear(String tipoCodigo, String dniTexto, String solicitante, String detalle, int usuarioId) {
        TramiteTipo tipo = tipo(tipoCodigo);
        if (!tipo.isActivo()) {
            throw new NegocioException("Ese tipo de trámite está desactivado.");
        }
        String dni = dniTexto == null ? "" : dniTexto.trim();
        if (dni.length() >= 8 && dni.substring(0, 8).matches("\\d{8}")) {
            dni = dni.substring(0, 8);
        }
        Estudiante est = estudianteDAO.buscarPorDni(dni);
        if (est == null) {
            throw new NegocioException("No se encontró un estudiante con el DNI indicado.");
        }
        if ("INACTIVO".equals(est.getEstado())) {
            throw new NegocioException("El estudiante está inactivo; reactívalo para registrar el trámite.");
        }
        if (!esVacio(solicitante) && solicitante.trim().length() > 120) {
            throw new NegocioException("El nombre del solicitante supera los 120 caracteres.");
        }
        if (!esVacio(detalle) && detalle.trim().length() > 200) {
            throw new NegocioException("El detalle supera los 200 caracteres.");
        }
        String det = esVacio(detalle) ? null : detalle.trim();
        if ("TRASLADO".equals(tipoCodigo) && det == null) {
            throw new NegocioException("Indica la institución de destino del traslado.");
        }
        String quien = esVacio(solicitante) ? est.getApoderado() : solicitante.trim();
        int año = años.añoActual();
        for (int intento = 0; ; intento++) {
            String codigo = String.format("TR-%d-%04d", año, tramiteDAO.ultimoNumero(año) + 1);
            try {
                int id = tramiteDAO.insertar(codigo, tipoCodigo, est.getId(), quien, det, tipo.getCosto(),
                        sumarDiasHabiles(LocalDate.now(), tipo.getDiasAtencion()), usuarioId);
                tramiteDAO.agregarHistorial(id, "SOLICITADO", "Trámite registrado.", usuarioId);
                return id;
            } catch (RuntimeException e) {
                if (intento >= 2) {
                    throw e; // código duplicado por concurrencia: se reintenta hasta 3 veces
                }
            }
        }
    }

    static LocalDate sumarDiasHabiles(LocalDate desde, int dias) {
        LocalDate f = desde;
        int restantes = dias;
        while (restantes > 0) {
            f = f.plusDays(1);
            if (f.getDayOfWeek() != DayOfWeek.SATURDAY && f.getDayOfWeek() != DayOfWeek.SUNDAY) {
                restantes--;
            }
        }
        return f;
    }

    // ------------------------------------------------------------------ Flujo de atención
    private TramiteDTO abierto(int id) {
        TramiteDTO t = obtener(id);
        if (t.isFinalizado()) {
            throw new NegocioException("El trámite ya está " + t.getEstadoEtiqueta().toLowerCase() + ".");
        }
        return t;
    }

    public void guardarDetalle(int id, String detalle, int usuarioId) {
        TramiteDTO t = abierto(id);
        if (!esVacio(detalle) && detalle.trim().length() > 200) {
            throw new NegocioException("El detalle supera los 200 caracteres.");
        }
        tramiteDAO.actualizarDetalle(id, esVacio(detalle) ? null : detalle.trim());
        tramiteDAO.agregarHistorial(id, t.getEstado(), "Detalle actualizado.", usuarioId);
    }

    public void atender(int id, int usuarioId) {
        TramiteDTO t = abierto(id);
        if (!"SOLICITADO".equals(t.getEstado())) {
            throw new NegocioException("El trámite ya se está atendiendo.");
        }
        tramiteDAO.actualizarEstado(id, "EN_PROCESO");
        tramiteDAO.agregarHistorial(id, "EN_PROCESO", "Se inició la atención.", usuarioId);
    }

    /** Pasa a LISTO tras validar que el documento se puede emitir con la información del sistema. */
    public void marcarListo(int id, String comentario, int usuarioId) {
        TramiteDTO t = abierto(id);
        if ("SOLICITADO".equals(t.getEstado())) {
            throw new NegocioException("Primero inicia la atención del trámite.");
        }
        if (!"EN_PROCESO".equals(t.getEstado())) {
            throw new NegocioException("El trámite ya está listo.");
        }
        documento(id); // lanza NegocioException si falta información (sin matrícula, no está en el tercio, etc.)
        tramiteDAO.actualizarEstado(id, "LISTO");
        tramiteDAO.agregarHistorial(id, "LISTO", esVacio(comentario) ? "Documento listo para entregar." : comentario.trim(), usuarioId);
    }

    public void rechazar(int id, String motivo, int usuarioId) {
        abierto(id);
        if (esVacio(motivo) || motivo.trim().length() < 5) {
            throw new NegocioException("Indica el motivo del rechazo (mínimo 5 caracteres).");
        }
        if (motivo.trim().length() > 250) {
            throw new NegocioException("El motivo no puede superar los 250 caracteres.");
        }
        tramiteDAO.actualizarEstado(id, "RECHAZADO");
        tramiteDAO.agregarHistorial(id, "RECHAZADO", motivo.trim(), usuarioId);
    }

    public void registrarPago(int id, int usuarioId) {
        TramiteDTO t = abierto(id);
        if (t.isGratuito()) {
            throw new NegocioException("Este trámite no tiene costo.");
        }
        if (t.isPagado()) {
            throw new NegocioException("El pago ya está registrado.");
        }
        tramiteDAO.registrarPago(id, LocalDate.now());
        tramiteDAO.agregarHistorial(id, t.getEstado(), "Pago registrado: S/ " + t.getCosto().setScale(2) + ".", usuarioId);
    }

    /** Entrega el documento. Para un traslado puede anular además la matrícula vigente del estudiante. */
    public void entregar(int id, boolean anularMatricula, int usuarioId) {
        TramiteDTO t = abierto(id);
        if (!"LISTO".equals(t.getEstado())) {
            throw new NegocioException("El trámite debe estar listo antes de entregarse.");
        }
        if (!t.isPagoCompleto()) {
            throw new NegocioException("Registra el pago (S/ " + t.getCosto().setScale(2) + ") antes de entregar.");
        }
        String comentario = "Documento entregado.";
        if (anularMatricula && "TRASLADO".equals(t.getTipo())) {
            for (MatriculaDTO m : matriculaDAO.listarPorEstudiante(t.getEstudianteId())) {
                if (m.getAño() == años.añoActual() && !m.isAnulada()) {
                    matriculas.anularMatricula(m.getId());
                    comentario += " Se anuló la matrícula " + m.getAño() + " por traslado.";
                }
            }
        }
        tramiteDAO.marcarEntregado(id);
        tramiteDAO.agregarHistorial(id, "ENTREGADO", comentario, usuarioId);
    }

    // ------------------------------------------------------------------ Documento imprimible
    public DocumentoTramiteDTO documento(int id) {
        TramiteDTO t = obtener(id);
        if ("RECHAZADO".equals(t.getEstado())) {
            throw new NegocioException("Un trámite rechazado no genera documento.");
        }
        Estudiante est = estudianteDAO.buscarPorId(t.getEstudianteId());
        List<MatriculaDTO> historial = matriculaDAO.listarPorEstudiante(t.getEstudianteId()).stream()
                .filter(m -> !m.isAnulada()).toList(); // más reciente primero
        DocumentoTramiteDTO d = new DocumentoTramiteDTO();
        d.setTramite(t);
        d.setEstudiante(est);
        d.setNotaMinima(configuracion.entero(ConfiguracionService.NOTA_MINIMA));
        d.setMatricula(historial.isEmpty() ? null : historial.get(0));
        d.setAñoReferencia(d.getMatricula() == null ? años.añoActual() : d.getMatricula().getAño());

        switch (t.getTipo()) {
            case "CONSTANCIA_ESTUDIOS", "MATRICULA" -> {
                if (d.getMatricula() == null) {
                    throw new NegocioException("El estudiante no tiene matrículas registradas.");
                }
            }
            case "TRASLADO" -> {
                if (esVacio(t.getDetalle())) {
                    throw new NegocioException("Indica la institución de destino en el detalle del trámite.");
                }
            }
            case "CERTIFICADO" -> {
                if (historial.isEmpty()) {
                    throw new NegocioException("El estudiante no tiene matrículas ni notas registradas.");
                }
                List<MatriculaDTO> cronologico = new ArrayList<>(historial);
                java.util.Collections.reverse(cronologico);
                for (MatriculaDTO m : cronologico) {
                    BoletaDTO b = notas.boleta(m.getId());
                    if (!b.getFilas().isEmpty()) {
                        d.getBoletas().add(b);
                    }
                }
                if (d.getBoletas().isEmpty()) {
                    throw new NegocioException("El estudiante aún no tiene notas registradas para certificar.");
                }
            }
            case "CONDUCTA" -> {
                String c = t.getDetalle() == null ? "" : t.getDetalle().trim().toUpperCase();
                if (!CONDUCTAS.contains(c)) {
                    throw new NegocioException("Indica el calificativo de conducta en el detalle: AD, A, B o C.");
                }
                if (d.getMatricula() == null) {
                    throw new NegocioException("El estudiante no tiene matrículas registradas.");
                }
                d.setConducta(c);
                d.setConductaTexto(switch (c) {
                    case "AD" -> "destacada";
                    case "A" -> "muy buena";
                    case "B" -> "buena";
                    default -> "regular";
                });
            }
            case "TERCIO" -> calcularTercio(d, historial);
            default -> { }
        }
        return d;
    }

    /** Cuadro de mérito del grado: puesto por promedio entre todos los matriculados del mismo grado y nivel. */
    private void calcularTercio(DocumentoTramiteDTO d, List<MatriculaDTO> historial) {
        Map<Integer, Double> promedios = null;
        MatriculaDTO base = null;
        for (MatriculaDTO m : historial) { // del año más reciente al más antiguo
            Map<Integer, Double> prom = matriculaDAO.promediosPorMatricula(m.getAño());
            if (prom.get(m.getId()) != null) {
                promedios = prom;
                base = m;
                break;
            }
        }
        if (base == null) {
            throw new NegocioException("El estudiante no tiene notas registradas para calcular el cuadro de mérito.");
        }
        double mio = promedios.get(base.getId());
        int total = 0;
        int mejores = 0;
        for (MatriculaDTO m : matriculaDAO.listarPorAño(base.getAño())) {
            Double p = promedios.get(m.getId());
            if (m.isAnulada() || p == null || !m.getNivel().equals(base.getNivel()) || m.getGrado() != base.getGrado()) {
                continue;
            }
            total++;
            if (p > mio + 1e-9) {
                mejores++;
            }
        }
        int limite = (int) Math.ceil(total / 3.0);
        d.setMatricula(base);
        d.setAñoReferencia(base.getAño());
        d.setPromedio(mio);
        d.setPuesto(mejores + 1);
        d.setTotal(total);
        d.setEnTercio(d.getPuesto() <= limite);
        if (!d.isEnTercio()) {
            throw new NegocioException("El estudiante no pertenece al tercio superior: puesto " + d.getPuesto()
                    + " de " + total + " en " + base.getGrado() + "° de " + base.getNivel() + " (" + base.getAño()
                    + "). Rechaza el trámite indicando el motivo.");
        }
    }
}
