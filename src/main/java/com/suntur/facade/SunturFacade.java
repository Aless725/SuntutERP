package com.suntur.facade;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.dto.academico.BloqueHorarioDTO;
import com.suntur.dto.academico.CargaDocenteDTO;
import com.suntur.dto.academico.CoberturaSeccionDTO;
import com.suntur.dto.academico.SeccionAforoDTO;
import com.suntur.dto.docente.DocenteDTO;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.dto.estudiante.FichaEstudianteDTO;
import com.suntur.dto.evaluacion.AsistenciaDTO;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.evaluacion.NotaDTO;
import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.dto.matricula.PromocionDTO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.dto.reporte.ResumenDTO;
import com.suntur.model.academico.AnioLectivo;
import com.suntur.model.academico.Curso;
import com.suntur.model.academico.Grado;
import com.suntur.model.academico.Seccion;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.model.finanzas.Actividad;
import com.suntur.model.seguridad.Rol;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.AnioLectivoService;
import com.suntur.service.academico.AsignacionService;
import com.suntur.service.academico.CursoService;
import com.suntur.service.academico.GradoService;
import com.suntur.service.academico.HorarioService;
import com.suntur.service.academico.SeccionService;
import com.suntur.service.docente.DocenteService;
import com.suntur.service.estudiante.EstudianteService;
import com.suntur.service.evaluacion.AsistenciaService;
import com.suntur.service.evaluacion.NotaService;
import com.suntur.service.finanzas.PagoService;
import com.suntur.service.matricula.MatriculaService;
import com.suntur.service.matricula.PromocionService;
import com.suntur.service.reporte.ReporteService;
import com.suntur.service.seguridad.SeguridadService;

/**
 * Patrón Facade: punto de entrada único de los controladores a la lógica de negocio.
 * No contiene reglas: delega en los servicios de com.suntur.service (uno por dominio).
 */
@Service
public class SunturFacade {

    private final AnioLectivoService anioLectivoService;
    private final SeguridadService seguridadService;
    private final EstudianteService estudianteService;
    private final MatriculaService matriculaService;
    private final PromocionService promocionService;
    private final CursoService cursoService;
    private final NotaService notaService;
    private final AsistenciaService asistenciaService;
    private final PagoService pagoService;
    private final ReporteService reporteService;
    private final DocenteService docenteService;
    private final GradoService gradoService;
    private final SeccionService seccionService;
    private final AsignacionService asignacionService;
    private final HorarioService horarioService;

    public SunturFacade(AnioLectivoService anioLectivoService,
            SeguridadService seguridadService,
            EstudianteService estudianteService,
            MatriculaService matriculaService,
            PromocionService promocionService,
            CursoService cursoService,
            NotaService notaService,
            AsistenciaService asistenciaService,
            PagoService pagoService,
            ReporteService reporteService,
            DocenteService docenteService,
            GradoService gradoService,
            SeccionService seccionService,
            AsignacionService asignacionService,
            HorarioService horarioService) {
        this.anioLectivoService = anioLectivoService;
        this.seguridadService = seguridadService;
        this.estudianteService = estudianteService;
        this.matriculaService = matriculaService;
        this.promocionService = promocionService;
        this.cursoService = cursoService;
        this.notaService = notaService;
        this.asistenciaService = asistenciaService;
        this.pagoService = pagoService;
        this.reporteService = reporteService;
        this.docenteService = docenteService;
        this.gradoService = gradoService;
        this.seccionService = seccionService;
        this.asignacionService = asignacionService;
        this.horarioService = horarioService;
    }

    // ---------------------------------------------------------------- Años lectivos: año vigente, apertura, cierre y validación de que un año admita cambios.
    public int anioActual() {
        return anioLectivoService.anioActual();
    }

    public boolean anioFijadoPorConfiguracion() {
        return anioLectivoService.anioFijadoPorConfiguracion();
    }

    public List<AnioLectivo> listarAnios() {
        return anioLectivoService.listarAnios();
    }

    public AnioLectivo obtenerAnio(int anio) {
        return anioLectivoService.obtenerAnio(anio);
    }

