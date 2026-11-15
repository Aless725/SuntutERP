package com.suntur.service.configuracion;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.suntur.dao.configuracion.ConfiguracionDAO;
import com.suntur.dto.configuracion.ParametroDTO;
import com.suntur.exception.NegocioException;

/**
 * Parámetros configurables del sistema. Cada parámetro tiene un valor por defecto en código; solo se guarda en la
 * base de datos lo que el administrador cambia (si vuelve al valor por defecto, la fila se elimina).
 */
@Service
public class ConfiguracionService {

    public static final String IE_NOMBRE = "ie.nombre";
    public static final String NOTA_MINIMA = "notas.minima";
    public static final String JORNADA_INICIO = "horario.jornada_inicio";
    public static final String JORNADA_FIN = "horario.jornada_fin";
    public static final String MINUTOS_PERIODO = "horario.minutos_periodo";
    public static final String CARGA_MAXIMA = "docentes.carga_maxima";
    public static final String SESIONES_SEMANA = "programacion.sesiones_por_semana";
    public static final String SEMANAS_INICIALES = "programacion.semanas_iniciales";
    public static final String IE_CODIGO = "ie.codigo_modular";
    public static final String IE_NIVEL = "ie.nivel";
    public static final String IE_UGEL = "ie.ugel";
    public static final String IE_DIRECCION = "ie.direccion";
    public static final String IE_CIUDAD = "ie.ciudad";
    public static final String IE_TELEFONO = "ie.telefono";
    public static final String IE_CORREO = "ie.correo";
    public static final String IE_DIRECTOR = "ie.director";
    public static final String IE_RESOLUCION = "ie.resolucion";
    public static final String IE_LEMA = "ie.lema";
    public static final String ASIS_MINIMO = "asistencia.minimo_porcentaje";
    public static final String ASIS_ALERTA = "asistencia.alerta_faltas";

    /** Definición de un parámetro: dónde se muestra, cómo se valida y su valor por defecto. */
    private record Definicion(String clave, String grupo, String etiqueta, String ayuda, String tipo,
                              String porDefecto, int min, int max) {}

    private final ConfiguracionDAO dao;
    private final List<Definicion> definiciones;

    public ConfiguracionService(ConfiguracionDAO dao, @Value("${suntur.carga-maxima-horas:30}") int cargaMaximaInicial) {
        this.dao = dao;
        this.definiciones = List.of(
            new Definicion(IE_NOMBRE, "Institución", "Nombre de la institución",
                "Se muestra en el menú, en la constancia y en las libretas.", "texto",
                "I.E. San José Marello N° 1220", 3, 120),
            opcional(IE_CODIGO, "Código modular", "Código modular de la institución (aparece en certificados y constancias).", 20),
            opcional(IE_NIVEL, "Nivel o modalidad", "Ejemplo: Educación Básica Regular - Primaria.", 80),
            opcional(IE_UGEL, "UGEL", "Unidad de Gestión Educativa Local a la que pertenece.", 80),
            opcional(IE_RESOLUCION, "Resolución de creación", "Ejemplo: R.D. N° 0123-2001-ED.", 100),
            opcional(IE_DIRECCION, "Dirección", "Domicilio de la institución.", 150),
            opcional(IE_CIUDAD, "Ciudad o distrito", "Se usa como lugar de emisión en los documentos (Ejemplo: Lima).", 60),
            opcional(IE_TELEFONO, "Teléfono", "Teléfono de contacto.", 30),
            opcional(IE_CORREO, "Correo institucional", "Correo de contacto.", 120),
            opcional(IE_DIRECTOR, "Director(a)", "Nombre completo; aparece en la firma de constancias y certificados.", 100),
            opcional(IE_LEMA, "Lema", "Frase institucional (opcional).", 120),
            new Definicion(NOTA_MINIMA, "Evaluación", "Nota mínima aprobatoria",
                "Un alumno con promedio igual o mayor a este valor aprueba (escala de 0 a 20). Se usa en la promoción masiva.",
                "numero", "11", 1, 20),
            new Definicion(JORNADA_INICIO, "Horarios y docentes", "Inicio de la jornada",
                "Hora más temprana en que puede empezar una clase al armar horarios.", "hora", "07:00", 0, 0),
            new Definicion(JORNADA_FIN, "Horarios y docentes", "Fin de la jornada",
                "Hora más tardía en que puede terminar una clase.", "hora", "17:00", 0, 0),
            new Definicion(MINUTOS_PERIODO, "Horarios y docentes", "Minutos por hora pedagógica",
                "Duración de cada hora pedagógica; limita las franjas de cada curso según sus horas semanales.",
                "numero", "45", 20, 120),
            new Definicion(CARGA_MAXIMA, "Horarios y docentes", "Carga máxima semanal por docente (horas)",
                "Tope de horas pedagógicas que se le puede asignar a un docente por semana.",
                "numero", String.valueOf(cargaMaximaInicial), 1, 60),
            new Definicion(ASIS_MINIMO, "Asistencia", "Asistencia mínima requerida (%)",
                "Porcentaje de asistencia por debajo del cual un alumno aparece en riesgo en el reporte de asistencia.",
                "numero", "85", 50, 100),
            new Definicion(ASIS_ALERTA, "Asistencia", "Faltas injustificadas para alertar",
                "Cantidad de faltas sin justificar a partir de la cual un alumno aparece en riesgo.", "numero", "3", 1, 60),
            new Definicion(SESIONES_SEMANA, "Programación curricular", "Sesiones por semana",
                "Cuántas sesiones de clase se planifican por curso cada semana.", "numero", "2", 1, 5),
            new Definicion(SEMANAS_INICIALES, "Programación curricular", "Semanas visibles al abrir",
                "Cuántas semanas se muestran desplegadas al abrir la programación de un curso.", "numero", "3", 1, 12)
        );
    }

