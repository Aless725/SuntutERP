package com.suntur.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Utilidad para crear y leer libros de Excel (.xlsx) con la identidad visual de Suntur:
 * cabecera guinda, filtros, fila fija y anchos automáticos. Los textos se escriben siempre como texto
 * (nunca como fórmula), por lo que un valor como "=1+1" no se ejecuta al abrir el archivo.
 */
public final class LibroExcel {

    public static final String TIPO_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final byte[] GUINDA = {(byte) 0x80, 0x00, 0x20};
    private static final byte[] CREMA = {(byte) 0xFA, (byte) 0xF6, (byte) 0xF4};
    private static final byte[] ORO = {(byte) 0xFF, (byte) 0xF6, (byte) 0xCC};
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final XSSFWorkbook libro = new XSSFWorkbook();
    private final CellStyle estCabecera;
    private final CellStyle estTitulo;
    private final CellStyle estSubtitulo;
    private final CellStyle estTexto;
    private final CellStyle estEntero;
    private final CellStyle estDecimal;
    private final CellStyle estFecha;
    private final CellStyle estNota;

    public LibroExcel() {
        Font blanca = libro.createFont();
        blanca.setBold(true);
        blanca.setColor(IndexedColors.WHITE.getIndex());
        estCabecera = base(true);
        ((XSSFCellStyle) estCabecera).setFillForegroundColor(new XSSFColor(GUINDA, null));
        estCabecera.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
        estCabecera.setFont(blanca);
        estCabecera.setVerticalAlignment(VerticalAlignment.CENTER);
        estCabecera.setWrapText(true);

        Font grande = libro.createFont();
        grande.setBold(true);
        grande.setFontHeightInPoints((short) 14);
        estTitulo = libro.createCellStyle();
        estTitulo.setFont(grande);
        Font gris = libro.createFont();
        gris.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        estSubtitulo = libro.createCellStyle();
        estSubtitulo.setFont(gris);

        estTexto = base(false);
        estEntero = base(false);
        estEntero.setDataFormat(libro.createDataFormat().getFormat("0"));
        estEntero.setAlignment(HorizontalAlignment.RIGHT);
        estDecimal = base(false);
        estDecimal.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
        estFecha = base(false);
        estFecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy"));
        estFecha.setAlignment(HorizontalAlignment.CENTER);
        estNota = base(false);
        estNota.setAlignment(HorizontalAlignment.CENTER);
    }

    private CellStyle base(boolean cabecera) {
        CellStyle s = libro.createCellStyle();
        BorderStyle b = BorderStyle.THIN;
        s.setBorderBottom(b);
        s.setBorderTop(b);
        s.setBorderLeft(b);
        s.setBorderRight(b);
        short gris = IndexedColors.GREY_25_PERCENT.getIndex();
        s.setBottomBorderColor(gris);
        s.setTopBorderColor(gris);
        s.setLeftBorderColor(gris);
        s.setRightBorderColor(gris);
        return s;
    }

    /** Hoja con título, subtítulo opcional, cabecera y filas. Devuelve este mismo libro para encadenar. */
    public LibroExcel hoja(String nombre, String titulo, String subtitulo, List<String> cabeceras, List<List<Object>> filas) {
        Sheet h = libro.createSheet(nombreSeguro(nombre));
        int r = 0;
        if (titulo != null) {
            Row fila = h.createRow(r++);
            Cell c = fila.createCell(0);
            c.setCellValue(titulo);
            c.setCellStyle(estTitulo);
            fila.setHeightInPoints(22);
        }
        if (subtitulo != null) {
            Cell c = h.createRow(r++).createCell(0);
            c.setCellValue(subtitulo);
            c.setCellStyle(estSubtitulo);
        }
        if (titulo != null || subtitulo != null) {
            r++;
        }
        int filaCab = r;
        Row cab = h.createRow(r++);
        cab.setHeightInPoints(24);
        for (int i = 0; i < cabeceras.size(); i++) {
            Cell c = cab.createCell(i);
            c.setCellValue(cabeceras.get(i));
            c.setCellStyle(estCabecera);
        }
        for (List<Object> datos : filas) {
            Row fila = h.createRow(r++);
            for (int i = 0; i < datos.size(); i++) {
                escribir(fila.createCell(i), datos.get(i));
            }
        }
        for (int i = 0; i < cabeceras.size(); i++) {
            h.autoSizeColumn(i);
            int ancho = h.getColumnWidth(i);
            h.setColumnWidth(i, Math.min(Math.max(ancho + 1024, 3000), 14000));
        }
        h.createFreezePane(0, filaCab + 1);
        if (!filas.isEmpty()) {
            h.setAutoFilter(new CellRangeAddress(filaCab, r - 1, 0, Math.max(cabeceras.size() - 1, 0)));
        }
        return this;
    }

