<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Reportes e informes"/>
<c:set var="nav" value="reportes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="d-flex flex-wrap align-items-center gap-2 mb-3 no-imprimir">
    <button type="button" class="btn btn-primary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir</button>
    <a class="btn btn-outline-secondary" href="${ctx}/reportes/libretas"><span class="material-symbols-outlined" aria-hidden="true">menu_book</span>Libretas por sección</a>
    <a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/institucional"><span class="material-symbols-outlined" aria-hidden="true">table_view</span>Reporte institucional (Excel)</a>
    <a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/matriculas"><span class="material-symbols-outlined" aria-hidden="true">download</span>Matrículas (Excel)</a>
    <c:if test="${permisos['PAGOS'] != null}"><a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/pagos"><span class="material-symbols-outlined" aria-hidden="true">download</span>Pagos (Excel)</a></c:if>

    <form class="ms-auto d-flex align-items-center gap-2" method="get" action="${ctx}/reportes" data-autosubmit>
        <label class="form-label mb-0 text-muted" for="tam">Filas por página</label>
        <select class="form-select" id="tam" name="tam" style="width:auto">
            <c:forEach var="op" items="${[10, 20, 30]}"><option value="${op}" ${tam == op ? 'selected' : ''}>${op}</option></c:forEach>
        </select>
    </form>
</div>

<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">school</span>Estudiantes activos</div><div class="valor"><c:out value="${resumen.estudiantes}"/></div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Matrículas <c:out value="${anioActual}"/></div><div class="valor"><c:out value="${resumen.matriculas}"/></div></div></div>
    <c:if test="${permisos['PAGOS'] != null}">
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">payments</span>Cobrado</div><div class="valor">S/ <fmt:formatNumber value="${resumen.pagosCobrados}" pattern="#,##0.00"/></div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Por cobrar</div><div class="valor">S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/></div></div></div>
    </c:if>
</div>

<div class="card mb-4" id="rendimiento">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">bar_chart</span>Rendimiento por sección</div>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Sección</th><th class="text-end">Alumnos</th><th class="text-end">Promedio</th></tr></thead>
            <tbody>
            <c:forEach var="p" items="${rendimiento.items}">
                <tr>
                    <td><c:out value="${p.seccion}"/></td>
                    <td class="text-end"><c:out value="${p.alumnos}"/></td>
                    <td class="text-end"><c:choose>
                        <c:when test="${not empty p.promedio}"><fmt:formatNumber value="${p.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when>
                        <c:otherwise>&mdash;</c:otherwise></c:choose></td>
                </tr>
            </c:forEach>
            <c:if test="${rendimiento.vacia}"><tr><td colspan="3" class="tabla-vacia">Sin datos.</td></tr></c:if>
            </tbody>
        </table>
    </div>
    <c:set var="pg" value="${rendimiento}"/><c:set var="pgParam" value="pS"/><c:set var="pgAncla" value="rendimiento"/>
    <%@ include file="/WEB-INF/views/fragments/paginador.jspf" %>
</div>

<div class="card mb-4" id="boletas">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">description</span>Boletas de notas por estudiante</div>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>DNI</th><th>Estudiante</th><th>Sección</th><th>Estado</th><th class="text-end no-imprimir">Boleta</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${boletas.items}">
                <tr>
                    <td><c:out value="${m.dni}"/></td>
                    <td><c:out value="${m.estudiante}"/></td>
                    <td><c:out value="${m.seccion}"/></td>
                    <td><span class="etiqueta-estado e-${fn:toLowerCase(m.estado)}"><c:out value="${m.estado}"/></span></td>
                    <td class="text-end no-imprimir"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/reportes/boleta/${m.id}"><span class="material-symbols-outlined" aria-hidden="true">description</span>Ver boleta</a></td>
                </tr>
            </c:forEach>
            <c:if test="${boletas.vacia}"><tr><td colspan="5" class="tabla-vacia">Sin matrículas.</td></tr></c:if>
            </tbody>
        </table>
    </div>
    <c:set var="pg" value="${boletas}"/><c:set var="pgParam" value="pB"/><c:set var="pgAncla" value="boletas"/>
    <%@ include file="/WEB-INF/views/fragments/paginador.jspf" %>
</div>

<c:if test="${permisos['PAGOS'] != null}">
    <div class="card" id="pagos">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Pagos pendientes</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead><tr><th>Estudiante</th><th>Sección</th><th>Actividad</th><th class="text-end">Monto (S/)</th></tr></thead>
                <tbody>
                <c:forEach var="p" items="${pagosPend.items}">
                    <tr>
                        <td><c:out value="${p.estudiante}"/></td>
                        <td><c:out value="${p.seccion}"/></td>
                        <td><c:out value="${p.actividad}"/></td>
                        <td class="text-end"><fmt:formatNumber value="${p.monto}" pattern="#,##0.00"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${pagosPend.vacia}"><tr><td colspan="4" class="tabla-vacia">No hay pagos pendientes.</td></tr></c:if>
                </tbody>
            </table>
        </div>
        <c:set var="pg" value="${pagosPend}"/><c:set var="pgParam" value="pP"/><c:set var="pgAncla" value="pagos"/>
        <%@ include file="/WEB-INF/views/fragments/paginador.jspf" %>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
