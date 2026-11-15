package com.suntur.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.suntur.dao.ReporteDAO;
import com.suntur.dto.PromedioSeccionDTO;
import com.suntur.dto.ResumenDTO;

/** Reportes y resúmenes del tablero. */
@Service
public class ReporteService {

    private final ReporteDAO reporteDAO;

    public ReporteService(ReporteDAO reporteDAO) {
        this.reporteDAO = reporteDAO;
    }

    public ResumenDTO resumen(int anio) {
        return reporteDAO.resumen(anio, LocalDate.now());
    }

    public List<PromedioSeccionDTO> promediosPorSeccion(int anio) {
        return reporteDAO.promediosPorSeccion(anio);
    }

}
