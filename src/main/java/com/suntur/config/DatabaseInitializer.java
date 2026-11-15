package com.suntur.config;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.suntur.dao.academico.AsignacionDAO;
import com.suntur.dao.academico.AñoLectivoDAO;
import com.suntur.dao.academico.CursoDAO;
import com.suntur.dao.academico.GradoDAO;
import com.suntur.dao.academico.SeccionDAO;
import com.suntur.dao.docente.DocenteSeccionDAO;
import com.suntur.dao.estudiante.EstudianteDAO;
import com.suntur.dao.evaluacion.AsistenciaDAO;
import com.suntur.dao.evaluacion.NotaDAO;
import com.suntur.dao.finanzas.ActividadDAO;
import com.suntur.dao.finanzas.PagoDAO;
import com.suntur.dao.matricula.MatriculaDAO;
import com.suntur.dao.seguridad.RolDAO;
import com.suntur.dao.seguridad.UsuarioDAO;
import com.suntur.dto.academico.AsignacionDTO;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.AñoLectivo;
import com.suntur.model.academico.Curso;
import com.suntur.model.academico.Seccion;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.model.finanzas.Actividad;
import com.suntur.model.matricula.Matricula;
import com.suntur.model.seguridad.Rol;
import com.suntur.model.seguridad.Usuario;