    public void guardarAnio(int anio, LocalDate inicio, LocalDate fin, boolean nuevo) {
        anioLectivoService.guardarAnio(anio, inicio, fin, nuevo);
    }

    public void marcarAnioActual(int anio) {
        anioLectivoService.marcarAnioActual(anio);
    }

    public void cambiarEstadoAnio(int anio, boolean cerrar) {
        anioLectivoService.cambiarEstadoAnio(anio, cerrar);
    }

    public void eliminarAnio(int anio) {
        anioLectivoService.eliminarAnio(anio);
    }

    // ---------------------------------------------------------------- Autenticación, usuarios, roles, permisos por módulo y alcance de secciones.
    public Usuario autenticar(String correo, String password) {
        return seguridadService.autenticar(correo, password);
    }

    public void registrarUsuario(String nombres, String apellidos, String correo, String password, String confirmar) {
        seguridadService.registrarUsuario(nombres, apellidos, correo, password, confirmar);
    }

    public Usuario usuarioVigente(int id) {
        return seguridadService.usuarioVigente(id);
    }

    public Usuario usuarioPorId(int id) {
        return seguridadService.usuarioPorId(id);
    }

    public List<Usuario> listarUsuarios() {
        return seguridadService.listarUsuarios();
    }

    public Map<String, String> permisosDe(String rol) {
        return seguridadService.permisosDe(rol);
    }

    public boolean alcanceTotal(String rol) {
        return seguridadService.alcanceTotal(rol);
    }

    public Set<Integer> alcanceSecciones(Usuario u) {
        return seguridadService.alcanceSecciones(u);
    }

    public Set<Integer> seccionesDeUsuario(int usuarioId) {
        return seguridadService.seccionesDeUsuario(usuarioId);
    }

    public List<Rol> listarRoles() {
        return seguridadService.listarRoles();
    }

    public Rol buscarRol(String codigo) {
        return seguridadService.buscarRol(codigo);
    }

    public void guardarUsuario(Usuario u, String clave, String confirmar, Set<Integer> secciones, int idSesion) {
        seguridadService.guardarUsuario(u, clave, confirmar, secciones, idSesion);
    }

    public void guardarRol(Rol r, boolean nuevo, Map<String, String> permisos) {
        seguridadService.guardarRol(r, nuevo, permisos);
    }

    // ---------------------------------------------------------------- Estudiantes: registro, búsqueda con filtros y ficha central.
    public List<Estudiante> listarEstudiantes(String texto) {
        return estudianteService.listarEstudiantes(texto);
    }

    public Estudiante obtenerEstudiante(int id) {
        return estudianteService.obtenerEstudiante(id);
    }

    public void guardarEstudiante(Estudiante e) {
        estudianteService.guardarEstudiante(e);
    }

    public void eliminarEstudiante(int id) {
        estudianteService.eliminarEstudiante(id);
    }

    public List<EstudianteListaDTO> buscarEstudiantes(String texto, String estado, int anio, Integer seccionId, Integer cursoId, Set<Integer> permitidas) {
        return estudianteService.buscarEstudiantes(texto, estado, anio, seccionId, cursoId, permitidas);
    }

    public boolean estudianteEnSecciones(int estudianteId, Set<Integer> permitidas) {
        return estudianteService.estudianteEnSecciones(estudianteId, permitidas);
    }

    public FichaEstudianteDTO fichaEstudiante(int id) {
        return estudianteService.fichaEstudiante(id);
    }

    public void reactivarEstudiante(int id) {
        estudianteService.reactivarEstudiante(id);
    }

    // ---------------------------------------------------------------- Matrícula: registro con expediente, estados, constancia y traslado interno de sección.
    public List<MatriculaDTO> listarMatriculas(int anio) {
        return matriculaService.listarMatriculas(anio);
    }

    public void matricular(int estudianteId, int seccionId, int anio) {
        matriculaService.matricular(estudianteId, seccionId, anio);
    }

    public int matricular(int estudianteId, int seccionId, int anio, boolean docDni, boolean docPartida, boolean docCertificado, String observacion) {
        return matriculaService.matricular(estudianteId, seccionId, anio, docDni, docPartida, docCertificado, observacion);
    }

