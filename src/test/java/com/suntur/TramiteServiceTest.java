package com.suntur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.suntur.dto.tramite.DocumentoTramiteDTO;
import com.suntur.dto.tramite.TramiteDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.academico.Seccion;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.service.configuracion.InstitucionService;
import com.suntur.service.tramite.TramiteService;

/** Flujo de trámites, documentos y logo de la institución. */
@SpringBootTest
@ActiveProfiles("h2")
class TramiteServiceTest {

    @Autowired
    private TramiteService tramites;
    @Autowired
    private SunturFacade facade;
    @Autowired
    private InstitucionService institucion;

    private Estudiante estudiante(String dni, boolean matricular) {
        Estudiante e = new Estudiante();
        e.setDni(dni);
        e.setNombres("Tramite");
        e.setApellidos("Prueba " + dni);
        e.setFechaNacimiento(LocalDate.of(2014, 4, 4));
        facade.guardarEstudiante(e);
        Estudiante guardado = facade.listarEstudiantes(dni).get(0);
        if (matricular) {
            Seccion s = facade.listarSecciones().get(2);
            facade.matricular(guardado.getId(), s.getId(), facade.añoActual());
        }
        return guardado;
    }

    @Test
    void catalogoInicialTiene6TiposConCosto() {
        assertEquals(6, tramites.tipos(true).size());
        assertTrue(tramites.tipo("CERTIFICADO").getCosto().signum() > 0);
        assertTrue(tramites.tipo("MATRICULA").isGratuito());
    }

    @Test
    void constanciaDeEstudiosSigueElFlujoCompleto() {
        Estudiante e = estudiante("81000001", true);
        int id = tramites.crear("CONSTANCIA_ESTUDIOS", e.getDni() + " · Prueba", null, null, 1);
        TramiteDTO t = tramites.obtener(id);
        assertTrue(t.getCodigo().startsWith("TR-" + facade.añoActual() + "-"));
        assertEquals("SOLICITADO", t.getEstado());
        assertNotNull(t.getFechaLimite());

        assertThrows(NegocioException.class, () -> tramites.marcarListo(id, null, 1), "primero hay que atender");
        tramites.atender(id, 1);
        tramites.marcarListo(id, "Revisado", 1);
        DocumentoTramiteDTO d = tramites.documento(id);
        assertEquals(e.getDni(), d.getEstudiante().getDni());
        assertNotNull(d.getMatricula());

        assertThrows(NegocioException.class, () -> tramites.entregar(id, false, 1), "cuesta S/ 5: falta el pago");
        tramites.registrarPago(id, 1);
        tramites.entregar(id, false, 1);
        assertEquals("ENTREGADO", tramites.obtener(id).getEstado());
        assertEquals(5, tramites.historial(id).size());
        assertThrows(NegocioException.class, () -> tramites.rechazar(id, "ya entregado", 1));
    }

    @Test
    void sinMatriculaNoSePuedeEmitirConstancia() {
        Estudiante e = estudiante("81000002", false);
        int id = tramites.crear("CONSTANCIA_ESTUDIOS", e.getDni(), "Madre", null, 1);
        tramites.atender(id, 1);
        assertThrows(NegocioException.class, () -> tramites.marcarListo(id, null, 1));
    }

    @Test
    void conductaExigeCalificativoYTrasladoExigeDestino() {
        Estudiante e = estudiante("81000003", true);
        assertThrows(NegocioException.class, () -> tramites.crear("TRASLADO", e.getDni(), null, "", 1));
        int cond = tramites.crear("CONDUCTA", e.getDni(), null, "Z", 1);
        tramites.atender(cond, 1);
        assertThrows(NegocioException.class, () -> tramites.marcarListo(cond, null, 1), "calificativo no válido");
        tramites.guardarDetalle(cond, "A", 1);
        tramites.marcarListo(cond, null, 1);
        assertEquals("muy buena", tramites.documento(cond).getConductaTexto());
    }

    @Test
    void trasladoPuedeAnularLaMatricula() {
        Estudiante e = estudiante("81000004", true);
        int id = tramites.crear("TRASLADO", e.getDni(), null, "I.E. Santa Rosa", 1);
        tramites.atender(id, 1);
        tramites.marcarListo(id, null, 1);
        tramites.entregar(id, true, 1); // gratuito
        assertTrue(facade.listarMatriculas(facade.añoActual()).stream()
                .filter(m -> m.getDni().equals(e.getDni())).allMatch(m -> m.isAnulada()));
    }

    @Test
    void rechazarRequiereMotivoYCierraElTramite() {
        Estudiante e = estudiante("81000005", true);
        int id = tramites.crear("MATRICULA", e.getDni(), null, null, 1);
        assertThrows(NegocioException.class, () -> tramites.rechazar(id, "no", 1));
        tramites.rechazar(id, "Documentación incompleta", 1);
        assertTrue(tramites.obtener(id).isFinalizado());
        assertThrows(NegocioException.class, () -> tramites.atender(id, 1));
    }

    @Test
    void logoSoloAceptaImagenesReales() {
        assertThrows(NegocioException.class, () -> institucion.guardarLogo("<svg onload=alert(1)>".getBytes()));
        assertThrows(NegocioException.class, () -> institucion.guardarLogo(new byte[0]));
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        institucion.guardarLogo(png);
        assertTrue(institucion.datos().isTieneLogo());
        assertEquals("image/png", institucion.logo().tipo());
        institucion.quitarLogo();
        assertFalse(institucion.datos().isTieneLogo());
    }
}
