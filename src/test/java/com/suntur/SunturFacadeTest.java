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
import com.suntur.model.estudiante.Estudiante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
}
