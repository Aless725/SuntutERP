package com.suntur.service.datos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.suntur.dto.docente.DocenteDTO;
import com.suntur.dto.estudiante.EstudianteListaDTO;
import com.suntur.dto.evaluacion.BoletaDTO;
import com.suntur.dto.evaluacion.BoletaFilaDTO;
import com.suntur.dto.finanzas.PagoDTO;
import com.suntur.dto.matricula.MatriculaDTO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.dto.reporte.ResumenDTO;
import com.suntur.service.academico.AñoLectivoService;
import com.suntur.service.configuracion.ConfiguracionService;
import com.suntur.service.docente.DocenteService;
import com.suntur.service.estudiante.EstudianteService;
import com.suntur.service.evaluacion.NotaService;
import com.suntur.service.finanzas.PagoService;
import com.suntur.service.matricula.MatriculaService;
import com.suntur.service.reporte.ReporteService;
import com.suntur.util.LibroExcel;

/** Reportes en Excel (.xlsx) con el nombre de la institución en el encabezado. */
@Service
public class ExportacionService {

    private final EstudianteService estudiantes;
    private final MatriculaService matriculas;
    private final PagoService pagos;
    private final NotaService notas;
    private final ReporteService reportes;
    private final DocenteService docentes;
    private final ConfiguracionService configuracion;
    private final AñoLectivoService años;

    public ExportacionService(EstudianteService estudiantes, MatriculaService matriculas, PagoService pagos,
                              NotaService notas, ReporteService reportes, DocenteService docentes,
                              ConfiguracionService configuracion, AñoLectivoService años) {
        this.estudiantes = estudiantes;
        this.matriculas = matriculas;
        this.pagos = pagos;
        this.notas = notas;
        this.reportes = reportes;
        this.docentes = docentes;
        this.configuracion = configuracion;
        this.años = años;
    }

    private String ie() {
        return configuracion.texto(ConfiguracionService.IE_NOMBRE);
    }

    private String pie(String detalle) {
        return detalle + " · Generado el " + LibroExcel.fecha(LocalDate.now());
    }

    private static List<Object> fila(Object... v) {
        return new ArrayList<>(Arrays.asList(v));
    }

    // ------------------------------------------------------------------ Hojas reutilizables
    private LibroExcel hojaEstudiantes(LibroExcel l, List<EstudianteListaDTO> lista) {
        List<List<Object>> filas = new ArrayList<>();
        for (EstudianteListaDTO e : lista) {
            filas.add(fila(e.getDni(), e.getApellidos(), e.getNombres(), e.getSeccion() == null ? "Sin matrícula" : e.getSeccion(),
                    e.getApoderado(), e.getTelefonoApoderado(), e.getEstado()));
        }
        return l.hoja("Estudiantes", ie() + " · Estudiantes", pie(filas.size() + " registro(s)"),
                List.of("DNI", "Apellidos", "Nombres", "Sección", "Apoderado", "Teléfono apoderado", "Estado"), filas);
    }

    private LibroExcel hojaMatriculas(LibroExcel l, int año) {
        List<List<Object>> filas = new ArrayList<>();
        for (MatriculaDTO m : matriculas.listarMatriculas(año)) {
            filas.add(fila(m.getDni(), m.getEstudiante(), m.getSeccion(), m.getEstado(), m.getFecha(),
                    m.isDocDni(), m.isDocPartida(), m.isDocCertificado(), m.getApoderado(), m.getTelefonoApoderado(),
                    m.getObservacion()));
        }
        return l.hoja("Matrículas " + año, ie() + " · Matrículas " + año, pie(filas.size() + " registro(s)"),
                List.of("DNI", "Estudiante", "Sección", "Estado", "Fecha", "DNI entregado", "Partida entregada",
                        "Certificado entregado", "Apoderado", "Teléfono", "Observación"), filas);
    }

    private LibroExcel hojaPagos(LibroExcel l, int año) {
        List<List<Object>> filas = new ArrayList<>();
        for (PagoDTO p : pagos.listarPagos(año, "")) {
            filas.add(fila(p.getEstudiante(), p.getSeccion(), p.getActividad(), p.getMonto(), p.getEstado(), p.getFechaPago()));
        }
        return l.hoja("Pagos " + año, ie() + " · Pagos " + año, pie(filas.size() + " registro(s)"),
                List.of("Estudiante", "Sección", "Actividad", "Monto (S/)", "Estado", "Fecha de pago"), filas);
    }

    // ------------------------------------------------------------------ Exportaciones
    public byte[] estudiantes(List<EstudianteListaDTO> lista) {
        return hojaEstudiantes(new LibroExcel(), lista).bytes();
    }

    public byte[] matriculas(int año) {
        return hojaMatriculas(new LibroExcel(), año).bytes();
    }

