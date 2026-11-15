package com.suntur.controller.seguridad;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.suntur.config.AuthInterceptor;
import com.suntur.config.Modulo;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.model.seguridad.Rol;
import com.suntur.model.seguridad.Usuario;

/** Seguridad (solo administradores): usuarios, roles y permisos por módulo. */
@Controller
@RequestMapping("/seguridad")
public class SeguridadController {

    private final SunturFacade facade;
    private final com.suntur.service.seguridad.SeguridadService seguridad;

    public SeguridadController(SunturFacade facade, com.suntur.service.seguridad.SeguridadService seguridad) {
        this.facade = facade;
        this.seguridad = seguridad;
    }

    // ------------------------------------------------------------ Usuarios

    @GetMapping
    public String usuarios(Model model) {
        model.addAttribute("usuarios", facade.listarUsuarios());
        model.addAttribute("roles", facade.listarRoles());
        return "seguridad/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model model) {
        cargarFormUsuario(model, new Usuario(), Set.of());
        return "seguridad/usuario-form";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable int id, Model model, RedirectAttributes ra) {
        Usuario u = facade.usuarioPorId(id);
        if (u == null) {
            ra.addFlashAttribute("error", "El usuario no existe.");
            return "redirect:/seguridad";
        }
        cargarFormUsuario(model, u, facade.seccionesDeUsuario(id));
        return "seguridad/usuario-form";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@RequestParam(defaultValue = "0") int id,
                                 @RequestParam String nombres, @RequestParam String apellidos,
                                 @RequestParam String correo, @RequestParam String rol,
                                 @RequestParam(required = false) String activo,
                                 @RequestParam(required = false) String clave,
                                 @RequestParam(required = false) String confirmar,
                                 @RequestParam(required = false) List<Integer> secciones,
                                 HttpSession sesion, Model model, RedirectAttributes ra) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setActivo(activo != null);
        Set<Integer> seleccion = secciones == null ? new HashSet<>() : new HashSet<>(secciones);
        int idSesion = ((Usuario) sesion.getAttribute(AuthInterceptor.SESION_USUARIO)).getId();
        try {
            facade.guardarUsuario(u, clave, confirmar, seleccion, idSesion);
            ra.addFlashAttribute("ok", id == 0 ? "Usuario creado correctamente." : "Usuario actualizado.");
            return "redirect:/seguridad";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            cargarFormUsuario(model, u, seleccion);
            return "seguridad/usuario-form";
        }
    }

    private void cargarFormUsuario(Model model, Usuario u, Set<Integer> seleccionadas) {
        model.addAttribute("u", u);
        model.addAttribute("roles", facade.listarRoles());
        model.addAttribute("secciones", facade.listarSeccionesPara(null));
        model.addAttribute("seleccionadas", seleccionadas);
    }

    // ------------------------------------------------------------ Roles

    @GetMapping("/roles")
    public String roles(Model model) {
        model.addAttribute("roles", facade.listarRoles());
        model.addAttribute("usuariosPorRol", seguridad.usuariosPorRol());
        Map<String, Map<String, String>> permisosPorRol = new LinkedHashMap<>();
        for (Rol r : facade.listarRoles()) {
            permisosPorRol.put(r.getCodigo(), facade.permisosDe(r.getCodigo()));
        }
        model.addAttribute("permisosPorRol", permisosPorRol);
        model.addAttribute("modulos", Modulo.values());
        return "seguridad/roles";
    }

    @GetMapping("/roles/nuevo")
    public String nuevoRol(Model model) {
        cargarFormRol(model, new Rol(), true);
        return "seguridad/rol-form";
    }

    @GetMapping("/roles/{codigo}/editar")
    public String editarRol(@PathVariable String codigo, Model model, RedirectAttributes ra) {
        Rol r = facade.buscarRol(codigo);
        if (r == null) {
            ra.addFlashAttribute("error", "El rol no existe.");
            return "redirect:/seguridad/roles";
        }
        cargarFormRol(model, r, false);
        return "seguridad/rol-form";
    }

    /** Abre el formulario de un rol nuevo con los permisos de otro como punto de partida. */
    @GetMapping("/roles/{codigo}/duplicar")
    public String duplicarRol(@PathVariable String codigo, Model model, RedirectAttributes ra) {
        Rol origen = facade.buscarRol(codigo);
        if (origen == null) {
            ra.addFlashAttribute("error", "El rol no existe.");
            return "redirect:/seguridad/roles";
        }
        Rol copia = new Rol();
        String nuevoCodigo = origen.getCodigo() + "_COPIA";
        copia.setCodigo(nuevoCodigo.length() > 30 ? nuevoCodigo.substring(0, 30) : nuevoCodigo);
        copia.setNombre(origen.getNombre() + " (copia)");
        copia.setDescripcion(origen.getDescripcion());
        copia.setTotalSecciones("ADMIN".equals(origen.getCodigo()) ? false : origen.isTotalSecciones());
        copia.setPermisos(new LinkedHashMap<>(facade.permisosDe(origen.getCodigo())));
        cargarFormRol(model, copia, true);
        return "seguridad/rol-form";
    }

    @PostMapping("/roles/{codigo}/eliminar")
    public String eliminarRol(@PathVariable String codigo, RedirectAttributes ra) {
        try {
            seguridad.eliminarRol(codigo);
            ra.addFlashAttribute("ok", "Rol eliminado.");
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seguridad/roles";
    }

    /** Los niveles llegan como nivel_{MODULO} = NONE | LECTURA | EDICION. */
    @PostMapping("/roles/guardar")
    public String guardarRol(@RequestParam(defaultValue = "false") boolean nuevo,
                             @RequestParam String codigo, @RequestParam String nombre,
                             @RequestParam(required = false) String descripcion,
                             @RequestParam(required = false) String totalSecciones,
                             @RequestParam Map<String, String> params,
                             Model model, RedirectAttributes ra) {
        Rol r = new Rol();
        r.setCodigo(codigo == null ? null : codigo.trim().toUpperCase());
        r.setNombre(nombre);
        r.setDescripcion(descripcion);
        r.setTotalSecciones(totalSecciones != null);
        Map<String, String> permisos = new LinkedHashMap<>();
        for (Modulo m : Modulo.values()) {
            String nivel = params.get("nivel_" + m.name());
            if ("LECTURA".equals(nivel) || "EDICION".equals(nivel)) {
                permisos.put(m.name(), nivel);
            }
        }
        try {
            facade.guardarRol(r, nuevo, permisos);
            ra.addFlashAttribute("ok", "Rol guardado correctamente.");
            return "redirect:/seguridad/roles";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            r.setPermisos(permisos);
            cargarFormRol(model, r, nuevo);
            return "seguridad/rol-form";
        }
    }

    private void cargarFormRol(Model model, Rol r, boolean nuevo) {
        model.addAttribute("r", r);
        model.addAttribute("nuevo", nuevo);
        model.addAttribute("modulos", Modulo.values());
    }
}
