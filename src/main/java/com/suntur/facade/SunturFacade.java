package com.suntur.facade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

import com.suntur.config.Modulo;
import com.suntur.dao.ActividadDAO;
import com.suntur.dao.AnioLectivoDAO;
import com.suntur.dao.AsignacionDAO;
import com.suntur.dao.GradoDAO;
import com.suntur.dao.DocenteSeccionDAO;
import com.suntur.dto.AsignacionDTO;
import com.suntur.dto.BloqueHorarioDTO;
import com.suntur.dto.CargaDocenteDTO;
import com.suntur.dto.CoberturaSeccionDTO;
import com.suntur.dto.SeccionAforoDTO;
import com.suntur.model.AnioLectivo;
import com.suntur.model.Grado;
import java.time.LocalTime;
import com.suntur.dao.PerfilDocenteDAO;
import com.suntur.dto.DocenteDTO;
import com.suntur.dto.FichaEstudianteDTO;
import com.suntur.dao.RolDAO;
import com.suntur.dto.EstudianteListaDTO;
import com.suntur.model.Rol;
import com.suntur.dao.AsistenciaDAO;
import com.suntur.dao.CursoDAO;
import com.suntur.dao.EstudianteDAO;
import com.suntur.dao.MatriculaDAO;
import com.suntur.dao.NotaDAO;
import com.suntur.dao.PagoDAO;
import com.suntur.dao.ReporteDAO;
import com.suntur.dao.SeccionDAO;
import com.suntur.dao.UsuarioDAO;
import com.suntur.dto.AsistenciaDTO;
import com.suntur.dto.BoletaDTO;
import com.suntur.dto.BoletaFilaDTO;
import com.suntur.dto.MatriculaDTO;
import com.suntur.dto.NotaDTO;
import com.suntur.dto.PagoDTO;
import com.suntur.dto.PromocionDTO;
import com.suntur.dto.PromedioSeccionDTO;
import com.suntur.dto.ResumenDTO;
import com.suntur.model.Actividad;
import com.suntur.model.Curso;
import com.suntur.model.Estudiante;
import com.suntur.model.Matricula;
import com.suntur.model.Seccion;
import com.suntur.model.Usuario;

/**
 * Patrón Facade: único punto de entrada de los controladores a la lógica de negocio.
 * Aquí viven las validaciones y reglas; los controladores no conocen los DAO.
 */
@Service
public class SunturFacade {

    private static final Pattern DNI = Pattern.compile("\\d{8}");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEFONO = Pattern.compile("\\d{7,15}");

    private final UsuarioDAO usuarioDAO;
    private final EstudianteDAO estudianteDAO;
    private final SeccionDAO seccionDAO;
    private final CursoDAO cursoDAO;
    private final MatriculaDAO matriculaDAO;
    private final NotaDAO notaDAO;
    private final AsistenciaDAO asistenciaDAO;
    private final ActividadDAO actividadDAO;
    private final PagoDAO pagoDAO;
    private final ReporteDAO reporteDAO;
    private final RolDAO rolDAO;
    private final DocenteSeccionDAO docenteSeccionDAO;
    private final PerfilDocenteDAO perfilDocenteDAO;
    private final AnioLectivoDAO anioLectivoDAO;
    private final GradoDAO gradoDAO;
    private final AsignacionDAO asignacionDAO;
    private final int cargaMaxima;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String anioConfigurado;

    public SunturFacade(UsuarioDAO usuarioDAO, EstudianteDAO estudianteDAO, SeccionDAO seccionDAO,
                        CursoDAO cursoDAO, MatriculaDAO matriculaDAO, NotaDAO notaDAO,
                        AsistenciaDAO asistenciaDAO, ActividadDAO actividadDAO, PagoDAO pagoDAO,
                        ReporteDAO reporteDAO, RolDAO rolDAO,
                        DocenteSeccionDAO docenteSeccionDAO, PerfilDocenteDAO perfilDocenteDAO,
                        AnioLectivoDAO anioLectivoDAO, GradoDAO gradoDAO, AsignacionDAO asignacionDAO,
                        @Value("${suntur.carga-maxima-horas:30}") int cargaMaxima,
                        @Value("${suntur.anio:}") String anioConfigurado) {
        this.anioLectivoDAO = anioLectivoDAO;
        this.gradoDAO = gradoDAO;
        this.asignacionDAO = asignacionDAO;
        this.cargaMaxima = cargaMaxima;
        this.perfilDocenteDAO = perfilDocenteDAO;
        this.rolDAO = rolDAO;
        this.docenteSeccionDAO = docenteSeccionDAO;
        this.usuarioDAO = usuarioDAO;
        this.estudianteDAO = estudianteDAO;
        this.seccionDAO = seccionDAO;
        this.cursoDAO = cursoDAO;
        this.matriculaDAO = matriculaDAO;
        this.notaDAO = notaDAO;
        this.asistenciaDAO = asistenciaDAO;
        this.actividadDAO = actividadDAO;
        this.pagoDAO = pagoDAO;
        this.reporteDAO = reporteDAO;
        this.anioConfigurado = anioConfigurado;
    }

    // ------------------------------------------------------------------ Año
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

    // ------------------------------------------------------------------ Usuarios
    public Usuario autenticar(String correo, String password) {
        if (esVacio(correo) || esVacio(password)) {
            throw new NegocioException("Ingresa tu correo y contraseña.");
        }
        Usuario u = usuarioDAO.buscarPorCorreo(correo.trim().toLowerCase());
        if (u == null || !u.isActivo() || !encoder.matches(password, u.getPassword())) {
            throw new NegocioException("Correo o contraseña incorrectos.");
        }
        return u;
    }

