package com.suntur.service.configuracion;

import org.springframework.stereotype.Service;

import com.suntur.dao.configuracion.ArchivoInstitucionDAO;
import com.suntur.dao.configuracion.ArchivoInstitucionDAO.Archivo;
import com.suntur.dto.configuracion.InstitucionDTO;
import com.suntur.exception.NegocioException;

/** Identidad de la institución: datos generales (desde Configuración) y logo. */
@Service
public class InstitucionService {

    private static final String LOGO = "logo";
    private static final int MAX_LOGO = 1024 * 1024; // 1 MB

    private final ConfiguracionService configuracion;
    private final ArchivoInstitucionDAO archivos;

    public InstitucionService(ConfiguracionService configuracion, ArchivoInstitucionDAO archivos) {
        this.configuracion = configuracion;
        this.archivos = archivos;
    }

    public InstitucionDTO datos() {
        InstitucionDTO d = new InstitucionDTO();
        d.setNombre(configuracion.texto(ConfiguracionService.IE_NOMBRE));
        d.setCodigoModular(configuracion.texto(ConfiguracionService.IE_CODIGO));
        d.setNivel(configuracion.texto(ConfiguracionService.IE_NIVEL));
        d.setUgel(configuracion.texto(ConfiguracionService.IE_UGEL));
        d.setResolucion(configuracion.texto(ConfiguracionService.IE_RESOLUCION));
        d.setDireccion(configuracion.texto(ConfiguracionService.IE_DIRECCION));
        d.setCiudad(configuracion.texto(ConfiguracionService.IE_CIUDAD));
        d.setTelefono(configuracion.texto(ConfiguracionService.IE_TELEFONO));
        d.setCorreo(configuracion.texto(ConfiguracionService.IE_CORREO));
        d.setDirector(configuracion.texto(ConfiguracionService.IE_DIRECTOR));
        d.setLema(configuracion.texto(ConfiguracionService.IE_LEMA));
        long v = archivos.version(LOGO);
        d.setLogoUrl(v == 0 ? "" : "/institucion/logo?v=" + v);
        return d;
    }

    public Archivo logo() {
        return archivos.buscar(LOGO);
    }

    /**
     * Guarda el logo. Se valida el contenido real (firma del archivo), no solo la extensión, y se aceptan
     * únicamente PNG, JPG y WEBP (no SVG, que puede llevar scripts).
     */
    public void guardarLogo(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new NegocioException("Selecciona una imagen.");
        }
        if (datos.length > MAX_LOGO) {
            throw new NegocioException("El logo no debe superar 1 MB.");
        }
        archivos.guardar(LOGO, tipoDe(datos), datos);
    }

    public void quitarLogo() {
        archivos.eliminar(LOGO);
    }

    private static String tipoDe(byte[] b) {
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "image/png";
        }
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        throw new NegocioException("Formato no válido: usa una imagen PNG, JPG o WEBP.");
    }
}
