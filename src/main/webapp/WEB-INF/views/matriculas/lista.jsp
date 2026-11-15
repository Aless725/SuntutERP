<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Matrículas"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <form class="d-flex gap-2 align-items-center" method="get" action="${ctx}/matriculas" data-skeleton="#listado">
        <label class="form-label mb-0" for="anio">Año</label>
        <input class="form-control" style="width:110px" type="number" id="anio" name="anio" value="${anio}" min="2000" max="2100">
        <button class="btn btn-outline-secondary" type="submit">Ver</button>
    </form>
    <div class="d-flex flex-wrap gap-2">
        <c:if test="${permisos['MATRICULAS'] == 'EDICION'}">
            <a class="btn btn-outline-secondary" href="${ctx}/matriculas/promocion/nueva?destino=${anio}&amp;origen=${anio - 1}"><span class="material-symbols-outlined" aria-hidden="true">trending_up</span>Promoción masiva</a>
            <a class="btn btn-primary" href="${ctx}/matriculas/nueva?anio=${anio}"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nueva matrícula</a>
        </c:if>
    </div>
</div>

<div class="filtros-estado" role="group" aria-label="Filtrar por estado">
    <button type="button" class="filtro-pill activo" data-filtro="todas">Todas <span class="n">${fn:length(matriculas)}</span></button>
    <button type="button" class="filtro-pill" data-filtro="ACTIVA">Activas <span class="n">${nActivas}</span></button>
    <button type="button" class="filtro-pill" data-filtro="EN_REVISION">En revisión <span class="n">${nRevision}</span></button>
    <button type="button" class="filtro-pill" data-filtro="OBSERVADA">Observadas <span class="n">${nObservadas}</span></button>
    <button type="button" class="filtro-pill" data-filtro="docs-pendientes"><span class="material-symbols-outlined" aria-hidden="true" style="font-size:16px;width:16px;height:16px">folder_off</span>Documentos pendientes <span class="n">${nPendientesDoc}</span></button>
    <button type="button" class="filtro-pill" data-filtro="ANULADA">Anuladas <span class="n">${nAnuladas}</span></button>
</div>

