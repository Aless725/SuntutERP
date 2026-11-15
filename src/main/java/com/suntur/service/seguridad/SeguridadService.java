package com.suntur.service.seguridad;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.suntur.config.Modulo;
import com.suntur.dao.docente.DocenteSeccionDAO;
import com.suntur.dao.seguridad.RolDAO;
import com.suntur.dao.seguridad.UsuarioDAO;
import com.suntur.exception.NegocioException;
import com.suntur.model.seguridad.Rol;
import com.suntur.model.seguridad.Usuario;

import static com.suntur.util.Validaciones.*;

/** Autenticación, usuarios, roles, permisos por módulo y alcance de secciones. */
@Service
public class SeguridadService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private final UsuarioDAO usuarioDAO;
    private final RolDAO rolDAO;
    private final DocenteSeccionDAO docenteSeccionDAO;

    public SeguridadService(UsuarioDAO usuarioDAO,
            RolDAO rolDAO,
            DocenteSeccionDAO docenteSeccionDAO) {
        this.usuarioDAO = usuarioDAO;
        this.rolDAO = rolDAO;
        this.docenteSeccionDAO = docenteSeccionDAO;
    }

    public Usuario autenticar(String correo, String password) {
        if (esVacio(correo) || esVacio(password)) {
            throw new NegocioException("Ingresa tu correo y contraseña.");
        }
        Usuario u = usuarioDAO.buscarPorCorreo(correo.trim().toLowerCase());
        if (u == null || !u.isActivo() || !encoder.matches(password, u.getPassword())) {
            throw new NegocioException("Correo o contraseña incorrectos.");
        }
        return u;
    }

    /** Registro público: crea siempre un usuario con rol DOCENTE. */
    public void registrarUsuario(String nombres, String apellidos, String correo, String password, String confirmar) {
        if (esVacio(nombres) || esVacio(apellidos) || esVacio(correo) || esVacio(password)) {
            throw new NegocioException("Completa todos los campos.");
        }
        if (!CORREO.matcher(correo.trim()).matches()) {
            throw new NegocioException("El correo no tiene un formato válido.");
        }
        if (password.length() < 8) {
            throw new NegocioException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (!password.equals(confirmar)) {
            throw new NegocioException("Las contraseñas no coinciden.");
        }
        String mail = correo.trim().toLowerCase();
        if (usuarioDAO.buscarPorCorreo(mail) != null) {
            throw new NegocioException("Ya existe un usuario con ese correo.");
        }
        Usuario u = new Usuario();
        u.setNombres(nombres.trim());
        u.setApellidos(apellidos.trim());
        u.setCorreo(mail);
        u.setPassword(encoder.encode(password));
        u.setRol("DOCENTE");
        u.setActivo(true);
        usuarioDAO.registrar(u);
    }

    /** Usuario activo recargado desde la base (sin hash), o null si no existe o está inactivo. */
    public Usuario usuarioVigente(int id) {
        Usuario u = usuarioDAO.buscarPorId(id);
        if (u == null || !u.isActivo()) {
            return null;
        }
        u.setPassword(null);
        return u;
    }

    public Usuario usuarioPorId(int id) {
        Usuario u = usuarioDAO.buscarPorId(id);
        if (u != null) {
            u.setPassword(null);
        }
        return u;
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = usuarioDAO.listar();
        lista.forEach(u -> u.setPassword(null));
        return lista;
    }

    public Map<String, String> permisosDe(String rol) {
        if ("ADMIN".equals(rol)) {
            // El administrador siempre tiene acceso total, aunque se agreguen módulos nuevos.
            Map<String, String> todo = new LinkedHashMap<>();
            for (Modulo m : Modulo.values()) {
                todo.put(m.name(), "EDICION");
            }
            return todo;
        }
        return rolDAO.permisos(rol);
    }

    public boolean alcanceTotal(String rol) {
        Rol r = rolDAO.buscar(rol);
        return r != null && r.isTotalSecciones();
    }

    /** null = el rol ve todas las secciones; si no, las secciones asignadas al usuario. */
    public Set<Integer> alcanceSecciones(Usuario u) {
        return alcanceTotal(u.getRol()) ? null : docenteSeccionDAO.seccionesDe(u.getId());
    }

    public Set<Integer> seccionesDeUsuario(int usuarioId) {
        return docenteSeccionDAO.seccionesDe(usuarioId);
    }

    public List<Rol> listarRoles() {
        return rolDAO.listar();
    }

    public Rol buscarRol(String codigo) {
        return rolDAO.buscar(codigo);
    }

    /**
     * Crea o actualiza un usuario. clave y confirmar solo son obligatorios al crear;
     * al editar, una clave vacía conserva la actual.
     */
    public void guardarUsuario(Usuario u, String clave, String confirmar, Set<Integer> secciones, int idSesion) {
        if (esVacio(u.getNombres()) || esVacio(u.getApellidos()) || esVacio(u.getCorreo()) || esVacio(u.getRol())) {
            throw new NegocioException("Completa los datos obligatorios.");
        }
        if (!CORREO.matcher(u.getCorreo().trim()).matches()) {
            throw new NegocioException("El correo no tiene un formato válido.");
        }
        String mail = u.getCorreo().trim().toLowerCase();
        Usuario otro = usuarioDAO.buscarPorCorreo(mail);
        if (otro != null && otro.getId() != u.getId()) {
            throw new NegocioException("Ya existe un usuario con ese correo.");
        }
        Rol rol = rolDAO.buscar(u.getRol());
        if (rol == null) {
            throw new NegocioException("El rol seleccionado no existe.");
        }
        boolean nuevo = u.getId() == 0;
        boolean cambiarClave = !esVacio(clave);
        if (nuevo || cambiarClave) {
            if (clave == null || clave.length() < 8) {
                throw new NegocioException("La contraseña debe tener al menos 8 caracteres.");
            }
            if (!clave.equals(confirmar)) {
                throw new NegocioException("Las contraseñas no coinciden.");
            }
        }
        Usuario previo = nuevo ? null : usuarioDAO.buscarPorId(u.getId());
        if (!nuevo && previo == null) {
            throw new NegocioException("El usuario no existe.");
        }
        if (!nuevo && u.getId() == idSesion && (!u.isActivo() || !previo.getRol().equals(u.getRol()))) {
            throw new NegocioException("No puedes desactivarte ni cambiar tu propio rol.");
        }
        boolean eraAdminActivo = previo != null && previo.isActivo() && alcanceTotal(previo.getRol());
        boolean seraAdminActivo = u.isActivo() && rol.isTotalSecciones();
        if (eraAdminActivo && !seraAdminActivo && usuarioDAO.contarAdminsActivos() <= 1) {
            throw new NegocioException("Debe quedar al menos un administrador activo.");
        }

        u.setNombres(u.getNombres().trim());
        u.setApellidos(u.getApellidos().trim());
        u.setCorreo(mail);
        String hash = (nuevo || cambiarClave) ? encoder.encode(clave) : null;
        if (nuevo) {
            u.setPassword(hash);
            u.setId(usuarioDAO.registrar(u));
        } else {
            usuarioDAO.actualizar(u, hash);
        }
        docenteSeccionDAO.reemplazar(u.getId(), rol.isTotalSecciones() || secciones == null
                ? new HashSet<>() : secciones);
    }

    public Map<String, Integer> usuariosPorRol() {
        return rolDAO.usuariosPorRol();
    }

    /** Elimina un rol propio (no de sistema) que ya no tiene usuarios. */
    public void eliminarRol(String codigo) {
        Rol r = rolDAO.buscar(codigo);
        if (r == null) {
            throw new NegocioException("El rol no existe.");
        }
        if (r.isSistema() || "ADMIN".equals(codigo) || "DOCENTE".equals(codigo)) {
            throw new NegocioException("Los roles del sistema no se pueden eliminar.");
        }
        int usuarios = rolDAO.usuariosPorRol().getOrDefault(codigo, 0);
        if (usuarios > 0) {
            throw new NegocioException("El rol tiene " + usuarios + " usuario(s); reasígnalos a otro rol antes de eliminarlo.");
        }
        rolDAO.eliminar(codigo);
    }

    /** Crea o actualiza un rol y sus permisos. El rol ADMIN siempre conserva acceso total. */
    public void guardarRol(Rol r, boolean nuevo, Map<String, String> permisos) {
        if (esVacio(r.getNombre())) {
            throw new NegocioException("El nombre del rol es obligatorio.");
        }
        if (nuevo) {
            if (r.getCodigo() == null || !r.getCodigo().matches("[A-Z][A-Z_]{2,29}")) {
                throw new NegocioException("El código debe tener de 3 a 30 letras mayúsculas o guion bajo.");
            }
            if (rolDAO.buscar(r.getCodigo()) != null) {
                throw new NegocioException("Ya existe un rol con ese código.");
            }
        }
        if (permisos.isEmpty() && !"ADMIN".equals(r.getCodigo())) {
            throw new NegocioException("Asigne al menos un módulo al rol; de lo contrario sus usuarios no podrán usar el sistema.");
        }
        Map<String, String> finales = new LinkedHashMap<>(permisos);
        if ("ADMIN".equals(r.getCodigo())) {
            r.setTotalSecciones(true);
            finales.clear();
            for (Modulo m : Modulo.values()) {
                finales.put(m.name(), "EDICION");
            }
        }
        r.setNombre(r.getNombre().trim());
        rolDAO.guardar(r, nuevo);
        rolDAO.reemplazarPermisos(r.getCodigo(), finales);
    }

}
