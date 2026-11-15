package com.suntur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.suntur.dto.datos.FilaImportacionDTO;
import com.suntur.dto.datos.ResultadoImportacionDTO;
import com.suntur.exception.NegocioException;
import com.suntur.facade.SunturFacade;
import com.suntur.service.datos.ExportacionService;
import com.suntur.service.datos.ImportacionEstudiantesService;
import com.suntur.util.LibroExcel;

/** Importación masiva desde Excel y exportación de reportes. */
@SpringBootTest
@ActiveProfiles("h2")
class DatosExcelTest {

    @Autowired
    private ImportacionEstudiantesService importacion;
    @Autowired
    private ExportacionService exportacion;
    @Autowired
    private SunturFacade facade;

    private static byte[] archivo(List<List<String>> filas) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet h = wb.createSheet("Estudiantes");
            for (int i = 0; i < filas.size(); i++) {
                var r = h.createRow(i);
                for (int j = 0; j < filas.get(i).size(); j++) {
                    r.createCell(j).setCellValue(filas.get(i).get(j));
                }
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    @Test
    void plantillaSeAbreYTieneLasHojas() throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(importacion.plantilla()))) {
            assertEquals(3, wb.getNumberOfSheets());
            assertEquals("Estudiantes", wb.getSheetAt(0).getSheetName());
        }
    }

    @Test
    void importaValidaYReportaErrores() throws Exception {
        String sec = facade.listarSecciones().get(0).getEtiqueta();
        byte[] xlsx = archivo(List.of(
                List.of("DNI *", "Apellidos *", "Nombres *", "Fecha", "Dirección", "Apoderado", "Tel", "Sección"),
                List.of("70000001", "Quispe Huamán", "Ana", "15/03/2015", "Av. Lima 1", "Rosa", "987654321", sec),
                List.of("70000002", "Pérez", "Luis", "2014-07-01", "", "", "", ""),
                List.of("123", "Sin dni", "X", "15/03/2015"),
                List.of("70000001", "Repetido", "Y", "15/03/2015"),
                List.of("70000003", "Fecha mala", "Z", "31/31/2015"),
                List.of("70000004", "Sección mala", "W", "15/03/2015", "", "", "", "Inexistente 9° Z"),
                List.of("", "", "", "")));

        List<FilaImportacionDTO> filas = importacion.analizar(new ByteArrayInputStream(xlsx));
        assertEquals(6, filas.size(), "la fila vacía se ignora");
        assertTrue(filas.get(0).isLista());
        assertEquals(Integer.valueOf(facade.listarSecciones().get(0).getId()), filas.get(0).getSeccionId());
        assertTrue(filas.get(1).isLista());
        assertTrue(filas.get(2).isLista(), "un DNI numérico sin ceros iniciales se completa a 8 dígitos");
        assertTrue(filas.get(3).isError() && filas.get(3).getMensaje().contains("repetido"));
        assertTrue(filas.get(4).isError());
        assertTrue(filas.get(5).isError() && filas.get(5).getMensaje().contains("no existe"));

        ResultadoImportacionDTO r = importacion.ejecutar(filas, facade.añoActual());
        assertTrue(r.getCreados() >= 2);
        assertEquals(1, r.getMatriculados());

        // Reimportar los mismos: ahora existen y se omiten
        List<FilaImportacionDTO> otra = importacion.analizar(new ByteArrayInputStream(xlsx));
        assertTrue(otra.get(0).isExiste());
    }

    @Test
    void rechazaArchivoQueNoEsLaPlantilla() throws Exception {
        byte[] xlsx = archivo(List.of(List.of("Otra cosa", "x"), List.of("1", "2")));
        assertThrows(NegocioException.class, () -> importacion.analizar(new ByteArrayInputStream(xlsx)));
        assertThrows(NegocioException.class, () -> importacion.analizar(new ByteArrayInputStream(new byte[]{1, 2, 3})));
    }

    @Test
    void exportaReportesComoExcelValido() throws Exception {
        int año = facade.añoActual();
        for (byte[] b : new byte[][]{exportacion.matriculas(año), exportacion.pagos(año), exportacion.docentes("", ""),
                exportacion.institucional(año, Set.of(), true), exportacion.estudiantes(List.of())}) {
            try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(b))) {
                assertTrue(wb.getNumberOfSheets() >= 1);
            }
        }
        List<List<String>> leido = LibroExcel.leer(new ByteArrayInputStream(exportacion.matriculas(año)));
        assertTrue(leido.stream().anyMatch(f -> f.contains("DNI")), "la cabecera se puede volver a leer");
        assertEquals(LocalDate.now().getYear() >= 2024, true);
    }
}
