<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Trámites"/>
<c:set var="nav" value="tramites"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
    <p class="text-muted mb-0" style="max-width:640px">Centraliza las solicitudes de la institución: constancias, certificados, traslados y matrícula. Cada trámite sigue un flujo y deja historial.</p>
    <div class="d-flex flex-wrap gap-2">
        <c:url var="urlExp" value="/tramites/exportar"><c:param name="estado" value="${estado}"/><c:param name="tipo" value="${tipo}"/><c:param name="q" value="${q}"/></c:url>
        <a class="btn btn-outline-secondary" href="${urlExp}"><span class="material-symbols-outlined" aria-hidden="true">download</span>Exportar Excel</a>
        <c:if test="${permisos['TRAMITES'] == 'EDICION'}"><a class="btn btn-primary" href="${ctx}/tramites/nuevo"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nuevo trámite</a></c:if>
    </div>
</div>

<div class="row g-3 mb-3">
    <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">pending_actions</span>Pendientes</div><div class="valor">${pendientes}</div><div class="sub"><c:choose><c:when test="${vencidos > 0}">${vencidos} fuera de plazo</c:when><c:otherwise>Todos dentro del plazo</c:otherwise></c:choose></div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">inbox</span>Solicitados</div><div class="valor">${conteo['SOLICITADO']}</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">task_alt</span>Listos para entregar</div><div class="valor">${conteo['LISTO']}</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">inventory_2</span>Entregados</div><div class="valor">${conteo['ENTREGADO']}</div></div></div>
</div>

<div class="filtros-estado" role="group" aria-label="Filtrar por estado">
    <c:forEach var="op" items="${['PENDIENTES:Pendientes','SOLICITADO:Solicitados','EN_PROCESO:En proceso','LISTO:Listos','ENTREGADO:Entregados','RECHAZADO:Rechazados','TODOS:Todos']}">
        <c:set var="par" value="${fn:split(op, ':')}"/>
        <c:url var="urlF" value="/tramites"><c:param name="estado" value="${par[0]}"/><c:param name="tipo" value="${tipo}"/><c:param name="q" value="${q}"/></c:url>
        <a class="filtro-pill ${estado == par[0] ? 'activo' : ''}" href="${urlF}"><c:out value="${par[1]}"/></a>
    </c:forEach>
</div>

<form class="card filtros mb-3" method="get" action="${ctx}/tramites">
    <input type="hidden" name="estado" value="${estado}">
    <div class="row g-2 align-items-end">
        <div class="col-12 col-md-5">
            <label class="form-label" for="q">Buscar</label>
            <div class="input-icono"><span class="material-symbols-outlined" aria-hidden="true">search</span>
                <input class="form-control" type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Código, DNI, estudiante o solicitante"></div>
        </div>
        <div class="col-8 col-md-4">
            <label class="form-label" for="tipo">Tipo de trámite</label>
            <select class="form-select" id="tipo" name="tipo">
                <option value="">Todos</option>
                <c:forEach var="tt" items="${tipos}"><option value="${tt.codigo}" ${tipo == tt.codigo ? 'selected' : ''}><c:out value="${tt.nombre}"/></option></c:forEach>
            </select>
        </div>
        <div class="col-4 col-md-3"><button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span>Filtrar</button></div>
    </div>
</form>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Código</th><th>Trámite</th><th>Estudiante</th><th>Solicitado</th><th>Plazo</th><th>Costo</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="t" items="${tramites}">
                <tr>
                    <td><a class="enlace-fila" href="${ctx}/tramites/${t.id}"><c:out value="${t.codigo}"/></a></td>
                    <td><c:out value="${t.tipoNombre}"/></td>
                    <td><c:out value="${t.estudiante}"/><span class="sub-dato">DNI <c:out value="${t.dni}"/></span></td>
                    <td class="text-nowrap"><c:out value="${fn:substring(t.fechaSolicitud, 0, 10)}"/></td>
                    <td class="text-nowrap"><c:out value="${t.fechaLimite}"/><c:if test="${t.vencido}"><span class="falta">Fuera de plazo</span></c:if></td>
                    <td class="text-nowrap"><c:choose><c:when test="${t.gratuito}">Gratis</c:when><c:otherwise>S/ <fmt:formatNumber value="${t.costo}" pattern="#,##0.00"/><c:if test="${t.pagado}"> <span class="etiqueta-estado e-activa">Pagado</span></c:if></c:otherwise></c:choose></td>
                    <td><span class="etiqueta-estado e-tr-${fn:toLowerCase(t.estado)}"><c:out value="${t.estadoEtiqueta}"/></span></td>
                    <td class="text-end"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/tramites/${t.id}"><span class="material-symbols-outlined" aria-hidden="true">visibility</span>Abrir</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty tramites}"><tr><td colspan="8" class="tabla-vacia">No hay trámites con estos filtros.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