    /** Registro público: crea siempre un usuario con rol DOCENTE. */
    public void registrarUsuario(String nombres, String apellidos, String correo, String password, String confirmar) {
        if (esVacio(nombres) || esVacio(apellidos) || esVacio(correo) || esVacio(password)) {
            throw new NegocioException("Completa todos los campos.");
        }
        if (!CORREO.matcher(correo.trim()).matches()) {
            throw new NegocioException("El correo no tiene un formato válido.");
        }
        if (password.length() < 8) {
            throw new NegocioException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (!password.equals(confirmar)) {
            throw new NegocioException("Las contraseñas no coinciden.");
        }
        String mail = correo.trim().toLowerCase();
        if (usuarioDAO.buscarPorCorreo(mail) != null) {
            throw new NegocioException("Ya existe un usuario con ese correo.");
        }
        Usuario u = new Usuario();
        u.setNombres(nombres.trim());
        u.setApellidos(apellidos.trim());
        u.setCorreo(mail);
        u.setPassword(encoder.encode(password));
        u.setRol("DOCENTE");
        u.setActivo(true);
        usuarioDAO.registrar(u);
    }

    // ------------------------------------------------------------------ Estudiantes
    public List<Estudiante> listarEstudiantes(String texto) {
        return estudianteDAO.buscar(texto);
    }

    public Estudiante obtenerEstudiante(int id) {
        Estudiante e = estudianteDAO.buscarPorId(id);
        if (e == null) {
            throw new NegocioException("El estudiante no existe.");
        }
        return e;
    }

    public void guardarEstudiante(Estudiante e) {
        if (e.getDni() == null || !DNI.matcher(e.getDni().trim()).matches()) {
            throw new NegocioException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (esVacio(e.getNombres()) || esVacio(e.getApellidos())) {
            throw new NegocioException("Nombres y apellidos son obligatorios.");
        }
        if (e.getFechaNacimiento() == null || !e.getFechaNacimiento().isBefore(LocalDate.now())) {
            throw new NegocioException("Ingresa una fecha de nacimiento válida (anterior a hoy).");
        }
        if (!esVacio(e.getTelefonoApoderado()) && !TELEFONO.matcher(e.getTelefonoApoderado().trim()).matches()) {
            throw new NegocioException("El teléfono del apoderado solo debe tener dígitos (7 a 15).");
        }
        e.setDni(e.getDni().trim());
        e.setNombres(e.getNombres().trim());
        e.setApellidos(e.getApellidos().trim());
        if (estudianteDAO.existeDni(e.getDni(), e.getId())) {
            throw new NegocioException("Ya existe un estudiante con el DNI " + e.getDni() + ".");
        }
        estudianteDAO.guardar(e);
    }

    public void eliminarEstudiante(int id) {
        estudianteDAO.desactivar(id);
    }

    // ------------------------------------------------------------------ Matrículas
    public List<Seccion> listarSecciones() {
        return seccionDAO.listar();
    }

    public List<MatriculaDTO> listarMatriculas(int anio) {
        return matriculaDAO.listarPorAnio(anio);
    }

    /** Matrícula con todos los requisitos entregados (compatibilidad): queda ACTIVA. */
    public void matricular(int estudianteId, int seccionId, int anio) {
        matricular(estudianteId, seccionId, anio, true, true, true, null);
    }

    /**
     * Registra la matrícula con su checklist de expediente. Con los tres requisitos queda ACTIVA;
     * si falta alguno queda EN REVISIÓN para que secretaría reclame los papeles al apoderado.
     */
    public int matricular(int estudianteId, int seccionId, int anio, boolean docDni, boolean docPartida,
                          boolean docCertificado, String observacion) {
        Estudiante est = estudianteDAO.buscarPorId(estudianteId);
        if (est == null) {
            throw new NegocioException("Selecciona un estudiante válido.");
        }
        if ("INACTIVO".equals(est.getEstado())) {
            throw new NegocioException("El estudiante está inactivo; reactívalo antes de matricularlo.");
        }
        if (seccionDAO.buscarPorId(seccionId) == null) {
            throw new NegocioException("Selecciona una sección válida.");
        }
        if (matriculaDAO.existeActiva(estudianteId, anio)) {
            throw new NegocioException("El estudiante ya tiene una matrícula vigente en " + anio + ".");
        }
        AnioLectivo lectivo = anioLectivoDAO.buscar(anio);
        if (lectivo != null && !lectivo.isAbierto()) {
            throw new NegocioException("El año lectivo " + anio + " está cerrado y no admite matrículas.");
        }
        exigirVacante(seccionId, anio);
        Matricula m = new Matricula();
        m.setEstudianteId(estudianteId);
        m.setSeccionId(seccionId);
        m.setAnio(anio);
        m.setFecha(LocalDate.now());
        m.setDocDni(docDni);
        m.setDocPartida(docPartida);
        m.setDocCertificado(docCertificado);
        m.setObservacion(limpiarObservacion(observacion));
        m.setEstado(docDni && docPartida && docCertificado ? Matricula.ACTIVA : Matricula.EN_REVISION);
        return matriculaDAO.registrar(m);
    }

    /** Valida con SeccionAforoDTO que la sección tenga vacantes en el año. */
    private void exigirVacante(int seccionId, int anio) {
        SeccionAforoDTO aforo = seccionDAO.buscarConAforo(seccionId, anio);
        if (aforo != null && aforo.isLlena()) {
            throw new NegocioException("La sección " + aforo.getEtiqueta() + " no tiene vacantes (aforo de "
                    + aforo.getVacantes() + "). Elige otra sección o amplía el aforo en Estructura académica.");
        }
    }

    private static String limpiarObservacion(String obs) {
        if (obs == null || obs.isBlank()) {
            return null;
        }
        String t = obs.trim();
        if (t.length() > 250) {
            throw new NegocioException("La observación no puede superar los 250 caracteres.");
        }
        return t;
    }

    public MatriculaDTO obtenerMatricula(int id) {
        MatriculaDTO m = matriculaDAO.buscarDTO(id);
        if (m == null) {
            throw new NegocioException("La matrícula solicitada no existe.");
        }
        return m;
    }

    public void anularMatricula(int id) {
        obtenerMatricula(id);
        matriculaDAO.anular(id);
    }

    /** Actualiza el checklist del expediente y el estado (ACTIVA / EN_REVISION / OBSERVADA). */
    public void actualizarExpediente(int id, boolean docDni, boolean docPartida, boolean docCertificado,
                                     String observacion, String estado) {
        MatriculaDTO m = obtenerMatricula(id);
        if (m.isAnulada()) {
            throw new NegocioException("Una matrícula anulada no admite cambios en el expediente.");
        }
        if (!List.of(Matricula.ACTIVA, Matricula.EN_REVISION, Matricula.OBSERVADA).contains(estado)) {
            throw new NegocioException("Elige un estado válido para la matrícula.");
        }
        String obs = limpiarObservacion(observacion);
        boolean completo = docDni && docPartida && docCertificado;
        if (Matricula.ACTIVA.equals(estado) && !completo) {
            throw new NegocioException("No se puede activar la matrícula con requisitos pendientes. "
                    + "Marca todos los documentos o déjala En revisión / Observada.");
        }
        if (Matricula.OBSERVADA.equals(estado) && obs == null) {
            throw new NegocioException("Indica en la observación qué se debe subsanar.");
        }
        matriculaDAO.actualizarExpediente(id, docDni, docPartida, docCertificado, obs, estado);
    }

    /** Constancia oficial: solo para matrículas ACTIVAS (expediente completo). */
    public MatriculaDTO constanciaMatricula(int id) {
        MatriculaDTO m = obtenerMatricula(id);
        if (!Matricula.ACTIVA.equals(m.getEstado())) {
            throw new NegocioException("La constancia solo se emite para matrículas Activas. Estado actual: "
                    + m.getEstadoEtiqueta() + (m.isExpedienteCompleto() ? "." : "; faltan: " + m.getFaltantes() + "."));
        }
        return m;
    }

    // ----------------------------------------------------- Traslado interno (cambio de sección)
    /** Secciones del mismo nivel y grado (distintas a la actual) con su aforo del año de la matrícula. */
    public List<SeccionAforoDTO> seccionesParaTraslado(MatriculaDTO m) {
        return seccionDAO.listarConAforo(m.getAnio()).stream()
                .filter(s -> s.getNivel().equals(m.getNivel()) && s.getGrado() == m.getGrado() && s.getId() != m.getSeccionId())
                .toList();
    }

    public void cambiarSeccion(int matriculaId, int nuevaSeccionId) {
        MatriculaDTO m = obtenerMatricula(matriculaId);
        if (m.isAnulada()) {
            throw new NegocioException("No se puede trasladar una matrícula anulada.");
        }
        exigirAnioAbierto(m.getAnio());
        if (nuevaSeccionId == m.getSeccionId()) {
            throw new NegocioException("El alumno ya está en esa sección.");
        }
        Seccion destino = seccionDAO.buscarPorId(nuevaSeccionId);
        if (destino == null) {
            throw new NegocioException("Selecciona una sección válida.");
        }
        if (!destino.getNivel().equals(m.getNivel()) || destino.getGrado() != m.getGrado()) {
            throw new NegocioException("El traslado interno solo es entre secciones del mismo grado ("
                    + m.getNivel() + " " + m.getGrado() + "°). Para cambiar de grado use la promoción.");
        }
        exigirVacante(nuevaSeccionId, m.getAnio());
        matriculaDAO.cambiarSeccion(matriculaId, nuevaSeccionId);
    }

    // ----------------------------------------------------- Promoción / ratificación masiva
    private static final double NOTA_APROBATORIA = 11.0;

    /**
     * Vista previa de la promoción de un año a otro. Aprobado = promedio de notas >= 11. Los aprobados pasan al
     * grado siguiente (Primaria 6° a Secundaria 1°; Secundaria 5° egresa); los desaprobados repiten el grado
     * si se pide ratificar. La sección destino respeta la letra de origen y el aforo (SeccionAforoDTO).
     */
    public List<PromocionDTO> previsualizarPromocion(int origen, int destino, boolean ratificar) {
        if (origen == destino) {
            throw new NegocioException("El año de origen y el de destino deben ser distintos.");
        }
        obtenerAnio(origen);
        if (!obtenerAnio(destino).isAbierto()) {
            throw new NegocioException("El año lectivo " + destino + " está cerrado; reábrelo para matricular.");
        }
        Map<Integer, Double> promedios = matriculaDAO.promediosPorMatricula(origen);
        List<SeccionAforoDTO> secciones = seccionDAO.listarConAforo(destino);
        Map<Integer, Integer> ocupadas = new java.util.HashMap<>();
        secciones.forEach(s -> ocupadas.put(s.getId(), s.getMatriculados()));

        List<PromocionDTO> filas = new ArrayList<>();
        List<MatriculaDTO> delOrigen = matriculaDAO.listarPorAnio(origen).stream()
                .filter(m -> !m.isAnulada())
                .sorted(java.util.Comparator.comparing(MatriculaDTO::getNivel).thenComparingInt(MatriculaDTO::getGrado)
                        .thenComparing(MatriculaDTO::getSeccionNombre).thenComparing(MatriculaDTO::getEstudiante))
                .toList();
        for (MatriculaDTO m : delOrigen) {
            PromocionDTO f = new PromocionDTO();
            f.setMatriculaId(m.getId());
            f.setEstudianteId(m.getEstudianteId());
            f.setDni(m.getDni());
            f.setEstudiante(m.getEstudiante());
            f.setSeccionOrigen(m.getSeccion());
            Double prom = promedios.get(m.getId());
            f.setPromedio(prom);
            filas.add(f);
            if (matriculaDAO.existeActiva(m.getEstudianteId(), destino)) {
                f.setAccion(PromocionDTO.YA_MATRICULADO);
                continue;
            }
            if (prom == null) {
                f.setAccion(PromocionDTO.SIN_NOTAS);
                continue;
            }
            String nivel = m.getNivel();
            int grado = m.getGrado();
            String accion;
            if (prom >= NOTA_APROBATORIA) {
                if (gradoDAO.existe(nivel, grado + 1)) {
                    grado++;
                } else if ("Primaria".equals(nivel) && gradoDAO.existe("Secundaria", 1)) {
                    nivel = "Secundaria";
                    grado = 1;
                } else {
                    f.setAccion(PromocionDTO.EGRESA);
                    continue;
                }
                accion = PromocionDTO.PROMUEVE;
            } else if (ratificar) {
                accion = PromocionDTO.RATIFICA;
            } else {
                f.setAccion(PromocionDTO.DESAPROBADO);
                continue;
            }
            SeccionAforoDTO elegida = elegirSeccion(secciones, ocupadas, nivel, grado, m.getSeccionNombre());
            if (elegida == null) {
                f.setAccion(PromocionDTO.SIN_VACANTE);
                continue;
            }
            ocupadas.merge(elegida.getId(), 1, Integer::sum);
            f.setAccion(accion);
            f.setSeccionDestinoId(elegida.getId());
            f.setSeccionDestino(elegida.getEtiqueta());
        }
        return filas;
    }

    /** Misma letra si hay vacante; si no, la sección del grado con más vacantes libres. */
    private static SeccionAforoDTO elegirSeccion(List<SeccionAforoDTO> secciones, Map<Integer, Integer> ocupadas,
                                                 String nivel, int grado, String letra) {
        SeccionAforoDTO mejor = null;
        int libresMejor = 0;
        for (SeccionAforoDTO s : secciones) {
            if (!s.getNivel().equals(nivel) || s.getGrado() != grado) {
                continue;
            }
            int libres = s.getVacantes() - ocupadas.getOrDefault(s.getId(), 0);
            if (libres <= 0) {
                continue;
            }
            if (s.getNombre().equalsIgnoreCase(letra)) {
                return s;
            }
            if (libres > libresMejor) {
                mejor = s;
                libresMejor = libres;
            }
        }
        return mejor;
    }

    /** Ejecuta la promoción: crea las matrículas del año destino. Devuelve {promovidos, ratificados, omitidos}. */
    public int[] ejecutarPromocion(int origen, int destino, boolean ratificar) {
        List<PromocionDTO> filas = previsualizarPromocion(origen, destino, ratificar);
        Map<Integer, MatriculaDTO> previas = new java.util.HashMap<>();
        matriculaDAO.listarPorAnio(origen).forEach(m -> previas.put(m.getId(), m));
        int promovidos = 0, ratificados = 0, omitidos = 0;
        for (PromocionDTO f : filas) {
            if (!f.isEjecutable()) {
                omitidos++;
                continue;
            }
            MatriculaDTO previa = previas.get(f.getMatriculaId());
            try {
                // Los documentos ya están en el expediente del alumno: se heredan y la matrícula nace ACTIVA o EN_REVISION.
                matricular(f.getEstudianteId(), f.getSeccionDestinoId(), destino, previa.isDocDni(),
                        previa.isDocPartida(), previa.isDocCertificado(),
                        PromocionDTO.RATIFICA.equals(f.getAccion()) ? "Ratificación de matrícula (repite grado)." : null);
            } catch (NegocioException e) {
                omitidos++;
                continue;
            }
            if (PromocionDTO.PROMUEVE.equals(f.getAccion())) {
                promovidos++;
            } else {
                ratificados++;
            }
        }
        return new int[] { promovidos, ratificados, omitidos };
    }

    // ------------------------------------------------------------------ Notas
    public List<Curso> listarCursos() {
        return cursoDAO.listar();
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

    // ------------------------------------------------------------------ Asistencia
    public List<AsistenciaDTO> listarAsistencia(int seccionId, LocalDate fecha, int anio) {
        return asistenciaDAO.listarPorSeccion(seccionId, anio, fecha);
    }

    /** @return cantidad de asistencias guardadas (se ignoran los alumnos sin estado marcado) */
    public int guardarAsistencia(Map<Integer, String> estadoPorMatricula, LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new NegocioException("La fecha de asistencia no puede ser futura.");
        }
        int n = 0;
        for (Map.Entry<Integer, String> en : estadoPorMatricula.entrySet()) {
            String estado = en.getValue() == null ? "" : en.getValue().trim().toUpperCase();
            if (estado.isEmpty()) {
                continue;
            }
            if (!estado.equals("P") && !estado.equals("T") && !estado.equals("F")) {
                throw new NegocioException("Estado de asistencia no válido.");
            }
            asistenciaDAO.guardar(en.getKey(), fecha, estado);
            n++;
        }
        return n;
    }

    // ------------------------------------------------------------------ Actividades y pagos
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
        a.setMonto(valor.setScale(2, java.math.RoundingMode.HALF_UP));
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

    // ------------------------------------------------------------------ Reportes
    public ResumenDTO resumen(int anio) {
        return reporteDAO.resumen(anio, LocalDate.now());
    }

    public List<PromedioSeccionDTO> promediosPorSeccion(int anio) {
        return reporteDAO.promediosPorSeccion(anio);
    }

    private static boolean esVacio(String s) {
        return s == null || s.isBlank();
    }

    // ------------------------------------------------------------------ Estudiantes con filtros
    public List<EstudianteListaDTO> buscarEstudiantes(String texto, String estado, int anio, Integer seccionId,
                                                      Integer cursoId, Set<Integer> permitidas) {
        return estudianteDAO.listarFiltrado(texto, estado, anio, seccionId, cursoId, permitidas);
    }

    public boolean estudianteEnSecciones(int estudianteId, Set<Integer> permitidas) {
        return estudianteDAO.listarFiltrado("", "TODOS", anioActual(), null, null, permitidas).stream()
                .anyMatch(e -> e.getId() == estudianteId);
    }

    public boolean matriculaEnSecciones(int matriculaId, Set<Integer> permitidas) {
        Integer seccion = matriculaDAO.seccionDe(matriculaId);
        return seccion != null && permitidas.contains(seccion);
    }

    /** Secciones visibles para el usuario; si permitidas es null devuelve todas. */
    public List<Seccion> listarSeccionesPara(Set<Integer> permitidas) {
        List<Seccion> todas = seccionDAO.listar();
        return permitidas == null ? todas : todas.stream().filter(s -> permitidas.contains(s.getId())).toList();
    }

    // ------------------------------------------------------------------ Seguridad y permisos
    /** Usuario activo recargado desde la base (sin hash), o null si no existe o está inactivo. */
    public Usuario usuarioVigente(int id) {
        Usuario u = usuarioDAO.buscarPorId(id);
        if (u == null || !u.isActivo()) {
            return null;
        }
        u.setPassword(null);
        return u;
    }

    public Usuario usuarioPorId(int id) {
        Usuario u = usuarioDAO.buscarPorId(id);
        if (u != null) {
            u.setPassword(null);
        }
        return u;
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = usuarioDAO.listar();
        lista.forEach(u -> u.setPassword(null));
        return lista;
    }

    public Map<String, String> permisosDe(String rol) {
        if ("ADMIN".equals(rol)) {
            // El administrador siempre tiene acceso total, aunque se agreguen módulos nuevos.
            Map<String, String> todo = new LinkedHashMap<>();
            for (Modulo m : Modulo.values()) {
                todo.put(m.name(), "EDICION");
            }
            return todo;
        }
        return rolDAO.permisos(rol);
    }

    public boolean alcanceTotal(String rol) {
        Rol r = rolDAO.buscar(rol);
        return r != null && r.isTotalSecciones();
    }

    /** null = el rol ve todas las secciones; si no, las secciones asignadas al usuario. */
    public Set<Integer> alcanceSecciones(Usuario u) {
        return alcanceTotal(u.getRol()) ? null : docenteSeccionDAO.seccionesDe(u.getId());
    }

    public Set<Integer> seccionesDeUsuario(int usuarioId) {
        return docenteSeccionDAO.seccionesDe(usuarioId);
    }

    public List<Rol> listarRoles() {
        return rolDAO.listar();
    }

    public Rol buscarRol(String codigo) {
        return rolDAO.buscar(codigo);
    }

    /**
     * Crea o actualiza un usuario. clave y confirmar solo son obligatorios al crear;
     * al editar, una clave vacía conserva la actual.
     */
    public void guardarUsuario(Usuario u, String clave, String confirmar, Set<Integer> secciones, int idSesion) {
        if (esVacio(u.getNombres()) || esVacio(u.getApellidos()) || esVacio(u.getCorreo()) || esVacio(u.getRol())) {
            throw new NegocioException("Completa los datos obligatorios.");
        }
        if (!CORREO.matcher(u.getCorreo().trim()).matches()) {
            throw new NegocioException("El correo no tiene un formato válido.");
        }
        String mail = u.getCorreo().trim().toLowerCase();
        Usuario otro = usuarioDAO.buscarPorCorreo(mail);
        if (otro != null && otro.getId() != u.getId()) {
            throw new NegocioException("Ya existe un usuario con ese correo.");
        }
        Rol rol = rolDAO.buscar(u.getRol());
        if (rol == null) {
            throw new NegocioException("El rol seleccionado no existe.");
        }
        boolean nuevo = u.getId() == 0;
        boolean cambiarClave = !esVacio(clave);
        if (nuevo || cambiarClave) {
            if (clave == null || clave.length() < 8) {
                throw new NegocioException("La contraseña debe tener al menos 8 caracteres.");
            }
            if (!clave.equals(confirmar)) {
                throw new NegocioException("Las contraseñas no coinciden.");
            }
        }
        Usuario previo = nuevo ? null : usuarioDAO.buscarPorId(u.getId());
        if (!nuevo && previo == null) {
            throw new NegocioException("El usuario no existe.");
        }
        if (!nuevo && u.getId() == idSesion && (!u.isActivo() || !previo.getRol().equals(u.getRol()))) {
            throw new NegocioException("No puedes desactivarte ni cambiar tu propio rol.");
        }
        boolean eraAdminActivo = previo != null && previo.isActivo() && alcanceTotal(previo.getRol());
        boolean seraAdminActivo = u.isActivo() && rol.isTotalSecciones();
        if (eraAdminActivo && !seraAdminActivo && usuarioDAO.contarAdminsActivos() <= 1) {
            throw new NegocioException("Debe quedar al menos un administrador activo.");
        }

        u.setNombres(u.getNombres().trim());
        u.setApellidos(u.getApellidos().trim());
        u.setCorreo(mail);
        String hash = (nuevo || cambiarClave) ? encoder.encode(clave) : null;
        if (nuevo) {
            u.setPassword(hash);
            u.setId(usuarioDAO.registrar(u));
        } else {
            usuarioDAO.actualizar(u, hash);
        }
        docenteSeccionDAO.reemplazar(u.getId(), rol.isTotalSecciones() || secciones == null
                ? new HashSet<>() : secciones);
    }

    /** Crea o actualiza un rol y sus permisos. El rol ADMIN siempre conserva acceso total. */
    public void guardarRol(Rol r, boolean nuevo, Map<String, String> permisos) {
        if (esVacio(r.getNombre())) {
            throw new NegocioException("El nombre del rol es obligatorio.");
        }
        if (nuevo) {
            if (r.getCodigo() == null || !r.getCodigo().matches("[A-Z][A-Z_]{2,29}")) {
                throw new NegocioException("El código debe tener de 3 a 30 letras mayúsculas o guion bajo.");
            }
            if (rolDAO.buscar(r.getCodigo()) != null) {
                throw new NegocioException("Ya existe un rol con ese código.");
            }
        }
        if (permisos.isEmpty() && !"ADMIN".equals(r.getCodigo())) {
            throw new NegocioException("Asigne al menos un módulo al rol; de lo contrario sus usuarios no podrán usar el sistema.");
        }
        Map<String, String> finales = new java.util.LinkedHashMap<>(permisos);
        if ("ADMIN".equals(r.getCodigo())) {
            r.setTotalSecciones(true);
            finales.clear();
            for (Modulo m : Modulo.values()) {
                finales.put(m.name(), "EDICION");
            }
        }
        r.setNombre(r.getNombre().trim());
        rolDAO.guardar(r, nuevo);
        rolDAO.reemplazarPermisos(r.getCodigo(), finales);
    }

    // ------------------------------------------------------------------ Ficha del estudiante
    public FichaEstudianteDTO fichaEstudiante(int id) {
        Estudiante e = obtenerEstudiante(id);
        FichaEstudianteDTO f = new FichaEstudianteDTO();
        f.setEstudiante(e);
        if (e.getFechaNacimiento() != null) {
            f.setEdad(java.time.Period.between(e.getFechaNacimiento(), LocalDate.now()).getYears());
        }
        f.setMatriculas(matriculaDAO.listarPorEstudiante(id));
        int[] asistencia = asistenciaDAO.resumenAnual(id, anioActual());
        f.setPresentes(asistencia[0]);
        f.setTardanzas(asistencia[1]);
        f.setFaltas(asistencia[2]);
        List<PagoDTO> pagos = pagoDAO.listarPorEstudiante(id);
        f.setPagos(pagos);
        f.setPendiente(pagos.stream().filter(p -> "PENDIENTE".equals(p.getEstado()))
                .map(PagoDTO::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add));
        return f;
    }

    public void reactivarEstudiante(int id) {
        obtenerEstudiante(id);
        estudianteDAO.reactivar(id);
    }

    // ------------------------------------------------------------------ Docentes
    public List<DocenteDTO> listarDocentes(String texto, String estado) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return perfilDocenteDAO.listar().stream()
                .filter(d -> estado == null || estado.isBlank() || ("ACTIVO".equals(estado) == d.isActivo()))
                .filter(d -> t.isEmpty() || contiene(d.getNombreCompleto(), t) || contiene(d.getCorreo(), t)
                        || contiene(d.getDni(), t) || contiene(d.getEspecialidad(), t))
                .toList();
    }

    private static boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    public DocenteDTO obtenerDocente(int usuarioId) {
        DocenteDTO d = perfilDocenteDAO.buscar(usuarioId);
        if (d == null) {
            throw new NegocioException("El docente no existe.");
        }
        return d;
    }

    /** Guarda el perfil central del docente y, si su rol no ve todas las secciones, sus secciones asignadas. */
    public void guardarPerfilDocente(int usuarioId, String dni, String telefono, String especialidad,
                                     LocalDate fechaIngreso, String direccion, Set<Integer> secciones) {
        DocenteDTO d = obtenerDocente(usuarioId);
        String dniLimpio = esVacio(dni) ? null : dni.trim();
        if (dniLimpio != null && !DNI.matcher(dniLimpio).matches()) {
            throw new NegocioException("El DNI debe tener 8 dígitos.");
        }
        if (dniLimpio != null && perfilDocenteDAO.existeDni(dniLimpio, usuarioId)) {
            throw new NegocioException("Ya existe otro docente con ese DNI.");
        }
        String tel = esVacio(telefono) ? null : telefono.trim();
        if (tel != null && !TELEFONO.matcher(tel).matches()) {
            throw new NegocioException("El teléfono solo debe tener números (de 7 a 15 dígitos).");
        }
        if (fechaIngreso != null && fechaIngreso.isAfter(LocalDate.now())) {
            throw new NegocioException("La fecha de ingreso no puede ser futura.");
        }
        perfilDocenteDAO.guardar(usuarioId, dniLimpio, tel, esVacio(especialidad) ? null : especialidad.trim(),
                fechaIngreso, esVacio(direccion) ? null : direccion.trim());
        if (!alcanceTotal(d.getRol())) {
            docenteSeccionDAO.reemplazar(usuarioId, secciones == null ? new HashSet<>() : secciones);
        }
    }

    // ================================================================== Estructura académica (Fase 1)
    private static final java.util.List<String> NIVELES = java.util.List.of("Primaria", "Secundaria");
    private static final int PERIODO_MINUTOS = 45;
    private static final LocalTime JORNADA_INICIO = LocalTime.of(7, 0);
    private static final LocalTime JORNADA_FIN = LocalTime.of(17, 0);

    public int cargaMaximaHoras() {
        return cargaMaxima;
    }

    // ---------------------------------------------------------------- Años lectivos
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
    private void exigirAnioAbierto(int anio) {
        AnioLectivo a = anioLectivoDAO.buscar(anio);
        if (a != null && !a.isAbierto()) {
            throw new NegocioException("El año lectivo " + anio + " está cerrado.");
        }
    }

    // ---------------------------------------------------------------- Grados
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

    // ---------------------------------------------------------------- Secciones y aforo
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
        int ocupadas = seccionDAO.contarMatriculasActivas(id, anioActual());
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

    // ---------------------------------------------------------------- Cursos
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

    // ---------------------------------------------------------------- Asignación de docentes
    public List<Usuario> listarDocentesAsignables() {
        return usuarioDAO.listarAsignables();
    }

    public List<AsignacionDTO> listarAsignaciones(int anio) {
        return asignacionDAO.listarPorAnio(anio);
    }

    /**
     * Avance de asignación por sección del nivel (y grado, si se indica): cuántos cursos del catálogo
     * tienen docente y cuántas asignaciones aún no tienen franjas horarias.
     */
    public List<CoberturaSeccionDTO> coberturaSecciones(int anio, String nivel, Integer grado,
                                                        List<AsignacionDTO> asignaciones) {
        int totalCursos = cursoDAO.listar().size();
        Map<Integer, int[]> conteo = new java.util.HashMap<>();
        for (AsignacionDTO a : asignaciones) {
            int[] c = conteo.computeIfAbsent(a.getSeccionId(), k -> new int[2]);
            c[0]++;
            if (a.getBloques() == 0) {
                c[1]++;
            }
        }
        return seccionDAO.listarConAforo(anio).stream()
                .filter(s -> s.getNivel().equals(nivel) && (grado == null || s.getGrado() == grado))
                .map(s -> {
                    int[] c = conteo.getOrDefault(s.getId(), new int[2]);
                    return new CoberturaSeccionDTO(s, totalCursos, c[0], c[1]);
                })
                .toList();
    }

    /** Horas semanales por docente (todas las secciones) del año, incluidos los docentes sin carga. */
    public List<CargaDocenteDTO> cargasDocentes(int anio) {
        Map<Integer, Integer> horas = new java.util.HashMap<>();
        for (AsignacionDTO a : asignacionDAO.listarPorAnio(anio)) {
            horas.merge(a.getUsuarioId(), a.getHorasSemanales(), Integer::sum);
        }
        return usuarioDAO.listarAsignables().stream()
                .map(u -> new CargaDocenteDTO(u.getId(), u.getApellidos() + ", " + u.getNombres(),
                        horas.getOrDefault(u.getId(), 0), cargaMaxima))
                .toList();
    }

    /**
     * Guarda la matriz de asignaciones de las secciones mostradas. Valida antes de tocar la base:
     * docente asignable, horas 1-20, carga máxima semanal y cruces de horario ya registrados.
     * La escritura (crear/actualizar/eliminar + acceso a la sección) es una única transacción.
     *
     * @return cantidad de cambios aplicados
     */
    public int guardarMatrizAsignacion(int anio, java.util.Collection<Integer> seccionIds, List<AsignacionDTO> deseadas) {
        exigirAnioAbierto(anio);
        Set<Integer> docentesValidos = new HashSet<>();
        Map<Integer, String> nombres = new java.util.HashMap<>();
        for (Usuario u : usuarioDAO.listarAsignables()) {
            docentesValidos.add(u.getId());
            nombres.put(u.getId(), u.getApellidos() + ", " + u.getNombres());
        }
        Set<Integer> secciones = new HashSet<>(seccionIds);
        for (AsignacionDTO d : deseadas) {
            if (!secciones.contains(d.getSeccionId()) || cursoDAO.buscarPorId(d.getCursoId()) == null) {
                throw new NegocioException("La matriz contiene una sección o curso no válido.");
            }
            if (!docentesValidos.contains(d.getUsuarioId())) {
                throw new NegocioException("Uno de los docentes elegidos no está activo o no puede dictar clases.");
            }
            if (d.getHorasSemanales() < 1 || d.getHorasSemanales() > 20) {
                throw new NegocioException("Las horas semanales de cada curso deben estar entre 1 y 20.");
            }
        }
        // Estado resultante = asignaciones de otras secciones + las deseadas.
        List<AsignacionDTO> resultado = new ArrayList<>();
        for (AsignacionDTO a : asignacionDAO.listarPorAnio(anio)) {
            if (!secciones.contains(a.getSeccionId())) {
                resultado.add(a);
            }
        }
        resultado.addAll(deseadas);
        validarEstado(anio, resultado, nombres);
        return asignacionDAO.aplicarMatriz(anio, secciones, deseadas);
    }

    /** Copia las asignaciones (y franjas) de un año al siguiente, validando carga y cruces del resultado. */
    public int copiarAsignaciones(int origen, int destino) {
        if (origen == destino) {
            throw new NegocioException("Elige un año de origen distinto al de destino.");
        }
        obtenerAnio(origen);
        obtenerAnio(destino);
        exigirAnioAbierto(destino);
        return asignacionDAO.copiarAnio(origen, destino);
    }

    /** Valida carga máxima por docente y cruces entre las franjas ya registradas. */
    private void validarEstado(int anio, List<AsignacionDTO> asignaciones, Map<Integer, String> nombres) {
        Map<Integer, Integer> horas = new java.util.HashMap<>();
        Map<Integer, Integer> docentePorAsignacion = new java.util.HashMap<>();
        for (AsignacionDTO a : asignaciones) {
            horas.merge(a.getUsuarioId(), a.getHorasSemanales(), Integer::sum);
            if (a.getId() != 0) {
                docentePorAsignacion.put(a.getId(), a.getUsuarioId());
            }
        }
        for (Map.Entry<Integer, Integer> e : horas.entrySet()) {
            if (e.getValue() > cargaMaxima) {
                String nombre = nombres.getOrDefault(e.getKey(), "Docente " + e.getKey());
                throw new NegocioException("Carga máxima excedida: " + nombre + " quedaría con " + e.getValue()
                        + " h semanales (máximo " + cargaMaxima + " h).");
            }
        }
        // Cruces: las franjas guardadas siguen a la asignación aunque cambie el docente.
        List<BloqueHorarioDTO> bloques = new ArrayList<>();
        for (BloqueHorarioDTO b : asignacionDAO.bloquesPorAnio(anio)) {
            Integer docente = docentePorAsignacion.get(b.getAsignacionId());
            if (docente != null) {
                b.setUsuarioId(docente);
                bloques.add(b);
            }
        }
        for (int i = 0; i < bloques.size(); i++) {
            for (int j = i + 1; j < bloques.size(); j++) {
                BloqueHorarioDTO x = bloques.get(i);
                BloqueHorarioDTO y = bloques.get(j);
                if (x.getUsuarioId() == y.getUsuarioId() && x.cruzaCon(y)) {
                    throw new NegocioException("Cruce de horario de " + nombres.getOrDefault(x.getUsuarioId(), "un docente")
                            + ": " + x.getCurso() + " (" + x.getSeccion() + ") y " + y.getCurso() + " (" + y.getSeccion()
                            + ") coinciden el " + x.getDiaNombre().toLowerCase() + " " + x.getRango() + ".");
                }
            }
        }
    }

    // ---------------------------------------------------------------- Horario de una asignación
    public AsignacionDTO obtenerAsignacion(int id) {
        AsignacionDTO a = asignacionDAO.buscar(id);
        if (a == null) {
            throw new NegocioException("La asignación no existe.");
        }
        return a;
    }

    public List<BloqueHorarioDTO> bloquesDeAsignacion(int asignacionId) {
        return asignacionDAO.bloquesDe(asignacionId);
    }

    /** Franjas de todas las asignaciones del docente en el año (para ver su semana completa). */
    public List<BloqueHorarioDTO> horarioDelDocente(int anio, int usuarioId) {
        return asignacionDAO.bloquesPorAnio(anio).stream().filter(b -> b.getUsuarioId() == usuarioId).toList();
    }

    public void agregarBloque(int asignacionId, int dia, LocalTime inicio, LocalTime fin) {
        AsignacionDTO a = obtenerAsignacion(asignacionId);
        exigirAnioAbierto(a.getAnio());
        if (dia < 1 || dia > 5) {
            throw new NegocioException("Elige un día de lunes a viernes.");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new NegocioException("La hora de fin debe ser posterior a la de inicio.");
        }
        if (inicio.isBefore(JORNADA_INICIO) || fin.isAfter(JORNADA_FIN)) {
            throw new NegocioException("El horario debe estar dentro de la jornada (" + JORNADA_INICIO + " a " + JORNADA_FIN + ").");
        }
        BloqueHorarioDTO nuevo = new BloqueHorarioDTO();
        nuevo.setDia(dia);
        nuevo.setInicio(inicio);
        nuevo.setFin(fin);
        List<BloqueHorarioDTO> delAnio = asignacionDAO.bloquesPorAnio(a.getAnio());
        for (BloqueHorarioDTO b : delAnio) {
            if (!b.cruzaCon(nuevo)) {
                continue;
            }
            if (b.getUsuarioId() == a.getUsuarioId()) {
                throw new NegocioException("Cruce de horario del docente: ya dicta " + b.getCurso() + " en "
                        + b.getSeccion() + " el " + b.getDiaNombre().toLowerCase() + " " + b.getRango() + ".");
            }
            if (b.getSeccionId() == a.getSeccionId()) {
                throw new NegocioException("Cruce en la sección " + a.getSeccion() + ": a esa hora ya tiene "
                        + b.getCurso() + " (" + b.getDiaNombre().toLowerCase() + " " + b.getRango() + ").");
            }
        }
        long usados = delAnio.stream().filter(b -> b.getAsignacionId() == asignacionId)
                .mapToLong(BloqueHorarioDTO::getMinutos).sum() + nuevo.getMinutos();
        long permitidos = (long) a.getHorasSemanales() * PERIODO_MINUTOS;
        if (usados > permitidos) {
            throw new NegocioException("El horario superaría las " + a.getHorasSemanales() + " horas pedagógicas semanales ("
                    + PERIODO_MINUTOS + " min c/u) asignadas a este curso.");
        }
        asignacionDAO.agregarBloque(asignacionId, dia, inicio, fin);
    }

    public int eliminarBloque(int bloqueId) {
        BloqueHorarioDTO b = asignacionDAO.buscarBloque(bloqueId);
        if (b == null) {
            throw new NegocioException("La franja no existe.");
        }
        asignacionDAO.eliminarBloque(bloqueId);
        return b.getAsignacionId();
    }
}