/**
 * Al iniciar la aplicación: crea las tablas (db/schema.sql) y carga los datos base
 * (secciones, cursos, actividades y usuario administrador). Opcionalmente carga datos de ejemplo.
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    public static final String ADMIN_CORREO = "admin@suntur.edu.pe";
    public static final String ADMIN_CLAVE = "Admin123";
    public static final String DOCENTE_CORREO = "docente@suntur.edu.pe";
    public static final String DOCENTE_CLAVE = "Docente123";

    private final Conexion cn;
    private final UsuarioDAO usuarioDAO;
    private final SeccionDAO seccionDAO;
    private final CursoDAO cursoDAO;
    private final ActividadDAO actividadDAO;
    private final EstudianteDAO estudianteDAO;
    private final MatriculaDAO matriculaDAO;
    private final NotaDAO notaDAO;
    private final AsistenciaDAO asistenciaDAO;
    private final PagoDAO pagoDAO;
    private final RolDAO rolDAO;
    private final DocenteSeccionDAO docenteSeccionDAO;
    private final GradoDAO gradoDAO;
    private final AñoLectivoDAO añoLectivoDAO;
    private final AsignacionDAO asignacionDAO;
    private final com.suntur.service.tramite.TramiteService tramiteService;
    private final SunturFacade facade;
    private final com.suntur.dao.configuracion.ConfiguracionDAO configuracionDAO;
    private final boolean sembrarDemo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DatabaseInitializer(Conexion cn, UsuarioDAO usuarioDAO, SeccionDAO seccionDAO, CursoDAO cursoDAO,
                               ActividadDAO actividadDAO, EstudianteDAO estudianteDAO, MatriculaDAO matriculaDAO,
                               NotaDAO notaDAO, AsistenciaDAO asistenciaDAO, PagoDAO pagoDAO, RolDAO rolDAO,
                               DocenteSeccionDAO docenteSeccionDAO, GradoDAO gradoDAO, AñoLectivoDAO añoLectivoDAO,
                               SunturFacade facade, AsignacionDAO asignacionDAO,
                               com.suntur.service.tramite.TramiteService tramiteService,
                               com.suntur.dao.configuracion.ConfiguracionDAO configuracionDAO,
                               @Value("${suntur.seed-demo:false}") boolean sembrarDemo) {
        this.cn = cn;
        this.usuarioDAO = usuarioDAO;
        this.seccionDAO = seccionDAO;
        this.cursoDAO = cursoDAO;
        this.actividadDAO = actividadDAO;
        this.estudianteDAO = estudianteDAO;
        this.matriculaDAO = matriculaDAO;
        this.notaDAO = notaDAO;
        this.asistenciaDAO = asistenciaDAO;
        this.pagoDAO = pagoDAO;
        this.facade = facade;
        this.tramiteService = tramiteService;
        this.configuracionDAO = configuracionDAO;
        this.asignacionDAO = asignacionDAO;
        this.rolDAO = rolDAO;
        this.docenteSeccionDAO = docenteSeccionDAO;
        this.gradoDAO = gradoDAO;
        this.añoLectivoDAO = añoLectivoDAO;
        this.sembrarDemo = sembrarDemo;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        crearTablas();
        sembrarBase();
        migrarPermisosProgramacion();
        tramiteService.sembrarCatalogo();
        if (sembrarDemo && estudianteDAO.listar().isEmpty()) {
            sembrarDemo();
        }
    }

    /** Ejecuta cada sentencia de db/schema.sql (separadas por ";" al final de línea). */
    private void crearTablas() throws Exception {
        String script;
        try (InputStream in = new ClassPathResource("db/schema.sql").getInputStream()) {
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        StringBuilder sinComentarios = new StringBuilder();
        for (String linea : script.split("\\R")) {
            if (!linea.trim().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }
        try (Connection con = cn.getConnection(); Statement st = con.createStatement()) {
            for (String sentencia : sinComentarios.toString().split(";\\s*\\n")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia.trim());
                }
            }
        }
        migrarMatricula();
        migrarAsistencia();
    }

    /**
     * Migración idempotente para bases creadas antes del checklist de expediente: agrega columnas, amplía el
     * estado y cambia la restricción. Cada paso es tolerante: si ya se aplicó (o el motor no soporta esa
     * sintaxis) el error se ignora, porque se prueban las variantes de MySQL y H2.
     */
    private void migrarMatricula() throws Exception {
        try (Connection con = cn.getConnection(); Statement st = con.createStatement()) {
            boolean columnasNuevas = intentar(st, "ALTER TABLE matricula ADD COLUMN doc_dni BOOLEAN NOT NULL DEFAULT FALSE");
            intentar(st, "ALTER TABLE matricula ADD COLUMN doc_partida BOOLEAN NOT NULL DEFAULT FALSE");
            intentar(st, "ALTER TABLE matricula ADD COLUMN doc_certificado BOOLEAN NOT NULL DEFAULT FALSE");
            intentar(st, "ALTER TABLE matricula ADD COLUMN observacion VARCHAR(250)");
            if (columnasNuevas) {
                // Las matrículas anteriores al checklist se dan por documentadas.
                intentar(st, "UPDATE matricula SET doc_dni = TRUE, doc_partida = TRUE, doc_certificado = TRUE WHERE estado = 'ACTIVA'");
            }
            if (!intentar(st, "ALTER TABLE matricula MODIFY COLUMN estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA'")) {
                intentar(st, "ALTER TABLE matricula ALTER COLUMN estado VARCHAR(15) NOT NULL DEFAULT 'ACTIVA'");
            }
            if (!intentar(st, "ALTER TABLE matricula DROP CHECK ck_matricula_estado")) {
                intentar(st, "ALTER TABLE matricula DROP CONSTRAINT ck_matricula_estado");
            }
            intentar(st, "ALTER TABLE matricula ADD CONSTRAINT ck_matricula_estado_v2 "
                    + "CHECK (estado IN ('ACTIVA', 'EN_REVISION', 'OBSERVADA', 'ANULADA'))");
        }
    }

    /** Agrega la falta justificada (J) y la observación a bases creadas antes de la mejora de asistencia. */
    private void migrarAsistencia() throws Exception {
        try (Connection con = cn.getConnection(); Statement st = con.createStatement()) {
            intentar(st, "ALTER TABLE asistencia ADD COLUMN observacion VARCHAR(120)");
            intentar(st, "ALTER TABLE perfil_docente ADD COLUMN condicion VARCHAR(12)");
            intentar(st, "ALTER TABLE perfil_docente ADD COLUMN titulo VARCHAR(100)");
            if (!intentar(st, "ALTER TABLE asistencia DROP CHECK ck_asistencia_estado")) {
                intentar(st, "ALTER TABLE asistencia DROP CONSTRAINT ck_asistencia_estado");
            }
            intentar(st, "ALTER TABLE asistencia ADD CONSTRAINT ck_asistencia_estado_v2 "
                    + "CHECK (estado IN ('P', 'T', 'F', 'J'))");
        }
    }

    private static boolean intentar(Statement st, String sql) {
        try {
            st.execute(sql);
            return true;
        } catch (java.sql.SQLException e) {
            return false;
        }
    }

    private void sembrarBase() {
        sembrarRoles();
        if (usuarioDAO.contar() == 0) {
            usuarioDAO.registrar(usuario("Administrador", "Suntur", ADMIN_CORREO, ADMIN_CLAVE, "ADMIN"));
        }
        if (seccionDAO.contar() == 0) {
            for (int grado = 1; grado <= 6; grado++) {
                crearSeccion("Primaria", grado, "A");
                crearSeccion("Primaria", grado, "B");
            }
            for (int grado = 1; grado <= 4; grado++) {
                crearSeccion("Secundaria", grado, "A");
                crearSeccion("Secundaria", grado, "B");
            }
            crearSeccion("Secundaria", 5, "A"); // 21 secciones en total
        }
        if (gradoDAO.contar() == 0) {
            for (int g = 1; g <= 6; g++) {
                gradoDAO.insertar("Primaria", g);
            }
            for (int g = 1; g <= 5; g++) {
                gradoDAO.insertar("Secundaria", g);
            }
        }
        if (añoLectivoDAO.contar() == 0) {
            int año = facade.añoActual();
            AñoLectivo lectivo = new AñoLectivo();
            lectivo.setAño(año);
            lectivo.setFechaInicio(LocalDate.of(año, 3, 1));
            lectivo.setFechaFin(LocalDate.of(año, 12, 20));
            lectivo.setActual(true);
            añoLectivoDAO.insertar(lectivo);
        }
        if (cursoDAO.contar() == 0) {
            for (String nombre : List.of("Matemática", "Comunicación", "Ciencia y Tecnología", "Personal Social",
                    "Inglés", "Arte y Cultura", "Educación Física", "Educación Religiosa")) {
                Curso c = new Curso();
                c.setNombre(nombre);
                cursoDAO.guardar(c);
            }
        }
    }

    /** La docente de ejemplo dicta Matemática y Comunicación en la primera sección (flujo "solo mis cursos"). */
    private void asignarCursosDemo(int docenteId, int seccionId, int año) {
        List<AsignacionDTO> deseadas = new java.util.ArrayList<>();
        for (Curso c : cursoDAO.listar()) {
            if (c.getNombre().equals("Matemática") || c.getNombre().equals("Comunicación")) {
                AsignacionDTO a = new AsignacionDTO();
                a.setAño(año);
                a.setUsuarioId(docenteId);
                a.setSeccionId(seccionId);
                a.setCursoId(c.getId());
                a.setHorasSemanales(4);
                deseadas.add(a);
            }
        }
        asignacionDAO.aplicarMatriz(año, List.of(seccionId), deseadas);
    }

    private void sembrarDemo() {
        if (actividadDAO.contar() == 0) {
            crearActividad("Paseo escolar", "Visita cultural del año", "35.00");
            crearActividad("Aniversario institucional", "Cuota de actividades por aniversario", "20.00");
            crearActividad("Taller de robótica", "Taller complementario semestral", "60.00");
        }
        int docenteId = usuarioDAO.registrar(usuario("Lucía", "Paredes Soto", DOCENTE_CORREO, DOCENTE_CLAVE, "DOCENTE"));

        String[][] alumnos = {
            {"71234501", "Camila", "Quispe Huamán"}, {"71234502", "Diego", "Ramos Flores"},
            {"71234503", "Valeria", "Torres Mendoza"}, {"71234504", "Mateo", "Castillo Rojas"},
            {"71234505", "Sofía", "Vargas León"}, {"71234506", "Joaquín", "Salazar Paredes"},
            {"71234507", "Luciana", "Chávez Ortiz"}, {"71234508", "Andrés", "Medina Cruz"}};
        List<Seccion> secciones = seccionDAO.listar();
        int año = facade.añoActual();
        // La docente de ejemplo solo ve la primera sección.
        docenteSeccionDAO.reemplazar(docenteId, List.of(secciones.get(0).getId()));
        asignarCursosDemo(docenteId, secciones.get(0).getId(), año);
        // Los primeros 5 alumnos van a la primera sección y el resto a la segunda.
        for (int i = 0; i < alumnos.length; i++) {
            Estudiante e = new Estudiante();
            e.setDni(alumnos[i][0]);
            e.setNombres(alumnos[i][1]);
            e.setApellidos(alumnos[i][2]);
            e.setFechaNacimiento(LocalDate.of(2012 + (i % 3), 3 + i, 10 + i));
            e.setDireccion("La Molina, Lima");
            e.setApoderado("Apoderado de " + alumnos[i][1]);
            e.setTelefonoApoderado("98765430" + i);
            int estId = estudianteDAO.guardar(e);

            Matricula m = new Matricula();
            m.setEstudianteId(estId);
            m.setSeccionId(secciones.get(i < 5 ? 0 : 1).getId());
            m.setAño(año);
            m.setFecha(LocalDate.now());
            m.setDocDni(true);
            m.setDocPartida(i != 2 && i != 5);
            m.setDocCertificado(i != 5);
            m.setEstado(i == 2 ? Matricula.EN_REVISION : (i == 5 ? Matricula.OBSERVADA : Matricula.ACTIVA));
            m.setObservacion(i == 5 ? "Falta partida y certificado de estudios del colegio anterior." : null);
            int matId = matriculaDAO.registrar(m);

            List<Curso> cursos = cursoDAO.listar();
            for (int c = 0; c < cursos.size(); c++) {
                notaDAO.guardar(matId, cursos.get(c).getId(), 1, 11 + (i * 3 + c * 2) % 10);
            }
            asistenciaDAO.guardar(matId, LocalDate.now(), i % 4 == 3 ? "F" : (i % 4 == 2 ? "T" : "P"));
        }
        Actividad paseo = actividadDAO.listar().stream().filter(a -> a.getNombre().startsWith("Paseo")).findFirst().orElseThrow();
        pagoDAO.asignarASeccion(paseo.getId(), secciones.get(0).getId(), año);
        pagoDAO.listar(año, "PENDIENTE").stream().limit(2).forEach(p -> pagoDAO.marcarPagado(p.getId(), LocalDate.now()));
    }

    /**
     * Una sola vez: el rol DOCENTE existente recibe los módulos Programación y Sesiones (se agregaron después).
     * La marca queda en la configuración para no volver a aplicarlo si el administrador los quita luego.
     */
    private void migrarPermisosProgramacion() {
        String marca = "migracion.programacion_sesiones";
        if (configuracionDAO.todos().containsKey(marca)) {
            return;
        }
        Map<String, String> permisos = rolDAO.permisos("DOCENTE");
        if (!permisos.isEmpty()) {
            permisos.putIfAbsent("PROGRAMACION", "EDICION");
            permisos.putIfAbsent("SESIONES", "EDICION");
            rolDAO.reemplazarPermisos("DOCENTE", permisos);
        }
        configuracionDAO.guardar(marca, "1");
    }

    /** Roles base: ADMIN (todo y todas las secciones) y DOCENTE (solo sus secciones). */
    private void sembrarRoles() {
        if (rolDAO.contar() > 0) {
            return;
        }
        Rol admin = new Rol();
        admin.setCodigo("ADMIN");
        admin.setNombre("Administrador");
        admin.setDescripcion("Acceso total al sistema y a todas las secciones");
        admin.setTotalSecciones(true);
        rolDAO.guardar(admin, true);
        Map<String, String> permisosAdmin = new LinkedHashMap<>();
        for (Modulo m : Modulo.values()) {
            permisosAdmin.put(m.name(), "EDICION");
        }
        rolDAO.reemplazarPermisos("ADMIN", permisosAdmin);

        Rol docente = new Rol();
        docente.setCodigo("DOCENTE");
        docente.setNombre("Docente");
        docente.setDescripcion("Registra notas y asistencia solo de sus secciones asignadas");
        docente.setTotalSecciones(false);
        rolDAO.guardar(docente, true);
        Map<String, String> permisosDocente = new LinkedHashMap<>();
        permisosDocente.put("TABLERO", "LECTURA");
        permisosDocente.put("ESTUDIANTES", "LECTURA");
        permisosDocente.put("NOTAS", "EDICION");
        permisosDocente.put("ASISTENCIAS", "EDICION");
        permisosDocente.put("PROGRAMACION", "EDICION");
        permisosDocente.put("SESIONES", "EDICION");
        rolDAO.reemplazarPermisos("DOCENTE", permisosDocente);
    }

    private Usuario usuario(String nombres, String apellidos, String correo, String clave, String rol) {
        Usuario u = new Usuario();
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setPassword(encoder.encode(clave));
        u.setRol(rol);
        u.setActivo(true);
        return u;
    }

    private void crearSeccion(String nivel, int grado, String nombre) {
        Seccion s = new Seccion();
        s.setNivel(nivel);
        s.setGrado(grado);
        s.setNombre(nombre);
        seccionDAO.guardar(s);
    }

    private void crearActividad(String nombre, String descripcion, String monto) {
        Actividad a = new Actividad();
        a.setNombre(nombre);
        a.setDescripcion(descripcion);
        a.setMonto(new BigDecimal(monto));
        actividadDAO.guardar(a);
    }
}
