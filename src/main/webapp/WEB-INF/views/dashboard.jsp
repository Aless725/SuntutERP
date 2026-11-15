<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Tablero"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:if test="${alcanceTotal}">
<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
        <div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">school</span>Estudiantes activos</div><div class="valor"><c:out value="${resumen.estudiantes}"/></div></div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Matrículas <c:out value="${anioActual}"/></div><div class="valor"><c:out value="${resumen.matriculas}"/></div></div>
    </div>
    <c:if test="${permisos['PAGOS'] != null}">
        <div class="col-6 col-lg-3">
            <div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">payments</span>Cobrado en actividades</div><div class="valor">S/ <fmt:formatNumber value="${resumen.pagosCobrados}" pattern="#,##0.00"/></div></div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Por cobrar (<c:out value="${resumen.pagosPendientesCantidad}"/> pagos)</div><div class="valor">S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/></div></div>
        </div>
    </c:if>
</div>
</c:if>

<div class="row g-3">
    <div class="col-lg-5">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">event_available</span>Asistencia de hoy</div>
            <div class="card-body">
                <c:if test="${alcanceTotal}">
                <div class="row g-2">
                    <div class="col-4"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">check_circle</span>Presentes</div><div class="valor"><c:out value="${resumen.presentesHoy}"/></div></div></div>
                    <div class="col-4"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Tardanzas</div><div class="valor"><c:out value="${resumen.tardanzasHoy}"/></div></div></div>
                    <div class="col-4"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">cancel</span>Faltas</div><div class="valor"><c:out value="${resumen.faltasHoy}"/></div></div></div>
                </div>
                </c:if>
                <c:if test="${!alcanceTotal}"><p class="text-muted mb-0">Registra la asistencia de tus secciones asignadas.</p></c:if>
                <c:if test="${permisos['ASISTENCIAS'] != null}"><a class="btn btn-primary mt-3" href="${ctx}/asistencias"><span class="material-symbols-outlined" aria-hidden="true">edit_calendar</span>Registrar asistencia</a></c:if>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">bar_chart</span>Promedio de notas por sección</div>
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead><tr><th>Sección</th><th class="text-end">Alumnos</th><th class="text-end">Promedio</th></tr></thead>
                    <tbody>
                    <c:forEach var="p" items="${promedios}">
                        <tr>
                            <td><c:out value="${p.seccion}"/></td>
                            <td class="text-end"><c:out value="${p.alumnos}"/></td>
                            <td class="text-end">
                                <c:choose>
                                    <c:when test="${not empty p.promedio}"><fmt:formatNumber value="${p.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when>
                                    <c:otherwise>&mdash;</c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty promedios}"><tr><td colspan="3" class="tabla-vacia">Aún no hay matrículas para mostrar.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
