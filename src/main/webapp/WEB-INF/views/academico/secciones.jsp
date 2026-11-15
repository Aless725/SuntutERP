<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Secciones y aforo"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="secciones"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<div class="row g-3 mb-3">
    <div class="col-12 col-lg-8">
        <form class="card filtros h-100" method="get" action="${ctx}/academico/secciones" data-skeleton="#listado">
            <div class="row g-2 align-items-end">
                <div class="col-6 col-md-4"><label class="form-label" for="anio">Ocupación del año</label>
                    <select class="form-select" id="anio" name="anio">
                        <c:forEach var="a" items="${anios}"><option value="${a.anio}" ${a.anio == anioFiltro ? 'selected' : ''}>${a.anio}</option></c:forEach>
                        <c:if test="${empty anios}"><option value="${anioFiltro}">${anioFiltro}</option></c:if>
                    </select></div>
                <div class="col-6 col-md-3"><button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">refresh</span>Ver</button></div>
                <div class="col-12 col-md-5 text-md-end"><a class="btn btn-primary" href="${ctx}/academico/secciones/nueva"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nueva sección</a></div>
            </div>
        </form>
    </div>
    <div class="col-12 col-lg-4">
        <form class="card filtros h-100" method="post" action="${ctx}/academico/secciones/generar">
            <div class="row g-2 align-items-end">
                <div class="col-6"><label class="form-label" for="gNivel">Nivel</label>
                    <select class="form-select" id="gNivel" name="nivel"><option>Primaria</option><option>Secundaria</option></select></div>
                <div class="col-6"><label class="form-label" for="gGrado">Grado</label>
                    <input class="form-control" type="number" id="gGrado" name="grado" min="1" max="6" value="1" required></div>
                <div class="col-4"><label class="form-label" for="gCant">Cantidad</label>
                    <input class="form-control" type="number" id="gCant" name="cantidad" min="1" max="8" value="2" required></div>
                <div class="col-4"><label class="form-label" for="gVac">Aforo</label>
                    <input class="form-control" type="number" id="gVac" name="vacantes" min="1" max="60" value="30" required></div>
                <div class="col-4"><button class="btn btn-outline-secondary w-100" type="submit" title="Crea las secciones A, B, C... del grado"><span class="material-symbols-outlined" aria-hidden="true">library_add</span>Generar</button></div>
            </div>
        </form>
    </div>
</div>

<div class="card" id="listado">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Sección</th><th>Aforo</th><th style="min-width:200px">Ocupación <c:out value="${anioFiltro}"/></th><th>Disponibles</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="s" items="${secciones}">
                <tr>
                    <td><strong><c:out value="${s.etiqueta}"/></strong></td>
                    <td>${s.vacantes}</td>
                    <td>
                        <div class="barra ${s.llena ? 'barra-llena' : ''}" role="progressbar" aria-valuenow="${s.matriculados}" aria-valuemin="0" aria-valuemax="${s.vacantes}"><span style="width:${s.porcentaje}%"></span></div>
                        <span class="small text-muted">${s.matriculados} de ${s.vacantes}</span>
                    </td>
                    <td><c:choose><c:when test="${s.llena}"><span class="etiqueta-estado e-anulada">Llena</span></c:when><c:otherwise>${s.disponibles}</c:otherwise></c:choose></td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/academico/secciones/${s.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a>
                        <form class="d-inline" method="post" action="${ctx}/academico/secciones/${s.id}/eliminar" data-confirmar="¿Eliminar la sección ${s.etiqueta}?">
                            <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Eliminar</button></form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty secciones}"><tr><td colspan="5" class="tabla-vacia">No hay secciones registradas.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