<div class="card" id="listado">
    <div class="card-body border-bottom py-3">
        <label class="visually-hidden" for="buscarMatricula">Buscar</label>
        <input class="form-control" type="search" id="buscarMatricula" placeholder="Buscar por estudiante, DNI, apoderado o sección…" autocomplete="off">
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0" id="tablaMatriculas">
            <thead><tr><th>N°</th><th>Estudiante</th><th>Sección</th><th>Expediente</th><th>Apoderado</th><th>Fecha</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${matriculas}">
                <tr data-estado="${m.estado}" data-docs="${m.anulada || m.expedienteCompleto ? 'completo' : 'pendiente'}"
                    data-texto="<c:out value='${fn:toLowerCase(m.estudiante)} ${m.dni} ${fn:toLowerCase(m.apoderado)} ${fn:toLowerCase(m.seccion)}'/>">
                    <td><c:out value="${m.id}"/></td>
                    <td>
                        <a class="enlace-fila" href="${ctx}/estudiantes/${m.estudianteId}"><c:out value="${m.estudiante}"/></a>
                        <span class="sub-dato">DNI <c:out value="${m.dni}"/></span>
                    </td>
                    <td><c:out value="${m.seccion}"/></td>
                    <td>
                        <span class="docs" aria-label="${m.docsEntregados} de 3 requisitos entregados">
                            <span class="doc ${m.docDni ? 'doc-si' : 'doc-no'}" title="Copia de DNI: ${m.docDni ? 'entregada' : 'pendiente'}"><span class="material-symbols-outlined" aria-hidden="true">${m.docDni ? 'check' : 'close'}</span>DNI</span>
                            <span class="doc ${m.docPartida ? 'doc-si' : 'doc-no'}" title="Partida de nacimiento: ${m.docPartida ? 'entregada' : 'pendiente'}"><span class="material-symbols-outlined" aria-hidden="true">${m.docPartida ? 'check' : 'close'}</span>Partida</span>
                            <span class="doc ${m.docCertificado ? 'doc-si' : 'doc-no'}" title="Ficha única / Certificado de estudios: ${m.docCertificado ? 'entregado' : 'pendiente'}"><span class="material-symbols-outlined" aria-hidden="true">${m.docCertificado ? 'check' : 'close'}</span>Cert.</span>
                        </span>
                        <c:if test="${not m.anulada and not m.expedienteCompleto}"><span class="falta">Falta: <c:out value="${m.faltantes}"/></span></c:if>
                    </td>
                    <td>
                        <c:out value="${empty m.apoderado ? '—' : m.apoderado}"/>
                        <c:if test="${not empty m.telefonoApoderado}"><span class="sub-dato"><a href="tel:${m.telefonoApoderado}">Tel. <c:out value="${m.telefonoApoderado}"/></a></span></c:if>
                    </td>
                    <td class="text-nowrap"><c:out value="${m.fecha}"/></td>
                    <td>
                        <span class="etiqueta-estado e-${fn:toLowerCase(m.estado)}"><c:out value="${m.estadoEtiqueta}"/></span>
                        <c:if test="${not empty m.observacion and not m.anulada}"><span class="sub-dato" title="<c:out value='${m.observacion}'/>"><c:choose><c:when test="${fn:length(m.observacion) > 40}"><c:out value="${fn:substring(m.observacion, 0, 40)}"/>…</c:when><c:otherwise><c:out value="${m.observacion}"/></c:otherwise></c:choose></span></c:if>
                    </td>
                    <td class="text-end text-nowrap">
                        <span class="acciones-fila">
                            <a class="btn btn-sm btn-outline-secondary btn-icono ${m.estado == 'ACTIVA' ? '' : 'disabled'}" href="${ctx}/matriculas/${m.id}/constancia" title="${m.estado == 'ACTIVA' ? 'Imprimir constancia de matrícula' : 'La constancia se emite solo con la matrícula Activa'}" aria-label="Constancia de matrícula" aria-disabled="${m.estado == 'ACTIVA' ? 'false' : 'true'}"><span class="material-symbols-outlined" aria-hidden="true">print</span></a>
                            <c:if test="${permisos['MATRICULAS'] == 'EDICION' and not m.anulada}">
                                <a class="btn btn-sm btn-outline-secondary btn-icono" href="${ctx}/matriculas/${m.id}/editar" title="Expediente y estado" aria-label="Expediente y estado"><span class="material-symbols-outlined" aria-hidden="true">fact_check</span></a>
                                <a class="btn btn-sm btn-outline-secondary btn-icono" href="${ctx}/matriculas/${m.id}/traslado/nuevo" title="Cambiar de sección" aria-label="Cambiar de sección"><span class="material-symbols-outlined" aria-hidden="true">swap_horiz</span></a>
                            </c:if>
                            <a class="btn btn-sm btn-outline-secondary btn-icono" href="${ctx}/reportes/boleta/${m.id}" title="Boleta de notas" aria-label="Boleta de notas"><span class="material-symbols-outlined" aria-hidden="true">description</span></a>
                            <c:if test="${permisos['MATRICULAS'] == 'EDICION' and not m.anulada}">
                                <form class="d-inline" method="post" action="${ctx}/matriculas/${m.id}/anular" data-confirmar="¿Anular la matrícula de ${fn:escapeXml(m.estudiante)}? Liberará su vacante.">
                                    <input type="hidden" name="anio" value="${anio}">
                                    <button class="btn btn-sm btn-outline-danger btn-icono" type="submit" title="Anular matrícula" aria-label="Anular matrícula"><span class="material-symbols-outlined" aria-hidden="true">block</span></button>
                                </form>
                            </c:if>
                        </span>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty matriculas}"><tr><td colspan="8" class="tabla-vacia">No hay matrículas registradas en este año.</td></tr></c:if>
            <tr id="sinResultados" hidden><td colspan="8" class="tabla-vacia">Ninguna matrícula coincide con el filtro.</td></tr>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
