package com.suntur.service.configuracion;

import static com.suntur.util.Validaciones.esVacio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.configuracion.ApiKeyDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.configuracion.ApiKey;

/** Claves de acceso de la API de integración. La clave completa solo se muestra al crearla; se guarda su hash. */
@Service
public class ApiKeyService {

    private static final String PREFIJO_CLAVE = "sk_";

    private final ApiKeyDAO apiKeyDAO;
    private final SecureRandom azar = new SecureRandom();

    public ApiKeyService(ApiKeyDAO apiKeyDAO) {
        this.apiKeyDAO = apiKeyDAO;
    }

    public List<ApiKey> listar() {
        return apiKeyDAO.listar();
    }

    /** Crea una clave y devuelve su valor completo (única vez que se puede ver). */
    public String crear(String nombre) {
        if (esVacio(nombre) || nombre.trim().length() < 3 || nombre.trim().length() > 80) {
            throw new NegocioException("Escribe un nombre de entre 3 y 80 caracteres para identificar el sistema que la usará.");
        }
        byte[] bytes = new byte[30];
        azar.nextBytes(bytes);
        String clave = PREFIJO_CLAVE + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        apiKeyDAO.insertar(nombre.trim(), clave.substring(0, 8), hash(clave));
        return clave;
    }

    /** Devuelve la clave activa que corresponde al valor recibido, o null si no es válida. */
    public ApiKey validar(String clave) {
        if (esVacio(clave) || !clave.startsWith(PREFIJO_CLAVE)) {
            return null;
        }
        ApiKey k = apiKeyDAO.buscarActivaPorHash(hash(clave.trim()));
        if (k != null) {
            apiKeyDAO.registrarUso(k.getId());
        }
        return k;
    }

    public void cambiarActivo(int id, boolean activo) {
        if (apiKeyDAO.buscar(id) == null) {
            throw new NegocioException("La clave no existe.");
        }
        apiKeyDAO.cambiarActivo(id, activo);
    }

    public void eliminar(int id) {
        if (apiKeyDAO.buscar(id) == null) {
            throw new NegocioException("La clave no existe.");
        }
        apiKeyDAO.eliminar(id);
    }

    private static String hash(String clave) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(clave.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
