package com.suntur.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/** Página de error propia, en lugar de la "Whitelabel Error Page" de Spring Boot. */
@Controller
public class PaginaErrorController implements ErrorController {

    @RequestMapping("/error")
    public String error(HttpServletRequest request, Model model) {
        Object codigo = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        model.addAttribute("status", codigo == null ? "Error" : codigo.toString());
        if (codigo != null && "404".equals(codigo.toString())) {
            model.addAttribute("mensaje", "La página solicitada no existe.");
        } else if (codigo != null && "403".equals(codigo.toString())) {
            model.addAttribute("mensaje", "No tienes permiso para acceder a esta página.");
        }
        return "error";
    }
}
