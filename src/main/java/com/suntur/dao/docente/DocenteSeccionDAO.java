package com.suntur.dao.docente;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.suntur.config.Conexion;
import com.suntur.dao.BaseDAO;

/** Secciones asignadas a cada usuario (para roles que no ven todas las secciones). */
@Repository
public class DocenteSeccionDAO extends BaseDAO {

    public DocenteSeccionDAO(Conexion cn) {
        super(cn);
    }

    public Set<Integer> seccionesDe(int usuarioId) {
        return new LinkedHashSet<>(consultar("SELECT seccion_id FROM docente_seccion WHERE usuario_id = ?",
                rs -> rs.getInt(1), usuarioId));
    }

    public void reemplazar(int usuarioId, Collection<Integer> seccionIds) {
        ejecutar("DELETE FROM docente_seccion WHERE usuario_id = ?", usuarioId);
        for (Integer seccionId : new LinkedHashSet<>(seccionIds)) {
            ejecutar("INSERT INTO docente_seccion(usuario_id, seccion_id) VALUES (?,?)", usuarioId, seccionId);
        }
    }
}
