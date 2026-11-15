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
            new Definicion(SESIONES_SEMANA, "Programación curricular", "Sesiones por semana",
                "Cuántas sesiones de clase se planifican por curso cada semana.", "numero", "2", 1, 5),
            new Definicion(SEMANAS_INICIALES, "Programación curricular", "Semanas visibles al abrir",
                "Cuántas semanas se muestran desplegadas al abrir la programación de un curso.", "numero", "3", 1, 12)
        );
    }

    // ------------------------------------------------------------------ Lectura
    private Definicion definicion(String clave) {
        return definiciones.stream().filter(d -> d.clave().equals(clave)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Parámetro desconocido: " + clave));
    }

    public String texto(String clave) {
        String v = dao.todos().get(clave);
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
        Map<String, String> guardados = dao.todos();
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
    }

    public void restablecerTodo() {
        definiciones.forEach(d -> dao.restablecer(d.clave()));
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
