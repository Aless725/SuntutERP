package com.suntur.config;

import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

import com.suntur.model.configuracion.ApiKey;
import com.suntur.service.configuracion.ApiKeyService;

/**
 * Protege /api/**: exige una clave activa en el encabezado X-API-Key o Authorization: Bearer.
 * La API es de solo lectura y no usa la sesión del navegador.
 */
public class ApiKeyInterceptor implements HandlerInterceptor {

    public static final String ATR_CLAVE = "apiKey";

    private final ApiKeyService apiKeys;

    public ApiKeyInterceptor(ApiKeyService apiKeys) {
        this.apiKeys = apiKeys;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        String clave = request.getHeader("X-API-Key");
        if (clave == null || clave.isBlank()) {
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.regionMatches(true, 0, "Bearer ", 0, 7)) {
                clave = auth.substring(7).trim();
            }
        }
        ApiKey k = apiKeys.validar(clave);
        if (k == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"error\":\"Clave de API requerida o inválida. Envíala en el encabezado X-API-Key.\"}");
            return false;
        }
        if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"error\":\"La API v1 es de solo lectura (GET).\"}");
            return false;
        }
        request.setAttribute(ATR_CLAVE, k);
        return true;
    }
}