    /** Hoja de texto libre (instrucciones): una columna ancha con una línea por fila. */
    public LibroExcel hojaTexto(String nombre, String titulo, List<String> lineas) {
        Sheet h = libro.createSheet(nombreSeguro(nombre));
        Row t = h.createRow(0);
        Cell c = t.createCell(0);
        c.setCellValue(titulo);
        c.setCellStyle(estTitulo);
        int r = 2;
        CellStyle ajustado = libro.createCellStyle();
        ajustado.setWrapText(true);
        ajustado.setVerticalAlignment(VerticalAlignment.TOP);
        for (String l : lineas) {
            Cell x = h.createRow(r++).createCell(0);
            x.setCellValue(l);
            x.setCellStyle(ajustado);
        }
        h.setColumnWidth(0, 110 * 256);
        return this;
    }

    private void escribir(Cell c, Object v) {
        if (v == null) {
            c.setCellStyle(estTexto);
        } else if (v instanceof Integer || v instanceof Long || v instanceof Short) {
            c.setCellValue(((Number) v).doubleValue());
            c.setCellStyle(estEntero);
        } else if (v instanceof BigDecimal || v instanceof Double || v instanceof Float) {
            c.setCellValue(((Number) v).doubleValue());
            c.setCellStyle(estDecimal);
        } else if (v instanceof LocalDate d) {
            c.setCellValue(java.sql.Date.valueOf(d));
            c.setCellStyle(estFecha);
        } else if (v instanceof LocalDateTime d) {
            c.setCellValue(d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            c.setCellStyle(estTexto);
        } else if (v instanceof Boolean b) {
            c.setCellValue(b ? "Sí" : "No");
            c.setCellStyle(estNota);
        } else {
            String s = v.toString();
            c.setCellValue(s);
            c.setCellStyle(s.length() <= 2 ? estNota : estTexto);
        }
    }

    private static String nombreSeguro(String n) {
        String s = n.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        return s.length() > 31 ? s.substring(0, 31) : s;
    }

    public byte[] bytes() {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            libro.write(out);
            libro.close();
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String fecha(LocalDate d) {
        return d == null ? "" : d.format(FECHA);
    }

    // ------------------------------------------------------------------ Lectura
    /**
     * Lee la primera hoja como lista de filas de texto (las celdas vacías llegan como ""). Las fechas se
     * devuelven en formato ISO (yyyy-MM-dd) y los números enteros sin decimales.
     */
    public static List<List<String>> leer(InputStream in) throws IOException {
        List<List<String>> filas = new ArrayList<>();
        DataFormatter formato = new DataFormatter();
        try (Workbook wb = WorkbookFactory.create(in)) {
            Sheet h = wb.getSheetAt(0);
            int ultima = h.getLastRowNum();
            for (int i = 0; i <= ultima; i++) {
                Row r = h.getRow(i);
                List<String> datos = new ArrayList<>();
                if (r != null) {
                    int fin = Math.max(r.getLastCellNum(), 0);
                    for (int j = 0; j < fin; j++) {
                        datos.add(valor(r.getCell(j), formato));
                    }
                }
                filas.add(datos);
            }
        }
        return filas;
    }

    private static String valor(Cell c, DataFormatter formato) {
        if (c == null) {
            return "";
        }
        CellType t = c.getCellType() == CellType.FORMULA ? c.getCachedFormulaResultType() : c.getCellType();
        if (t == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(c)) {
                return c.getLocalDateTimeCellValue().toLocalDate().toString();
            }
            double d = c.getNumericCellValue();
            return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
        }
        return formato.formatCellValue(c).trim();
    }
}
