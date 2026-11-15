package com.suntur.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.suntur.config.AuthInterceptor;
import com.suntur.dao.DaoException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.seguridad.Usuario;
import com.suntur.service.configuracion.ConfiguracionService;

/** Datos comunes a todas las vistas (usuario, permisos del rol y año académico) y errores técnicos. */
@ControllerAdvice(annotations = Controller.class)
public class GlobalControllerAdvice {

    private final SunturFacade facade;

    private final ConfiguracionService configuracion;

    private final com.suntur.service.configuracion.InstitucionService institucion;

    public GlobalControllerAdvice(SunturFacade facade, ConfiguracionService configuracion,
                                  com.suntur.service.configuracion.InstitucionService institucion) {
        this.facade = facade;
        this.configuracion = configuracion;
        this.institucion = institucion;
    }

    /** Identidad completa de la institución (logo, código modular, director...) para menús y documentos. */
    @ModelAttribute("ie")
    public com.suntur.dto.configuracion.InstitucionDTO ie() {
        return institucion.datos();
    }

    /** Nombre de la institución (Configuración > General) para el menú y los documentos. */
    @ModelAttribute("ieNombre")
    public String ieNombre() {
        return configuracion.texto(ConfiguracionService.IE_NOMBRE);
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(HttpSession sesion) {
        return (Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO);
    }

    /** Módulo -> LECTURA | EDICION para el rol del usuario actual. Controla el menú y los botones. */
    @ModelAttribute("permisos")
    public Map<String, String> permisos(HttpServletRequest request) {
        Object p = request.getAttribute(AuthInterceptor.ATR_PERMISOS);
        return p == null ? Map.of() : (Map<String, String>) p;
    }

    @ModelAttribute("anioActual")
    public int añoActual() {
        return facade.añoActual();
    }

    @ExceptionHandler(DaoException.class)
    public String errorDeDatos(DaoException e, Model model) {
        model.addAttribute("status", 500);
        model.addAttribute("mensaje", "No se pudo completar la operación con la base de datos. "
                + "Verifica que MySQL esté activo y que los datos de conexión sean correctos.");
        return "error";
    }
}
