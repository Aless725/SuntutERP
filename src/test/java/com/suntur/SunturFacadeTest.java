package com.suntur;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.suntur.config.DatabaseInitializer;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Seccion;
import com.suntur.model.evaluacion.Tarea;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.academico.PeriodoService;
import com.suntur.service.academico.ProgramacionService;
import com.suntur.service.configuracion.ApiKeyService;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.evaluacion.TareaService;
import com.suntur.model.estudiante.Estudiante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba de integración de la fachada contra H2 en memoria (perfil "h2"). */
@SpringBootTest
@ActiveProfiles("h2")
class SunturFacadeTest {

    @Autowired
    private SunturFacade facade;

    @Test
    void arrancaConDatosBase() {
        assertEquals(21, facade.listarSecciones().size());
        assertEquals(8, facade.listarCursos().size());
        assertNotNull(facade.autenticar(DatabaseInitializer.ADMIN_CORREO, DatabaseInitializer.ADMIN_CLAVE));
    }

    @Test
    void rechazaCredencialesIncorrectas() {
        assertThrows(NegocioException.class, () -> facade.autenticar(DatabaseInitializer.ADMIN_CORREO, "incorrecta"));
    }

    @Test
    void flujoCompletoMatriculaNotasYPagos() {
        int año = facade.añoActual();
        Estudiante e = new Estudiante();
        e.setDni("99999999");
        e.setNombres("Prueba");
        e.setApellidos("Automática");
        e.setFechaNacimiento(LocalDate.of(2013, 5, 20));
        facade.guardarEstudiante(e);

        Estudiante guardado = facade.listarEstudiantes("99999999").get(0);
        Seccion seccion = facade.listarSecciones().get(2);

        // DNI duplicado
        Estudiante repetido = new Estudiante();
        repetido.setDni("99999999");
        repetido.setNombres("Otro");
        repetido.setApellidos("Alumno");
        repetido.setFechaNacimiento(LocalDate.of(2012, 1, 1));
        assertThrows(NegocioException.class, () -> facade.guardarEstudiante(repetido));

        // Matrícula única por año
        facade.matricular(guardado.getId(), seccion.getId(), año);
        assertThrows(NegocioException.class, () -> facade.matricular(guardado.getId(), seccion.getId(), año));

        MatriculaDTO mat = facade.listarMatriculas(año).stream()
                .filter(m -> "99999999".equals(m.getDni())).findFirst().orElseThrow();
        int cursoId = facade.listarCursos().get(0).getId();

        // Notas: valida rango y calcula promedio en la boleta
        assertThrows(NegocioException.class, () -> facade.guardarNotas(java.util.Map.of(mat.getId(), "21"), cursoId, 1));
        facade.guardarNotas(java.util.Map.of(mat.getId(), "14"), cursoId, 1);
        facade.guardarNotas(java.util.Map.of(mat.getId(), "16"), cursoId, 2);
        BoletaDTO boleta = facade.boleta(mat.getId());
        assertEquals(15.0, boleta.getFilas().get(0).getPromedio(), 0.001);

        // Asistencia
        assertEquals(1, facade.guardarAsistencia(java.util.Map.of(mat.getId(), "T"), LocalDate.now()));

        // Pagos: se asigna una actividad a la sección y se cobra
        int actividadId = facade.listarActividades().get(0).getId();
        assertTrue(facade.asignarActividad(actividadId, seccion.getId(), año) >= 1);
        int pagoId = facade.listarPagos(año, "PENDIENTE").stream()
                .filter(p -> p.getEstudiante().contains("Automática")).findFirst().orElseThrow().getId();
        facade.registrarPago(pagoId);
        assertThrows(NegocioException.class, () -> facade.registrarPago(pagoId));
    }
    @Test
    void expedienteTrasladoYPromocionMasiva() {
        int año = facade.añoActual();
        Estudiante e = new Estudiante();
        e.setDni("88888801");
        e.setNombres("Expediente");
        e.setApellidos("Revisión");
        e.setApoderado("Apoderada Prueba");
        e.setFechaNacimiento(LocalDate.of(2018, 4, 2));
        facade.guardarEstudiante(e);
        int estId = facade.listarEstudiantes("88888801").get(0).getId();
        Seccion primeraA = facade.listarSecciones().get(0);   // Primaria 1° A
        Seccion primeraB = facade.listarSecciones().get(1);   // Primaria 1° B
        Seccion segundaA = facade.listarSecciones().get(2);   // Primaria 2° A

        // Con documentos incompletos queda EN_REVISION y se sabe qué reclamar al apoderado
        int matId = facade.matricular(estId, primeraA.getId(), año, true, false, false, "Trae los papeles el lunes");
        MatriculaDTO mat = facade.obtenerMatricula(matId);
        assertEquals("EN_REVISION", mat.getEstado());
        // El tablero cuenta los expedientes pendientes
        assertTrue(facade.resumen(año).getMatriculasEnRevision() >= 1);
        assertTrue(facade.resumen(año).getExpedientesIncompletos() >= 1);
        assertEquals("Partida de nacimiento, Ficha única / Certificado de estudios", mat.getFaltantes());
        assertThrows(NegocioException.class, () -> facade.constanciaMatricula(matId));

        // No se puede activar con requisitos pendientes ni observar sin motivo
        assertThrows(NegocioException.class, () -> facade.actualizarExpediente(matId, true, false, false, null, "ACTIVA"));
        assertThrows(NegocioException.class, () -> facade.actualizarExpediente(matId, true, false, false, " ", "OBSERVADA"));
        facade.actualizarExpediente(matId, true, false, false, "Falta partida", "OBSERVADA");
        assertEquals("OBSERVADA", facade.obtenerMatricula(matId).getEstado());
        facade.actualizarExpediente(matId, true, true, true, null, "ACTIVA");
        assertEquals("ACTIVA", facade.constanciaMatricula(matId).getEstado());

        // Traslado interno: solo dentro del mismo grado y respetando el aforo
        assertThrows(NegocioException.class, () -> facade.cambiarSeccion(matId, primeraA.getId()));
        assertThrows(NegocioException.class, () -> facade.cambiarSeccion(matId, segundaA.getId()));
        facade.cambiarSeccion(matId, primeraB.getId());
        assertEquals(primeraB.getId(), facade.obtenerMatricula(matId).getSeccionId());

        // Promoción masiva: aprobado pasa de 1° a 2° en el año nuevo
        int cursoId = facade.listarCursos().get(0).getId();
        facade.guardarNotas(java.util.Map.of(matId, "15"), cursoId, 1);
        int nuevo = año + 1;
        facade.guardarAño(nuevo, LocalDate.of(nuevo, 3, 1), LocalDate.of(nuevo, 12, 20), true);
        assertThrows(NegocioException.class, () -> facade.previsualizarPromocion(año, año, true));
        var fila = facade.previsualizarPromocion(año, nuevo, true).stream()
                .filter(f -> f.getMatriculaId() == matId).findFirst().orElseThrow();
        assertEquals("PROMUEVE", fila.getAccion());
        assertTrue(fila.getSeccionDestino().startsWith("Primaria 2°"));

        int[] r = facade.ejecutarPromocion(año, nuevo, true);
        assertTrue(r[0] >= 1);
        MatriculaDTO promovida = facade.listarMatriculas(nuevo).stream()
                .filter(m -> "88888801".equals(m.getDni())).findFirst().orElseThrow();
        assertEquals(2, promovida.getGrado());
        assertEquals("ACTIVA", promovida.getEstado());
        // Ejecutarla de nuevo no duplica matrículas
        assertEquals(0, facade.ejecutarPromocion(año, nuevo, true)[0]);
    }
    @Autowired
    private TareaService tareas;
    @Autowired
    private PeriodoService periodos;
    @Autowired
    private ProgramacionService programacion;
    @Autowired
    private ConfiguracionService configuracion;
    @Autowired
    private ApiKeyService apiKeys;

