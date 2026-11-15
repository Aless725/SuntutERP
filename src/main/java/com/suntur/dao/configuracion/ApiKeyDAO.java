package com.suntur.dao.configuracion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;
import com.suntur.model.configuracion.ApiKey;

/** Claves de la API de integración (tabla api_key). Solo se guarda el hash de cada clave. */
@Repository
public class ApiKeyDAO extends BaseDAO {

    private static final String SELECT = "SELECT id, nombre, prefijo, activo, creado_en, ultimo_uso FROM api_key ";

    public ApiKeyDAO(Conexion cn) {
        super(cn);
    }

    private static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        Timestamp t = rs.getTimestamp(columna);
        return t == null ? null : t.toLocalDateTime();
    }

    private static ApiKey mapear(ResultSet rs) throws SQLException {
        ApiKey k = new ApiKey();
        k.setId(rs.getInt("id"));
        k.setNombre(rs.getString("nombre"));
        k.setPrefijo(rs.getString("prefijo"));
        k.setActivo(rs.getBoolean("activo"));
        k.setCreadoEn(fechaHora(rs, "creado_en"));
        k.setUltimoUso(fechaHora(rs, "ultimo_uso"));
        return k;
    }

    public List<ApiKey> listar() {
        return consultar(SELECT + "ORDER BY id DESC", ApiKeyDAO::mapear);
    }

    public ApiKey buscar(int id) {
        return uno(SELECT + "WHERE id = ?", ApiKeyDAO::mapear, id);
    }

    public ApiKey buscarActivaPorHash(String hash) {
        return uno(SELECT + "WHERE hash = ? AND activo = TRUE", ApiKeyDAO::mapear, hash);
    }

    public int insertar(String nombre, String prefijo, String hash) {
        return insertar("INSERT INTO api_key(nombre, prefijo, hash, activo) VALUES (?,?,?, TRUE)", nombre, prefijo, hash);
    }

    public void registrarUso(int id) {
        ejecutar("UPDATE api_key SET ultimo_uso = ? WHERE id = ?", Timestamp.valueOf(LocalDateTime.now()), id);
    }

    public void cambiarActivo(int id, boolean activo) {
        ejecutar("UPDATE api_key SET activo = ? WHERE id = ?", activo, id);
    }

    public void eliminar(int id) {
        ejecutar("DELETE FROM api_key WHERE id = ?", id);
    }
}
