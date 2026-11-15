package com.suntur.dao.configuracion;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;

/** Parámetros del sistema guardados como clave/valor (tabla configuracion). */
@Repository
public class ConfiguracionDAO extends BaseDAO {

    public ConfiguracionDAO(Conexion cn) {
        super(cn);
    }

    /** Todos los valores guardados (los parámetros sin fila usan su valor por defecto en el servicio). */
    public Map<String, String> todos() {
        Map<String, String> mapa = new HashMap<>();
        consultar("SELECT clave, valor FROM configuracion", rs -> {
            mapa.put(rs.getString("clave"), rs.getString("valor"));
            return null;
        });
        return mapa;
    }

    public void guardar(String clave, String valor) {
        int filas = ejecutar("UPDATE configuracion SET valor = ? WHERE clave = ?", valor, clave);
        if (filas == 0) {
            ejecutar("INSERT INTO configuracion(clave, valor) VALUES (?,?)", clave, valor);
        }
    }

    public void restablecer(String clave) {
        ejecutar("DELETE FROM configuracion WHERE clave = ?", clave);
    }
}
