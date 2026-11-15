package com.suntur.service.reporte;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.reporte.ReporteDAO;
import com.suntur.dto.reporte.PromedioSeccionDTO;
import com.suntur.dto.reporte.ResumenDTO;

/** Reportes y resúmenes del tablero. */
@Service
public class ReporteService {

    private final ReporteDAO reporteDAO;

    public ReporteService(ReporteDAO reporteDAO) {
        this.reporteDAO = reporteDAO;
    }

    public ResumenDTO resumen(int año) {
        return reporteDAO.resumen(año, LocalDate.now());
    }

    public List<PromedioSeccionDTO> promediosPorSeccion(int año) {
        return reporteDAO.promediosPorSeccion(año);
    }

}
