package com.suntur.dao.configuracion;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;

/** Archivos binarios de la institución (hoy: el logo) guardados en la tabla institucion_archivo. */
@Repository
public class ArchivoInstitucionDAO extends BaseDAO {

    /** Contenido y metadatos de un archivo guardado. */
    public record Archivo(String tipo, byte[] datos, long version) {}

    public ArchivoInstitucionDAO(Conexion cn) {
        super(cn);
    }

    public Archivo buscar(String clave) {
        return uno("SELECT tipo, datos, actualizado FROM institucion_archivo WHERE clave = ?",
                rs -> new Archivo(rs.getString("tipo"), rs.getBytes("datos"), rs.getTimestamp("actualizado").getTime()), clave);
    }

    /** Versión (marca de tiempo) del archivo, o 0 si no existe; barata para usarla en la URL y evitar caché vieja. */
    public long version(String clave) {
        Long v = uno("SELECT actualizado, LENGTH(datos) AS n FROM institucion_archivo WHERE clave = ?",
                rs -> rs.getTimestamp("actualizado").getTime() + rs.getLong("n"), clave);
        return v == null ? 0 : v;
    }

    public void guardar(String clave, String tipo, byte[] datos) {
        int filas = ejecutar("UPDATE institucion_archivo SET tipo = ?, datos = ?, actualizado = CURRENT_TIMESTAMP WHERE clave = ?",
                tipo, datos, clave);
        if (filas == 0) {
            ejecutar("INSERT INTO institucion_archivo(clave, tipo, datos) VALUES (?,?,?)", clave, tipo, datos);
        }
    }

    public void eliminar(String clave) {
        ejecutar("DELETE FROM institucion_archivo WHERE clave = ?", clave);
    }
}
