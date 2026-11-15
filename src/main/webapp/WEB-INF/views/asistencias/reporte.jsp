<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Reporte de asistencia"/>
<c:set var="nav" value="asistencias"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav no-imprimir" aria-label="Asistencias">
    <a href="${ctx}/asistencias">Registro diario</a>
    <a class="activo" href="${ctx}/asistencias/reporte">Reporte</a>
</nav>

<div class="card mb-3 no-imprimir">
    <div class="card-body">
        <form class="row g-3 align-items-end" method="get" action="${ctx}/asistencias/reporte">
            <div class="col-md-4">
                <label class="form-label" for="seccionId">Sección</label>
                <select class="form-select" id="seccionId" name="seccionId" required>
                    <option value="">Seleccione</option>
                    <c:forEach var="s" items="${secciones}"><option value="${s.id}" ${s.id == seccionId ? 'selected' : ''}><c:out value="${s.etiqueta}"/></option></c:forEach>
                </select>
            </div>
            <div class="col-6 col-md-2"><label class="form-label" for="desde">Desde</label><input class="form-control" type="date" id="desde" name="desde" value="${desde}" max="${hoy}" required></div>
            <div class="col-6 col-md-2"><label class="form-label" for="hasta">Hasta</label><input class="form-control" type="date" id="hasta" name="hasta" value="${hasta}" max="${hoy}" required></div>
            <div class="col-md-4 d-flex gap-2">
                <button class="btn btn-primary flex-fill" type="submit"><span class="material-symbols-outlined" aria-hidden="true">analytics</span>Ver reporte</button>
                <c:if test="${not empty r}">
                    <c:url var="urlX" value="/asistencias/exportar"><c:param name="seccionId" value="${seccionId}"/><c:param name="desde" value="${desde}"/><c:param name="hasta" value="${hasta}"/></c:url>
                    <a class="btn btn-outline-secondary" href="${urlX}" title="Exportar a Excel"><span class="material-symbols-outlined" aria-hidden="true">download</span>Excel</a>
                    <button class="btn btn-outline-secondary btn-icono" type="button" data-imprimir title="Imprimir" aria-label="Imprimir"><span class="material-symbols-outlined" aria-hidden="true">print</span></button>
                </c:if>
            </div>
        </form>
    </div>
</div>

<c:if test="${not empty r}">
    <div class="row g-3 mb-3">
        <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">percent</span>Asistencia general</div><div class="valor"><c:choose><c:when test="${not empty r.porcentajeGeneral}"><fmt:formatNumber value="${r.porcentajeGeneral}" maxFractionDigits="1"/>%</c:when><c:otherwise>—</c:otherwise></c:choose></div><div class="sub">${fn:length(r.fechas)} día(s) con registro</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">event_busy</span>Faltas</div><div class="valor">${r.totalFaltas}</div><div class="sub">${r.totalJustificadas} justificada(s)</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Tardanzas</div><div class="valor">${r.totalTardanzas}</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">warning</span>Alumnos en riesgo</div><div class="valor">${r.enRiesgo}</div><div class="sub">Menos de ${r.minimoPorcentaje}% o ${r.alertaFaltas}+ faltas</div></div></div>
    </div>

    <div class="card">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">grid_on</span>Del <c:out value="${r.desde}"/> al <c:out value="${r.hasta}"/></div>
        <div class="table-responsive">
            <table class="table table-hover align-middle matriz-asis">
                <thead>
                <tr>
                    <th>N°</th><th>Estudiante</th>
                    <c:forEach var="d" items="${r.fechas}"><th title="${d}">${d.dayOfMonth}/${d.monthValue}</th></c:forEach>
                    <th title="Presentes">P</th><th title="Tardanzas">T</th><th title="Faltas">F</th><th title="Justificadas">J</th><th>% asist.</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="f" items="${r.filas}" varStatus="st">
                    <tr class="${f.enRiesgo ? 'riesgo' : ''}">
                        <td>${st.count}</td>
                        <td class="nombre"><c:out value="${f.estudiante}"/><c:if test="${f.enRiesgo}"><span class="falta">En riesgo</span></c:if></td>
                        <c:forEach var="m" items="${f.marcas}"><td><c:if test="${not empty m}"><span class="marca-asis m-${m}"><c:out value="${m}"/></span></c:if></td></c:forEach>
                        <td>${f.presentes}</td><td>${f.tardanzas}</td><td>${f.faltas}</td><td>${f.justificadas}</td>
                        <td><c:choose><c:when test="${not empty f.porcentaje}"><span class="pct-asis ${f.porcentaje < r.minimoPorcentaje ? 'bajo' : ''}"><fmt:formatNumber value="${f.porcentaje}" maxFractionDigits="0"/>%</span></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty r.filas}"><tr><td colspan="${fn:length(r.fechas) + 7}" class="tabla-vacia">No hay alumnos matriculados en esta sección.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
    <c:if test="${empty r.fechas and not empty r.filas}"><p class="text-muted mt-3">No hay asistencia registrada en este rango de fechas.</p></c:if>
</c:if>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
