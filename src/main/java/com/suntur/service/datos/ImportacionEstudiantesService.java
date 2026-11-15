package com.suntur.service.datos;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.suntur.dao.estudiante.EstudianteDAO;
import com.suntur.dto.datos.FilaImportacionDTO;
import com.suntur.dto.datos.ResultadoImportacionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.model.academico.Seccion;
import com.suntur.model.estudiante.Estudiante;
import com.suntur.service.academico.SeccionService;
import com.suntur.service.estudiante.EstudianteService;
import com.suntur.service.matricula.MatriculaService;
import com.suntur.util.LibroExcel;

/**
 * Carga masiva de estudiantes desde una plantilla de Excel. El flujo es en dos pasos: primero se
 * <b>analiza</b> el archivo (no se guarda nada) y se muestra qué se creará; luego se <b>ejecuta</b> solo lo válido.
 */
@Service
public class ImportacionEstudiantesService {

    public static final int MAX_FILAS = 1000;
    private static final Pattern DNI = Pattern.compile("\\d{8}");
    private static final Pattern TELEFONO = Pattern.compile("\\d{7,15}");
    private static final List<String> CABECERAS = List.of("DNI *", "Apellidos *", "Nombres *",
            "Fecha de nacimiento * (dd/mm/aaaa)", "Dirección", "Apoderado", "Teléfono del apoderado",
            "Sección (opcional: matricula en el año actual)");

    private final EstudianteDAO estudianteDAO;
    private final EstudianteService estudiantes;
    private final MatriculaService matriculas;
    private final SeccionService secciones;

    public ImportacionEstudiantesService(EstudianteDAO estudianteDAO, EstudianteService estudiantes,
                                         MatriculaService matriculas, SeccionService secciones) {
        this.estudianteDAO = estudianteDAO;
        this.estudiantes = estudiantes;
        this.matriculas = matriculas;
        this.secciones = secciones;
    }

    // ------------------------------------------------------------------ Plantilla
    public byte[] plantilla() {
        List<List<Object>> secs = new ArrayList<>();
        for (Seccion s : secciones.listarSecciones()) {
            secs.add(List.of(s.getEtiqueta()));
        }
        return new LibroExcel()
                .hoja("Estudiantes", null, null, CABECERAS, List.of())
                .hoja("Secciones válidas", "Secciones del sistema",
                        "Copia el texto exacto en la columna \"Sección\" para matricular al mismo tiempo.",
                        List.of("Sección"), secs)
                .hojaTexto("Instrucciones", "Cómo llenar la plantilla", List.of(
                        "1. Llena la hoja \"Estudiantes\" desde la fila 2: una fila por estudiante. No borres ni muevas la fila de títulos.",
                        "2. Obligatorios: DNI (8 dígitos), Apellidos, Nombres y Fecha de nacimiento (dd/mm/aaaa).",
                        "3. Opcional: Dirección, Apoderado y Teléfono del apoderado (solo dígitos, 7 a 15).",
                        "4. Opcional: Sección. Si la llenas (ejemplo: \"Primaria 1° A\"), el estudiante se matricula en el año actual; "
                                + "queda EN REVISIÓN hasta completar su expediente.",
                        "5. Los DNI que ya existen en el sistema se omiten (no se duplican ni se sobrescriben).",
                        "6. Máximo " + MAX_FILAS + " filas por archivo. Antes de guardar verás una vista previa con los errores.",
                        "Ejemplo: 71234567 | Quispe Huamán | Ana Lucía | 15/03/2015 | Av. Lima 123 | Rosa Huamán | 987654321 | Primaria 1° A"))
                .bytes();
    }

    // ------------------------------------------------------------------ Paso 1: analizar
    public List<FilaImportacionDTO> analizar(InputStream archivo) {
        List<List<String>> datos;
        try {
            datos = LibroExcel.leer(archivo);
        } catch (IOException | RuntimeException e) {
            throw new NegocioException("No se pudo leer el archivo. Usa la plantilla en formato .xlsx.");
        }
        if (datos.isEmpty() || datos.get(0).isEmpty() || !normalizar(datos.get(0).get(0)).startsWith("dni")) {
            throw new NegocioException("El archivo no parece la plantilla: la primera columna debe ser \"DNI\". Descarga la plantilla de nuevo.");
        }
        Map<String, Integer> porEtiqueta = new HashMap<>();
        Map<String, Integer> porCorta = new HashMap<>();
        Set<String> cortasRepetidas = new HashSet<>();
        for (Seccion s : secciones.listarSecciones()) {
            porEtiqueta.put(normalizar(s.getEtiqueta()), s.getId());
            String corta = normalizar(s.getGrado() + "° " + s.getNombre());
            if (porCorta.put(corta, s.getId()) != null) {
                cortasRepetidas.add(corta);
            }
        }
        List<FilaImportacionDTO> filas = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (int i = 1; i < datos.size(); i++) {
            List<String> c = datos.get(i);
            if (c.stream().allMatch(String::isBlank)) {
                continue;
            }
            if (filas.size() >= MAX_FILAS) {
                throw new NegocioException("El archivo supera las " + MAX_FILAS + " filas. Divídelo en varios.");
            }
            FilaImportacionDTO f = new FilaImportacionDTO();
            f.setFila(i + 1);
            f.setDni(dni(celda(c, 0)));
            f.setApellidos(celda(c, 1));
            f.setNombres(celda(c, 2));
            f.setDireccion(vacioANull(celda(c, 4)));
            f.setApoderado(vacioANull(celda(c, 5)));
            f.setTelefono(vacioANull(celda(c, 6).replaceAll("[\\s-]", "")));
            f.setSeccionTexto(celda(c, 7));
            String error = validar(f, celda(c, 3), vistos, porEtiqueta, porCorta, cortasRepetidas);
            if (error != null) {
                f.setEstado(FilaImportacionDTO.ERROR);
                f.setMensaje(error);
            } else if (estudianteDAO.existeDni(f.getDni(), 0)) {
                f.setEstado(FilaImportacionDTO.EXISTE);
                f.setMensaje("Ya existe un estudiante con ese DNI; se omite.");
            }
            filas.add(f);
        }
        if (filas.isEmpty()) {
            throw new NegocioException("La plantilla no tiene filas con datos.");
        }
        return filas;
    }