    public MatriculaDTO obtenerMatricula(int id) {
        return matriculaService.obtenerMatricula(id);
    }

    public void anularMatricula(int id) {
        matriculaService.anularMatricula(id);
    }

    public void actualizarExpediente(int id, boolean docDni, boolean docPartida, boolean docCertificado, String observacion, String estado) {
        matriculaService.actualizarExpediente(id, docDni, docPartida, docCertificado, observacion, estado);
    }

    public MatriculaDTO constanciaMatricula(int id) {
        return matriculaService.constanciaMatricula(id);
    }

    public List<SeccionAforoDTO> seccionesParaTraslado(MatriculaDTO m) {
        return matriculaService.seccionesParaTraslado(m);
    }

    public void cambiarSeccion(int matriculaId, int nuevaSeccionId) {
        matriculaService.cambiarSeccion(matriculaId, nuevaSeccionId);
    }

    public boolean matriculaEnSecciones(int matriculaId, Set<Integer> permitidas) {
        return matriculaService.matriculaEnSecciones(matriculaId, permitidas);
    }

    // ---------------------------------------------------------------- Promoción y ratificación masiva de matrículas al abrir un nuevo año lectivo.
    public List<PromocionDTO> previsualizarPromocion(int origen, int destino, boolean ratificar) {
        return promocionService.previsualizarPromocion(origen, destino, ratificar);
    }

    public int[] ejecutarPromocion(int origen, int destino, boolean ratificar) {
        return promocionService.ejecutarPromocion(origen, destino, ratificar);
    }

    // ---------------------------------------------------------------- Catálogo de cursos.
    public List<Curso> listarCursos() {
        return cursoService.listarCursos();
    }

    public Curso obtenerCurso(int id) {
        return cursoService.obtenerCurso(id);
    }

    public void guardarCurso(int id, String nombre) {
        cursoService.guardarCurso(id, nombre);
    }

    public void eliminarCurso(int id) {
        cursoService.eliminarCurso(id);
    }

    // ---------------------------------------------------------------- Calificaciones y boleta de notas.
    public List<NotaDTO> listarNotas(int seccionId, int cursoId, int bimestre, int anio) {
        return notaService.listarNotas(seccionId, cursoId, bimestre, anio);
    }

    public int guardarNotas(Map<Integer, String> notasPorMatricula, int cursoId, int bimestre) {
        return notaService.guardarNotas(notasPorMatricula, cursoId, bimestre);
    }

    public BoletaDTO boleta(int matriculaId) {
        return notaService.boleta(matriculaId);
    }

    // ---------------------------------------------------------------- Registro de asistencia.
    public List<AsistenciaDTO> listarAsistencia(int seccionId, LocalDate fecha, int anio) {
        return asistenciaService.listarAsistencia(seccionId, fecha, anio);
    }

    public int guardarAsistencia(Map<Integer, String> estadoPorMatricula, LocalDate fecha) {
        return asistenciaService.guardarAsistencia(estadoPorMatricula, fecha);
    }

    // ---------------------------------------------------------------- Actividades y cobros.
    public List<Actividad> listarActividades() {
        return pagoService.listarActividades();
    }

    public void crearActividad(String nombre, String descripcion, String monto, LocalDate fecha) {
        pagoService.crearActividad(nombre, descripcion, monto, fecha);
    }

    public int asignarActividad(int actividadId, int seccionId, int anio) {
        return pagoService.asignarActividad(actividadId, seccionId, anio);
    }

    public List<PagoDTO> listarPagos(int anio, String estado) {
        return pagoService.listarPagos(anio, estado);
    }

    public void registrarPago(int pagoId) {
        pagoService.registrarPago(pagoId);
    }

    // ---------------------------------------------------------------- Reportes y resúmenes del tablero.
    public ResumenDTO resumen(int anio) {
        return reporteService.resumen(anio);
    }

    public List<PromedioSeccionDTO> promediosPorSeccion(int anio) {
        return reporteService.promediosPorSeccion(anio);
    }

