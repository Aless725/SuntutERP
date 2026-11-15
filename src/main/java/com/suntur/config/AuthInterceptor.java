package com.suntur.config;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

import com.suntur.facade.SunturFacade;
import com.suntur.model.seguridad.Usuario;

/**
 * Protege todas las rutas: exige sesión activa, aplica el permiso del rol sobre cada módulo
 * (LECTURA / EDICION) y limita a los roles sin alcance total a sus secciones asignadas.
 * Usuario, permisos y secciones se leen de la base en cada petición: un cambio en Seguridad
 * surte efecto de inmediato, sin volver a iniciar sesión.
 */
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESION_USUARIO = "usuario";
    public static final String ATR_PERMISOS = "permisos";
    public static final String ATR_SECCIONES = "seccionesPermitidas";

    private static final Pattern ID_ESTUDIANTE = Pattern.compile("^/estudiantes/(\\d+)(/.*)?$");
    private static final Pattern ID_MATRICULA = Pattern.compile("^/(?:matriculas|reportes/boleta)/(\\d+)(/.*)?$");
    private static final Pattern ALTA_O_EDICION = Pattern.compile(".*/(nuevo|nueva|editar|importar|duplicar)$");

    private final SunturFacade facade;

    public AuthInterceptor(SunturFacade facade) {
        this.facade = facade;
    }

    /** Permisos por módulo del usuario de la petición actual. */
    @SuppressWarnings("unchecked")
    public static Map<String, String> permisosDe(HttpServletRequest request) {
        return (Map<String, String>) request.getAttribute(ATR_PERMISOS);
    }

    /** Secciones visibles para el usuario de la petición actual; null = todas. */
    @SuppressWarnings("unchecked")
    public static Set<Integer> permitidas(HttpServletRequest request) {
        return (Set<Integer>) request.getAttribute(ATR_SECCIONES);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String ctx = request.getContextPath();
        String ruta = request.getRequestURI().substring(ctx.length());
        HttpSession sesion = request.getSession(false);
        Usuario enSesion = sesion == null ? null : (Usuario) sesion.getAttribute(SESION_USUARIO);
        if (enSesion == null) {
            response.sendRedirect(ctx + "/login");
            return false;
        }

        Usuario usuario = facade.usuarioVigente(enSesion.getId());
        if (usuario == null) {
            sesion.invalidate();
            response.sendRedirect(ctx + "/login");
            return false;
        }
        sesion.setAttribute(SESION_USUARIO, usuario);

        Map<String, String> permisos = facade.permisosDe(usuario.getRol());
        request.setAttribute(ATR_PERMISOS, permisos);

        Modulo modulo = Modulo.de(ruta);
        if (modulo != null) {
            String metodo = request.getMethod();
            boolean lectura = "GET".equals(metodo) || "HEAD".equals(metodo);
            boolean requiereEdicion = !lectura || ALTA_O_EDICION.matcher(ruta).matches();
            String nivel = permisos.get(modulo.name());
            if (nivel == null || (requiereEdicion && !"EDICION".equals(nivel))) {
                return denegar(response, ctx, ruta);
            }
        }

        Set<Integer> secciones = facade.alcanceSecciones(usuario);
        request.setAttribute(ATR_SECCIONES, secciones);
        if (secciones != null && !dentroDeSecciones(request, ruta, secciones)) {
            return denegar(response, ctx, ruta);
        }
        return true;
    }

    /** Valida que la petición solo toque secciones, alumnos o matrículas permitidos al usuario. */
    private boolean dentroDeSecciones(HttpServletRequest request, String ruta, Set<Integer> permitidas) {
        String seccion = request.getParameter("seccionId");
        if (seccion != null && !seccion.isBlank()
                && (!esEntero(seccion) || !permitidas.contains(Integer.parseInt(seccion.trim())))) {
            return false;
        }
        if ("POST".equals(request.getMethod()) && ruta.matches("^/(notas|asistencias)/guardar$")) {
            for (String nombre : Collections.list(request.getParameterNames())) {
                if (nombre.startsWith("nota_") || nombre.startsWith("asis_")) {
                    String id = nombre.substring(nombre.indexOf('_') + 1);
                    if (!esEntero(id) || !facade.matriculaEnSecciones(Integer.parseInt(id), permitidas)) {
                        return false;
                    }
                }
            }
        }
        Matcher m = ID_ESTUDIANTE.matcher(ruta);
        if (m.matches()) {
            return facade.estudianteEnSecciones(Integer.parseInt(m.group(1)), permitidas);
        }
        m = ID_MATRICULA.matcher(ruta);
        if (m.matches()) {
            return facade.matriculaEnSecciones(Integer.parseInt(m.group(1)), permitidas);
        }
        return true;
    }

    private static boolean esEntero(String s) {
        return s.trim().matches("\\d{1,9}");
    }

    private boolean denegar(HttpServletResponse response, String ctx, String ruta) throws IOException {
        // /inicio lleva al primer módulo permitido (o a /sin-acceso), sin bucles ni páginas 403 en blanco.
        response.sendRedirect(ctx + "/inicio?acceso=denegado");
        return false;
    }
}