    public byte[] pagos(int año) {
        return hojaPagos(new LibroExcel(), año).bytes();
    }

    public byte[] docentes(String texto, String estado) {
        List<List<Object>> filas = new ArrayList<>();
        for (DocenteDTO d : docentes.listarDocentes(texto, estado)) {
            filas.add(fila(d.getDni(), d.getApellidos(), d.getNombres(), d.getEspecialidad(), d.getCorreo(), d.getTelefono(),
                    d.getFechaIngreso(), d.getNumSecciones(), d.isActivo() ? "Activo" : "Inactivo"));
        }
        return new LibroExcel().hoja("Docentes", ie() + " · Docentes", pie(filas.size() + " registro(s)"),
                List.of("DNI", "Apellidos", "Nombres", "Especialidad", "Correo", "Teléfono", "Ingreso", "Secciones", "Estado"),
                filas).bytes();
    }

    /** Notas finales por bimestre de todos los alumnos de una sección (un curso por columna). */
    public byte[] notasSeccion(int seccionId, int año) {
        List<BoletaDTO> boletas = new ArrayList<>();
        for (MatriculaDTO m : matriculas.listarMatriculas(año)) {
            if (m.getSeccionId() == seccionId && !m.isAnulada()) {
                boletas.add(notas.boleta(m.getId()));
            }
        }
        boletas.sort(Comparator.comparing(b -> b.getMatricula().getEstudiante()));
        List<String> cursos = new ArrayList<>();
        for (BoletaDTO b : boletas) {
            for (BoletaFilaDTO f : b.getFilas()) {
                if (!cursos.contains(f.getCurso())) {
                    cursos.add(f.getCurso());
                }
            }
        }
        List<String> cab = new ArrayList<>(List.of("N°", "DNI", "Estudiante"));
        for (String c : cursos) {
            cab.add(c);
        }
        cab.add("Promedio general");
        List<List<Object>> filas = new ArrayList<>();
        int n = 1;
        for (BoletaDTO b : boletas) {
            List<Object> f = fila(n++, b.getMatricula().getDni(), b.getMatricula().getEstudiante());
            for (String c : cursos) {
                Object v = "";
                for (BoletaFilaDTO bf : b.getFilas()) {
                    if (bf.getCurso().equals(c) && bf.getPromedio() != null) {
                        v = Math.round(bf.getPromedio() * 10) / 10.0;
                    }
                }
                f.add(v);
            }
            f.add(b.getPromedioGeneral() == null ? "" : (Object) (Math.round(b.getPromedioGeneral() * 10) / 10.0));
            filas.add(f);
        }
        String sec = boletas.isEmpty() ? "" : boletas.get(0).getMatricula().getSeccion();
        return new LibroExcel().hoja("Notas", ie() + " · Registro de notas " + año + " · " + sec,
                pie(filas.size() + " estudiante(s) · promedio de los bimestres cerrados"), cab, filas).bytes();
    }

    /** Libro institucional de varias hojas: resumen, estudiantes, matrículas, pagos y rendimiento por sección. */
    public byte[] institucional(int año, Set<Integer> permitidas, boolean verPagos) {
        ResumenDTO r = reportes.resumen(año);
        LibroExcel l = new LibroExcel();
        List<List<Object>> res = new ArrayList<>();
        res.add(fila("Estudiantes activos", r.getEstudiantes()));
        res.add(fila("Matrículas " + año, r.getMatriculas()));
        res.add(fila("Matrículas en revisión", r.getMatriculasEnRevision()));
        res.add(fila("Matrículas observadas", r.getMatriculasObservadas()));
        res.add(fila("Expedientes incompletos", r.getExpedientesIncompletos()));
        if (verPagos) {
            res.add(fila("Pagos cobrados (S/)", r.getPagosCobrados()));
            res.add(fila("Pagos por cobrar (S/)", r.getPagosPendientes()));
        }
        l.hoja("Resumen", ie() + " · Reporte institucional " + año, pie("Indicadores generales"),
                List.of("Indicador", "Valor"), res);
        hojaEstudiantes(l, estudiantes.buscarEstudiantes("", "ACTIVO", año, null, null, permitidas));
        hojaMatriculas(l, año);
        if (verPagos) {
            hojaPagos(l, año);
        }
        List<List<Object>> rend = new ArrayList<>();
        for (PromedioSeccionDTO p : reportes.promediosPorSeccion(año)) {
            rend.add(fila(p.getSeccion(), p.getAlumnos(), p.getPromedio() == null ? "" : (Object) (Math.round(p.getPromedio() * 10) / 10.0)));
        }
        l.hoja("Rendimiento", ie() + " · Rendimiento por sección " + año, pie("Promedio de notas registradas"),
                List.of("Sección", "Alumnos", "Promedio"), rend);
        return l.bytes();
    }

    public int añoActual() {
        return años.añoActual();
    }
}