    private String validar(FilaImportacionDTO f, String fecha, Set<String> vistos, Map<String, Integer> porEtiqueta,
                           Map<String, Integer> porCorta, Set<String> cortasRepetidas) {
        if (!DNI.matcher(f.getDni()).matches()) {
            return "El DNI debe tener 8 dígitos.";
        }
        if (!vistos.add(f.getDni())) {
            return "El DNI está repetido en el archivo.";
        }
        if (f.getApellidos().isBlank() || f.getNombres().isBlank()) {
            return "Apellidos y nombres son obligatorios.";
        }
        if (f.getApellidos().length() > 80 || f.getNombres().length() > 80) {
            return "Apellidos o nombres superan los 80 caracteres.";
        }
        LocalDate nac = fecha(fecha);
        if (nac == null) {
            return "Fecha de nacimiento no válida (usa dd/mm/aaaa).";
        }
        if (!nac.isBefore(LocalDate.now()) || nac.isBefore(LocalDate.now().minusYears(30))) {
            return "La fecha de nacimiento no es razonable.";
        }
        f.setFechaNacimiento(nac);
        if (f.getTelefono() != null && !TELEFONO.matcher(f.getTelefono()).matches()) {
            return "El teléfono solo debe tener dígitos (7 a 15).";
        }
        if (f.getDireccion() != null && f.getDireccion().length() > 150) {
            return "La dirección supera los 150 caracteres.";
        }
        if (f.getApoderado() != null && f.getApoderado().length() > 120) {
            return "El apoderado supera los 120 caracteres.";
        }
        if (!f.getSeccionTexto().isBlank()) {
            String clave = normalizar(f.getSeccionTexto());
            Integer id = porEtiqueta.get(clave);
            if (id == null && !cortasRepetidas.contains(clave)) {
                id = porCorta.get(clave);
            }
            if (id == null) {
                return "La sección \"" + f.getSeccionTexto() + "\" no existe (ver hoja \"Secciones válidas\").";
            }
            f.setSeccionId(id);
        }
        return null;
    }

    // ------------------------------------------------------------------ Paso 2: ejecutar
    public ResultadoImportacionDTO ejecutar(List<FilaImportacionDTO> filas, int año) {
        ResultadoImportacionDTO r = new ResultadoImportacionDTO();
        for (FilaImportacionDTO f : filas) {
            if (!f.isLista()) {
                continue;
            }
            try {
                Estudiante e = new Estudiante();
                e.setDni(f.getDni());
                e.setApellidos(f.getApellidos());
                e.setNombres(f.getNombres());
                e.setFechaNacimiento(f.getFechaNacimiento());
                e.setDireccion(f.getDireccion());
                e.setApoderado(f.getApoderado());
                e.setTelefonoApoderado(f.getTelefono());
                estudiantes.guardarEstudiante(e);
                r.setCreados(r.getCreados() + 1);
                if (f.getSeccionId() != null) {
                    int id = estudianteDAO.buscarPorDni(f.getDni()).getId();
                    try {
                        matriculas.matricular(id, f.getSeccionId(), año, false, false, false,
                                "Importado desde Excel: completar expediente.");
                        r.setMatriculados(r.getMatriculados() + 1);
                    } catch (NegocioException ex) {
                        r.getAvisos().add("Fila " + f.getFila() + ": se creó el estudiante pero no se matriculó (" + ex.getMessage() + ")");
                    }
                }
            } catch (NegocioException ex) {
                r.getAvisos().add("Fila " + f.getFila() + ": " + ex.getMessage());
            }
        }
        return r;
    }

    // ------------------------------------------------------------------ Utilidades
    private static String celda(List<String> c, int i) {
        return i < c.size() && c.get(i) != null ? c.get(i).trim() : "";
    }

    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    /** Un DNI numérico en Excel pierde los ceros a la izquierda: se completan hasta 8 dígitos. */
    private static String dni(String valor) {
        String v = valor.replaceAll("\\s", "");
        return v.matches("\\d{1,7}") ? "0".repeat(8 - v.length()) + v : v;
    }

    private static LocalDate fecha(String v) {
        if (v == null || v.isBlank()) {
            return null;
        }
        for (String patron : new String[]{"yyyy-MM-dd", "d/M/yyyy", "d-M-yyyy"}) {
            try {
                return LocalDate.parse(v.trim(), DateTimeFormatter.ofPattern(patron));
            } catch (DateTimeParseException ignorar) {
                // se prueba el siguiente formato
            }
        }
        return null;
    }

    static String normalizar(String s) {
        String t = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return t.toLowerCase().replace("º", "°").replaceAll("\\s+", " ").trim();
    }
}