    // Caché corta: los parámetros se leen en cada página (nombre, logo...) y casi nunca cambian.
    private volatile Map<String, String> cache;
    private volatile long cacheHasta;

    private Map<String, String> guardados() {
        Map<String, String> c = cache;
        if (c == null || System.currentTimeMillis() > cacheHasta) {
            c = dao.todos();
            cache = c;
            cacheHasta = System.currentTimeMillis() + 15_000;
        }
        return c;
    }

    private void invalidar() {
        cache = null;
    }

    // ------------------------------------------------------------------ Lectura
    private Definicion definicion(String clave) {
        return definiciones.stream().filter(d -> d.clave().equals(clave)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Parámetro desconocido: " + clave));
    }

    public String texto(String clave) {
        String v = guardados().get(clave);
        return v == null || v.isBlank() ? definicion(clave).porDefecto() : v;
    }

    public int entero(String clave) {
        try {
            return Integer.parseInt(texto(clave).trim());
        } catch (NumberFormatException e) {
            return Integer.parseInt(definicion(clave).porDefecto());
        }
    }

    public LocalTime hora(String clave) {
        try {
            return LocalTime.parse(texto(clave).trim());
        } catch (DateTimeParseException e) {
            return LocalTime.parse(definicion(clave).porDefecto());
        }
    }

    public List<ParametroDTO> listar() {
        Map<String, String> guardados = guardados();
        List<ParametroDTO> lista = new ArrayList<>();
        for (Definicion d : definiciones) {
            String valor = guardados.getOrDefault(d.clave(), d.porDefecto());
            lista.add(new ParametroDTO(d.clave(), d.grupo(), d.etiqueta(), d.ayuda(), d.tipo(), valor,
                    d.porDefecto(), d.min(), d.max()));
        }
        return lista;
    }

    // ------------------------------------------------------------------ Escritura
    /** Valida todos los valores (clave con puntos o con guion bajo) y recién entonces guarda. */
    public void guardar(Map<String, String> enviados) {
        Map<String, String> validos = new java.util.LinkedHashMap<>();
        for (Definicion d : definiciones) {
            String bruto = enviados.get(d.clave());
            if (bruto == null) {
                bruto = enviados.get(d.clave().replace('.', '_'));
            }
            if (bruto == null) {
                continue; // campo no enviado: se conserva lo que haya
            }
            validos.put(d.clave(), normalizar(d, bruto.trim()));
        }
        LocalTime inicio = LocalTime.parse(validos.getOrDefault(JORNADA_INICIO, texto(JORNADA_INICIO)));
        LocalTime fin = LocalTime.parse(validos.getOrDefault(JORNADA_FIN, texto(JORNADA_FIN)));
        if (!fin.isAfter(inicio)) {
            throw new NegocioException("El fin de la jornada debe ser posterior al inicio.");
        }
        validos.forEach((clave, valor) -> {
            if (valor.equals(definicion(clave).porDefecto())) {
                dao.restablecer(clave);
            } else {
                dao.guardar(clave, valor);
            }
        });
        invalidar();
    }

    /** Restablece los parámetros de la página Parámetros (no toca los datos de la institución). */
    public void restablecerParametros() {
        definiciones.stream().filter(d -> !"Institución".equals(d.grupo())).forEach(d -> dao.restablecer(d.clave()));
        invalidar();
    }

    public void restablecerTodo() {
        definiciones.forEach(d -> dao.restablecer(d.clave()));
        invalidar();
    }

    private static Definicion opcional(String clave, String etiqueta, String ayuda, int max) {
        return new Definicion(clave, "Institución", etiqueta, ayuda, "texto", "", 0, max);
    }

    private static String normalizar(Definicion d, String valor) {
        switch (d.tipo()) {
            case "numero" -> {
                int n;
                try {
                    n = Integer.parseInt(valor);
                } catch (NumberFormatException e) {
                    throw new NegocioException(d.etiqueta() + ": ingresa un número entero.");
                }
                if (n < d.min() || n > d.max()) {
                    throw new NegocioException(d.etiqueta() + " debe estar entre " + d.min() + " y " + d.max() + ".");
                }
                return String.valueOf(n);
            }
            case "hora" -> {
                try {
                    return LocalTime.parse(valor).toString();
                } catch (DateTimeParseException e) {
                    throw new NegocioException(d.etiqueta() + ": usa el formato HH:mm (por ejemplo 07:30).");
                }
            }
            default -> {
                if (valor.length() < d.min() || valor.length() > d.max()) {
                    throw new NegocioException(d.etiqueta() + " debe tener entre " + d.min() + " y " + d.max() + " caracteres.");
                }
                return valor;
            }
        }
    }
}
