package com.suntur.controller;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.suntur.config.AuthInterceptor;
import com.suntur.dao.DaoException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.seguridad.Usuario;

/** Datos comunes a todas las vistas (usuario, permisos del rol y año académico) y errores técnicos. */
@ControllerAdvice
public class GlobalControllerAdvice {

    private final SunturFacade facade;

    public GlobalControllerAdvice(SunturFacade facade) {
        this.facade = facade;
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
    public int anioActual() {
        return facade.anioActual();
    }

    @ExceptionHandler(DaoException.class)
    public String errorDeDatos(DaoException e, Model model) {
        model.addAttribute("status", 500);
        model.addAttribute("mensaje", "No se pudo completar la operación con la base de datos. "
                + "Verifica que MySQL esté activo y que los datos de conexión sean correctos.");
        return "error";
    }
}
