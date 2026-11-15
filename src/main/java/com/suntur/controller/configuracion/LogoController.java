package com.suntur.controller.configuracion;

import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.suntur.dao.configuracion.ArchivoInstitucionDAO.Archivo;
import com.suntur.service.configuracion.InstitucionService;

/** Sirve el logo de la institución. Es público (se muestra también en el inicio de sesión). */
@RestController
public class LogoController {

    private final InstitucionService institucion;

    public LogoController(InstitucionService institucion) {
        this.institucion = institucion;
    }

    @GetMapping("/institucion/logo")
    public ResponseEntity<byte[]> logo() {
        Archivo a = institucion.logo();
        if (a == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(a.tipo()))
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .body(a.datos());
    }
}
