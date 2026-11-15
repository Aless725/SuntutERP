<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Trámite ${t.codigo}"/>
<c:set var="nav" value="tramites"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<c:set var="puedeEditar" value="${permisos['TRAMITES'] == 'EDICION'}"/>

<nav class="subnav" aria-label="Trámites">
    <a href="${ctx}/tramites">Bandeja</a>
    <a class="activo" href="${ctx}/tramites/${t.id}"><c:out value="${t.codigo}"/></a>
</nav>

<div class="row g-3">
    <div class="col-lg-8">
        <div class="card mb-3">
            <div class="card-header d-flex flex-wrap justify-content-between align-items-center">
                <span class="d-inline-flex align-items-center gap-2"><span class="material-symbols-outlined" aria-hidden="true">description</span><c:out value="${t.tipoNombre}"/></span>
                <span class="etiqueta-estado e-tr-${fn:toLowerCase(t.estado)}"><c:out value="${t.estadoEtiqueta}"/></span>
            </div>
            <div class="card-body">
                <dl class="datos-lista">
                    <div><dt>Estudiante</dt><dd><a class="enlace-fila" href="${ctx}/estudiantes/${t.estudianteId}"><c:out value="${t.estudiante}"/></a><span class="sub-dato">DNI <c:out value="${t.dni}"/></span></dd></div>
                    <div><dt>Solicitante</dt><dd><c:out value="${empty t.solicitante ? '—' : t.solicitante}"/></dd></div>
                    <div><dt>Solicitado</dt><dd><c:out value="${fn:replace(fn:substring(t.fechaSolicitud, 0, 16), 'T', ' ')}"/></dd></div>
                    <div><dt>Fecha límite</dt><dd><c:out value="${t.fechaLimite}"/><c:if test="${t.vencido}"><span class="falta">Fuera de plazo</span></c:if></dd></div>
                    <div><dt>Costo</dt><dd><c:choose><c:when test="${t.gratuito}">Gratis</c:when><c:otherwise>S/ <fmt:formatNumber value="${t.costo}" pattern="#,##0.00"/> · <c:choose><c:when test="${t.pagado}"><span class="etiqueta-estado e-activa">Pagado <c:out value="${t.fechaPago}"/></span></c:when><c:otherwise><span class="etiqueta-estado e-pendiente">Por cobrar</span></c:otherwise></c:choose></c:otherwise></c:choose></dd></div>
                    <c:if test="${not empty t.fechaEntrega}"><div><dt>Entregado</dt><dd><c:out value="${fn:replace(fn:substring(t.fechaEntrega, 0, 16), 'T', ' ')}"/></dd></div></c:if>
                </dl>

                <c:if test="${puedeEditar and not t.finalizado}">
                    <form class="mt-3" method="post" action="${ctx}/tramites/${t.id}/detalle">
                        <label class="form-label" for="detalle"><c:out value="${tipoT.etiquetaDetalle}"/></label>
                        <div class="d-flex flex-wrap gap-2">
                            <input class="form-control" style="flex:1;min-width:240px" id="detalle" name="detalle" maxlength="200" value="<c:out value='${t.detalle}'/>">
                            <button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar</button>
                        </div>
                    </form>
                </c:if>
                <c:if test="${(not puedeEditar or t.finalizado) and not empty t.detalle}"><p class="mt-3 mb-0"><strong><c:out value="${tipoT.etiquetaDetalle}"/>:</strong> <c:out value="${t.detalle}"/></p></c:if>
            </div>
        </div>

        <c:if test="${puedeEditar and not t.finalizado}">
            <div class="card">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">play_circle</span>Siguiente paso</div>
                <div class="card-body d-flex flex-wrap gap-2 align-items-start">
                    <c:if test="${t.estado == 'SOLICITADO'}">
                        <form method="post" action="${ctx}/tramites/${t.id}/atender"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">play_arrow</span>Iniciar atención</button></form>
                    </c:if>
                    <c:if test="${t.estado == 'EN_PROCESO'}">
                        <form method="post" action="${ctx}/tramites/${t.id}/listo"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">task_alt</span>Marcar como listo</button></form>
                    </c:if>
                    <c:if test="${t.estado == 'EN_PROCESO' or t.estado == 'LISTO'}">
                        <a class="btn btn-outline-secondary" href="${ctx}/tramites/${t.id}/documento" target="_blank" rel="noopener"><span class="material-symbols-outlined" aria-hidden="true">print</span>Ver / imprimir documento</a>
                    </c:if>
                    <c:if test="${not t.gratuito and not t.pagado}">
                        <form method="post" action="${ctx}/tramites/${t.id}/pago" data-confirmar="¿Registrar el cobro de S/ ${t.costo}?"><button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">payments</span>Registrar pago</button></form>
                    </c:if>
                    <c:if test="${t.estado == 'LISTO'}">
                        <form class="d-flex flex-wrap gap-2 align-items-center" method="post" action="${ctx}/tramites/${t.id}/entregar" data-confirmar="¿Confirmas la entrega del documento?">
                            <button class="btn btn-primary" type="submit" ${t.pagoCompleto ? '' : 'disabled title="Registra el pago primero"'}><span class="material-symbols-outlined" aria-hidden="true">inventory_2</span>Entregar</button>
                            <c:if test="${t.tipo == 'TRASLADO'}"><label class="form-check mb-0"><input class="form-check-input" type="checkbox" name="anularMatricula" value="true"> <span class="form-check-label">Anular la matrícula vigente</span></label></c:if>
                        </form>
                    </c:if>
                </div>
                <div class="card-body border-top">
                    <form class="d-flex flex-wrap gap-2" method="post" action="${ctx}/tramites/${t.id}/rechazar" data-confirmar="¿Rechazar este trámite? No se podrá reabrir.">
                        <input class="form-control" style="flex:1;min-width:240px" name="motivo" maxlength="250" placeholder="Motivo del rechazo" aria-label="Motivo del rechazo" required>
                        <button class="btn btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">block</span>Rechazar</button>
                    </form>
                </div>
            </div>
        </c:if>
        <c:if test="${t.estado == 'ENTREGADO'}">
            <a class="btn btn-outline-secondary" href="${ctx}/tramites/${t.id}/documento" target="_blank" rel="noopener"><span class="material-symbols-outlined" aria-hidden="true">print</span>Reimprimir documento</a>
        </c:if>
    </div>

    <div class="col-lg-4">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">history</span>Historial</div>
            <div class="card-body">
                <ol class="linea-tiempo">
                    <c:forEach var="h" items="${historial}">
                        <li class="lt-${fn:toLowerCase(h.estado)}">
                            <strong><c:out value="${h.estado == 'SOLICITADO' ? 'Solicitado' : h.estado == 'EN_PROCESO' ? 'En proceso' : h.estado == 'LISTO' ? 'Listo' : h.estado == 'ENTREGADO' ? 'Entregado' : 'Rechazado'}"/></strong>
                            <span><c:out value="${h.comentario}"/></span>
                            <small><c:out value="${h.usuario}"/> · <c:out value="${fn:replace(fn:substring(h.fecha, 0, 16), 'T', ' ')}"/></small>
                        </li>
                    </c:forEach>
                </ol>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