    @Test
    void docenteSoloVeSusCursosYCalificaPorTareasHastaLaBoleta() {
        int año = facade.añoActual();
        Usuario docente = facade.autenticar(DatabaseInitializer.DOCENTE_CORREO, DatabaseInitializer.DOCENTE_CLAVE);
        Usuario admin = facade.autenticar(DatabaseInitializer.ADMIN_CORREO, DatabaseInitializer.ADMIN_CLAVE);
        Seccion seccion = facade.listarSecciones().get(0);

        // El docente solo ve los 2 cursos que tiene asignados; el administrador ve los 8
        var susCursos = tareas.cursosDe(docente, año, seccion.getId());
        assertEquals(2, susCursos.size());
        assertEquals(8, tareas.cursosDe(admin, año, seccion.getId()).size());
        var ingles = facade.listarCursos().stream().filter(c -> c.getNombre().equals("Inglés")).findFirst().orElseThrow();
        assertThrows(NegocioException.class, () -> tareas.exigirAcceso(docente, año, seccion.getId(), ingles.getId()));
        assertEquals(1, tareas.seccionesDe(docente, año).size());

        // Tarea con unidad, calificación y promedio ponderado (peso 2 y peso 1)
        var matematica = susCursos.stream().filter(c -> c.getNombre().equals("Matemática")).findFirst().orElseThrow();
        facade.listarCursos(); // catálogo disponible
        programacion.guardarUnidad(año, matematica.getId(), 0, 1, "Números y operaciones", null, 1);
        int unidadId = programacion.unidades(año, matematica.getId()).get(0).getId();

        Tarea t1 = new Tarea();
        t1.setAño(año); t1.setSeccionId(seccion.getId()); t1.setCursoId(matematica.getId()); t1.setBimestre(1);
        t1.setTitulo("Infografía de números"); t1.setPeso(2); t1.setUnidadId(unidadId);
        int id1 = tareas.crear(docente, t1);
        Tarea t2 = new Tarea();
        t2.setAño(año); t2.setSeccionId(seccion.getId()); t2.setCursoId(matematica.getId()); t2.setBimestre(1);
        t2.setTitulo("Práctica calificada"); t2.setPeso(1);
        int id2 = tareas.crear(docente, t2);

        var alumno = tareas.notas(tareas.obtener(id1)).get(0);
        int mat = alumno.getMatriculaId();
        assertThrows(NegocioException.class, () -> tareas.calificar(docente, id1, java.util.Map.of(mat, "21"), java.util.Map.of()));
        tareas.calificar(docente, id1, java.util.Map.of(mat, "16"), java.util.Map.of(mat, "Muy completa"));
        tareas.calificar(docente, id2, java.util.Map.of(mat, "10"), java.util.Map.of());
        var fila = tareas.matriz(año, seccion.getId(), matematica.getId(), 1).getFilas().stream()
                .filter(f -> f.getMatriculaId() == mat).findFirst().orElseThrow();
        assertEquals(14.0, fila.getPromedio(), 0.001);          // (16*2 + 10*1) / 3
        assertTrue(fila.getNotaRegistrada() == null || fila.isDesactualizada());

        // El cierre del bimestre registra la nota que sale en la boleta
        assertTrue(tareas.cerrarNotasBimestre(docente, año, seccion.getId(), matematica.getId(), 1) >= 1);
        var filaBoleta = facade.boleta(mat).getFilas().stream().filter(f -> f.getCurso().equals("Matemática")).findFirst().orElseThrow();
        assertEquals(14, filaBoleta.getB1());

        // Bimestre cerrado: ya no se crean tareas ni se califica
        periodos.cambiarEstado(año, 1, true);
        Tarea t3 = new Tarea();
        t3.setAño(año); t3.setSeccionId(seccion.getId()); t3.setCursoId(matematica.getId()); t3.setBimestre(1); t3.setTitulo("Tarde");
        assertThrows(NegocioException.class, () -> tareas.crear(docente, t3));
        assertThrows(NegocioException.class, () -> tareas.calificar(docente, id1, java.util.Map.of(mat, "18"), java.util.Map.of()));
        periodos.cambiarEstado(año, 1, false);
    }