    // ---------------------------------------------------------------- Perfil central del docente.
    public List<DocenteDTO> listarDocentes(String texto, String estado) {
        return docenteService.listarDocentes(texto, estado);
    }

    public DocenteDTO obtenerDocente(int usuarioId) {
        return docenteService.obtenerDocente(usuarioId);
    }

    public void guardarPerfilDocente(int usuarioId, String dni, String telefono, String especialidad, LocalDate fechaIngreso, String direccion, Set<Integer> secciones) {
        docenteService.guardarPerfilDocente(usuarioId, dni, telefono, especialidad, fechaIngreso, direccion, secciones);
    }

    // ---------------------------------------------------------------- Catálogo de grados.
    public List<Grado> listarGrados() {
        return gradoService.listarGrados();
    }

    public void crearGrado(String nivel, int numero) {
        gradoService.crearGrado(nivel, numero);
    }

    public void eliminarGrado(int id) {
        gradoService.eliminarGrado(id);
    }

    // ---------------------------------------------------------------- Secciones y aforo (vacantes).
    public List<Seccion> listarSecciones() {
        return seccionService.listarSecciones();
    }

    public List<Seccion> listarSeccionesPara(Set<Integer> permitidas) {
        return seccionService.listarSeccionesPara(permitidas);
    }

    public List<SeccionAforoDTO> listarSeccionesAforo(int anio) {
        return seccionService.listarSeccionesAforo(anio);
    }

    public SeccionAforoDTO obtenerSeccionAforo(int id, int anio) {
        return seccionService.obtenerSeccionAforo(id, anio);
    }

    public void guardarSeccionConAforo(int id, String nivel, int grado, String nombre, int vacantes) {
        seccionService.guardarSeccionConAforo(id, nivel, grado, nombre, vacantes);
    }

    public int generarSecciones(String nivel, int grado, int cantidad, int vacantes) {
        return seccionService.generarSecciones(nivel, grado, cantidad, vacantes);
    }

    public void eliminarSeccion(int id) {
        seccionService.eliminarSeccion(id);
    }

    // ---------------------------------------------------------------- Asignación de docentes a secciones y cursos (matriz, carga máxima y cruces).
    public int cargaMaximaHoras() {
        return asignacionService.cargaMaximaHoras();
    }

    public List<Usuario> listarDocentesAsignables() {
        return asignacionService.listarDocentesAsignables();
    }

    public List<AsignacionDTO> listarAsignaciones(int anio) {
        return asignacionService.listarAsignaciones(anio);
    }

    public List<CoberturaSeccionDTO> coberturaSecciones(int anio, String nivel, Integer grado, List<AsignacionDTO> asignaciones) {
        return asignacionService.coberturaSecciones(anio, nivel, grado, asignaciones);
    }

    public List<CargaDocenteDTO> cargasDocentes(int anio) {
        return asignacionService.cargasDocentes(anio);
    }

    public int guardarMatrizAsignacion(int anio, Collection<Integer> seccionIds, List<AsignacionDTO> deseadas) {
        return asignacionService.guardarMatrizAsignacion(anio, seccionIds, deseadas);
    }

    public int copiarAsignaciones(int origen, int destino) {
        return asignacionService.copiarAsignaciones(origen, destino);
    }

    // ---------------------------------------------------------------- Horario semanal de cada asignación docente.
    public AsignacionDTO obtenerAsignacion(int id) {
        return horarioService.obtenerAsignacion(id);
    }

    public List<BloqueHorarioDTO> bloquesDeAsignacion(int asignacionId) {
        return horarioService.bloquesDeAsignacion(asignacionId);
    }

    public List<BloqueHorarioDTO> horarioDelDocente(int anio, int usuarioId) {
        return horarioService.horarioDelDocente(anio, usuarioId);
    }

    public void agregarBloque(int asignacionId, int dia, LocalTime inicio, LocalTime fin) {
        horarioService.agregarBloque(asignacionId, dia, inicio, fin);
    }

    public int eliminarBloque(int bloqueId) {
        return horarioService.eliminarBloque(bloqueId);
    }

}
