<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Promoción masiva"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card mb-3">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">trending_up</span>Ratificación y promoción al nuevo año lectivo</div>
    <div class="card-body">
        <p class="text-muted small">Pasa automáticamente de grado a los <strong>aprobados</strong> (promedio de notas ≥ 11) y ratifica en el mismo grado a los desaprobados.
            Primaria 6° pasa a Secundaria 1° y Secundaria 5° egresa. Cada alumno va a la misma letra de sección si hay vacantes; si no, a la sección del grado con más cupo.</p>
        <form class="row g-3 align-items-end" method="get" action="${ctx}/matriculas/promocion/nueva">
            <input type="hidden" name="enviado" value="1">
            <div class="col-6 col-md-3">
                <label class="form-label" for="origen">Año de origen</label>
                <select class="form-select" id="origen" name="origen">
                    <c:forEach var="a" items="${anios}"><option value="${a.anio}" ${a.anio == origen ? 'selected' : ''}>${a.anio}</option></c:forEach>
                </select>
            </div>
            <div class="col-6 col-md-3">
                <label class="form-label" for="destino">Año de destino</label>
                <select class="form-select" id="destino" name="destino">
                    <c:forEach var="a" items="${anios}"><option value="${a.anio}" ${a.anio == destino ? 'selected' : ''}>${a.anio}<c:if test="${not a.abierto}"> · cerrado</c:if></option></c:forEach>
                </select>
            </div>
            <div class="col-12 col-md-4">
                <div class="form-check form-switch mb-2">
                    <input class="form-check-input" type="checkbox" role="switch" id="ratificar" name="ratificar" value="true" ${ratificar ? 'checked' : ''}>
                    <label class="form-check-label" for="ratificar">Ratificar a desaprobados en el mismo grado</label>
                </div>
            </div>
            <div class="col-12 col-md-2">
                <button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">visibility</span>Vista previa</button>
            </div>
        </form>
        <c:if test="${empty anios or fn:length(anios) < 2}">
            <div class="aviso aviso-error mt-3 mb-0" role="alert"><span class="material-symbols-outlined" aria-hidden="true">info</span>
                <span>Primero abre el nuevo año en <a href="${ctx}/academico/anios">Estructura académica → Años lectivos</a>.</span></div>
        </c:if>
    </div>
</div>

<c:if test="${not empty filas}">
    <div class="row g-3 mb-3">
        <div class="col-6 col-md-3"><div class="mini-stat"><div class="valor">${nPromueven}</div><div class="nombre">Pasan de grado</div></div></div>
        <div class="col-6 col-md-3"><div class="mini-stat"><div class="valor">${nRatifican}</div><div class="nombre">Ratifican grado</div></div></div>
        <div class="col-6 col-md-3"><div class="mini-stat"><div class="valor">${nEgresan}</div><div class="nombre">Egresan</div></div></div>
        <div class="col-6 col-md-3"><div class="mini-stat"><div class="valor">${nOmitidos}</div><div class="nombre">Requieren atención</div></div></div>
    </div>

    <div class="card mb-3">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead><tr><th>Estudiante</th><th>Sección origen (${origen})</th><th class="text-center">Promedio</th><th>Resultado</th><th>Sección destino (${destino})</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td><c:out value="${f.estudiante}"/><span class="sub-dato">DNI <c:out value="${f.dni}"/></span></td>
                        <td><c:out value="${f.seccionOrigen}"/></td>
                        <td class="text-center ${not empty f.promedio and f.promedio < 11 ? 'nota-baja' : ''}"><c:choose><c:when test="${empty f.promedio}">—</c:when><c:otherwise><fmt:formatNumber value="${f.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:otherwise></c:choose></td>
                        <td>
                            <c:choose>
                                <c:when test="${f.accion == 'PROMUEVE'}"><span class="etiqueta-estado e-activa">Pasa de grado</span></c:when>
                                <c:when test="${f.accion == 'RATIFICA'}"><span class="etiqueta-estado e-en_revision">Ratifica grado</span></c:when>
                                <c:when test="${f.accion == 'EGRESA'}"><span class="etiqueta-estado e-pendiente">Egresa</span></c:when>
                                <c:when test="${f.accion == 'YA_MATRICULADO'}"><span class="etiqueta-estado e-pendiente">Ya matriculado</span></c:when>
                                <c:when test="${f.accion == 'SIN_NOTAS'}"><span class="etiqueta-estado e-observada">Sin notas</span></c:when>
                                <c:when test="${f.accion == 'DESAPROBADO'}"><span class="etiqueta-estado e-anulada">Desaprobado (no se procesa)</span></c:when>
                                <c:otherwise><span class="etiqueta-estado e-anulada">Sin vacante</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${empty f.seccionDestino ? '—' : f.seccionDestino}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <form method="post" action="${ctx}/matriculas/promocion/ejecutar" data-confirmar="Se crearán ${nEjecutables} matrículas en ${destino}. ¿Continuar?" class="d-flex flex-wrap gap-2 align-items-center">
        <input type="hidden" name="origen" value="${origen}">
        <input type="hidden" name="destino" value="${destino}">
        <input type="hidden" name="ratificar" value="${ratificar}">
        <button class="btn btn-primary" type="submit" ${nEjecutables == 0 ? 'disabled' : ''}><span class="material-symbols-outlined" aria-hidden="true">play_arrow</span>Ejecutar promoción (${nEjecutables})</button>
        <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${destino}">Cancelar</a>
        <span class="text-muted small">Los documentos del expediente se heredan; los casos “Requieren atención” se matriculan a mano.</span>
    </form>
</c:if>

<c:if test="${empty filas and empty error}">
    <div class="card"><div class="card-body tabla-vacia">No hay matrículas vigentes en el año de origen.</div></div>
</c:if>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