    @Test
    void configuracionProgramacionYClavesDeApi() {
        int año = facade.añoActual();
        // Parámetros: validación y valor por defecto
        assertEquals(11, configuracion.entero(ConfiguracionService.NOTA_MINIMA));
        assertThrows(NegocioException.class, () -> configuracion.guardar(java.util.Map.of("notas.minima", "25")));
        configuracion.guardar(java.util.Map.of("notas.minima", "12", "ie.nombre", "I.E. de prueba"));
        assertEquals(12, configuracion.entero(ConfiguracionService.NOTA_MINIMA));
        configuracion.restablecerTodo();
        assertEquals(11, configuracion.entero(ConfiguracionService.NOTA_MINIMA));

        // Bimestres: 4 periodos consecutivos dentro del año
        var bim = periodos.periodos(año);
        assertEquals(4, bim.size());
        assertTrue(bim.get(1).getFechaInicio().isAfter(bim.get(0).getFechaFin()));

        // Programación: semanas desde el inicio del año con 2 sesiones por semana
        var curso = facade.listarCursos().get(0);
        var semanas = programacion.semanas(año, curso.getId());
        assertTrue(semanas.size() > 30);
        assertEquals(2, semanas.get(0).getSesiones().size());
        assertTrue(!semanas.get(0).getFin().isBefore(semanas.get(0).getInicio()), "la semana 1 debe terminar después de empezar");
        assertTrue(semanas.get(0).getInicio().getDayOfWeek().getValue() <= 5, "la semana 1 empieza en día hábil");
        programacion.guardarSesiones(año, curso.getId(), java.util.Map.of("s_1_1", "Presentación del curso", "s_1_2", ""));
        assertEquals("Presentación del curso", programacion.semanas(año, curso.getId()).get(0).getSesiones().get(0).getTitulo());
        assertThrows(NegocioException.class, () -> programacion.guardarSesiones(año, curso.getId(), java.util.Map.of("s_1_1", "x", "u_1_1", "99999")));

        // Claves de API: se valida el hash, y desactivada deja de servir
        String clave = apiKeys.crear("Sistema de prueba");
        assertNotNull(apiKeys.validar(clave));
        assertNull(apiKeys.validar("sk_no_existe"));
        int id = apiKeys.listar().stream().filter(k -> k.getNombre().equals("Sistema de prueba")).findFirst().orElseThrow().getId();
        apiKeys.cambiarActivo(id, false);
        assertNull(apiKeys.validar(clave));
    }
}
