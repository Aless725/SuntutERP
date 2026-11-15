<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="datos"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<p class="text-muted" style="max-width:760px">Centro de datos: carga información masiva desde Excel y descarga los reportes de la institución. Cada exportación respeta los permisos de tu rol.</p>

<div class="row g-3">
    <div class="col-lg-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">upload_file</span>Importar desde Excel</div>
            <div class="card-body">
                <div class="atajo-datos">
                    <div><strong>Estudiantes</strong><span>Carga masiva con plantilla, vista previa y validación; opcionalmente los matricula.</span></div>
                    <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}"><a class="btn btn-primary" href="${ctx}/estudiantes/importar"><span class="material-symbols-outlined" aria-hidden="true">upload_file</span>Importar</a></c:if>
                    <a class="btn btn-outline-secondary" href="${ctx}/estudiantes/importar/plantilla"><span class="material-symbols-outlined" aria-hidden="true">download</span>Plantilla</a>
                </div>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">download</span>Exportar a Excel</div>
            <div class="card-body">
                <c:if test="${permisos['ESTUDIANTES'] != null}"><div class="atajo-datos"><div><strong>Estudiantes</strong><span>Directorio completo (activos).</span></div><a class="btn btn-outline-secondary" href="${ctx}/estudiantes/exportar"><span class="material-symbols-outlined" aria-hidden="true">download</span>Excel</a></div></c:if>
                <c:if test="${permisos['REPORTES'] != null}">
                    <div class="atajo-datos"><div><strong>Reporte institucional</strong><span>Libro con resumen, estudiantes, matrículas, pagos y rendimiento.</span></div><a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/institucional"><span class="material-symbols-outlined" aria-hidden="true">table_view</span>Excel</a></div>
                    <div class="atajo-datos"><div><strong>Matrículas</strong><span>Con estado y control de expediente.</span></div><a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/matriculas"><span class="material-symbols-outlined" aria-hidden="true">download</span>Excel</a></div>
                </c:if>
                <c:if test="${permisos['PAGOS'] != null}"><div class="atajo-datos"><div><strong>Pagos</strong><span>Cobrados y pendientes del año.</span></div><a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/pagos"><span class="material-symbols-outlined" aria-hidden="true">download</span>Excel</a></div></c:if>
                <c:if test="${permisos['DOCENTES'] != null}"><div class="atajo-datos"><div><strong>Docentes</strong><span>Plana docente con especialidad y contacto.</span></div><a class="btn btn-outline-secondary" href="${ctx}/docentes/exportar"><span class="material-symbols-outlined" aria-hidden="true">download</span>Excel</a></div></c:if>
                <p class="small text-muted mb-0 mt-2">Las notas por sección se descargan desde Reportes → Libretas por sección; la asistencia, desde Asistencias → Reporte.</p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
