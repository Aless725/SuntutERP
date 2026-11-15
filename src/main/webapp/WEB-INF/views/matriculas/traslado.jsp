<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Cambio de sección"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="resumen-alumno">
    <div><span class="k">Estudiante</span><span class="v"><c:out value="${m.estudiante}"/></span></div>
    <div><span class="k">DNI</span><span class="v"><c:out value="${m.dni}"/></span></div>
    <div><span class="k">Sección actual</span><span class="v"><c:out value="${m.seccion}"/></span></div>
    <div><span class="k">Año</span><span class="v"><c:out value="${m.anio}"/></span></div>
</div>

<form method="post" action="${ctx}/matriculas/${m.id}/traslado" style="max-width:820px">
    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">swap_horiz</span>Traslado interno · secciones de <c:out value="${m.nivel}"/> <c:out value="${m.grado}"/>°</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty destinos}">
                    <p class="mb-0 text-muted">No hay otras secciones de este grado. Crea una en <a href="${ctx}/academico/secciones">Estructura académica</a>.</p>
                </c:when>
                <c:otherwise>
                    <p class="text-muted small">Elige la sección destino. El alumno conserva sus notas, asistencia y pagos. Las secciones llenas no se pueden elegir.</p>
                    <div class="seccion-grid" role="radiogroup" aria-label="Sección destino">
                        <c:forEach var="s" items="${destinos}">
                            <label class="opcion-seccion-aforo ${s.llena ? 'llena' : ''}">
                                <span class="top"><input type="radio" name="nuevaSeccionId" value="${s.id}" required ${s.llena ? 'disabled' : ''}><c:out value="${s.etiqueta}"/></span>
                                <span class="barra ${s.llena ? 'barra-llena' : ''}"><span style="width:${s.porcentaje}%"></span></span>
                                <small><c:choose><c:when test="${s.llena}">Sin vacantes (${s.matriculados}/${s.vacantes})</c:when><c:otherwise>${s.disponibles} vacantes · ${s.matriculados}/${s.vacantes}</c:otherwise></c:choose></small>
                            </label>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="d-flex gap-2">
        <c:if test="${not empty destinos}"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">check</span>Confirmar traslado</button></c:if>
        <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${m.anio}">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
