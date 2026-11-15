<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Estudiantes"/>
<c:set var="nav" value="estudiantes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="d-flex flex-wrap align-items-start justify-content-between gap-2">
<nav class="subnav" aria-label="Submódulos de estudiantes">
    <a class="activo" href="${ctx}/estudiantes">Directorio</a>
    <c:if test="${permisos['MATRICULAS'] != null}"><a href="${ctx}/matriculas">Matrículas</a></c:if>
</nav>
<div class="d-flex flex-wrap gap-2 mb-3">
    <c:url var="urlExportar" value="/estudiantes/exportar"><c:param name="q" value="${q}"/><c:param name="estado" value="${estado}"/><c:param name="anio" value="${anioFiltro}"/><c:param name="seccionId" value="${seccionId}"/><c:param name="cursoId" value="${cursoId}"/></c:url>
    <a class="btn btn-outline-secondary" href="${urlExportar}"><span class="material-symbols-outlined" aria-hidden="true">download</span>Exportar Excel</a>
    <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}"><a class="btn btn-outline-secondary" href="${ctx}/estudiantes/importar"><span class="material-symbols-outlined" aria-hidden="true">upload_file</span>Importar desde Excel</a></c:if>
</div>
</div>

<form class="card filtros mb-3" method="get" action="${ctx}/estudiantes" data-skeleton="#listado">
    <div class="row g-2 align-items-end">
        <div class="col-12 col-lg-3">
            <label class="form-label" for="q">Buscar</label>
            <div class="input-icono">
                <span class="material-symbols-outlined" aria-hidden="true">search</span>
                <input class="form-control" type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="DNI, nombre o apellido">
            </div>
        </div>
        <div class="col-6 col-lg-2">
            <label class="form-label" for="estado">Estado</label>
            <select class="form-select" id="estado" name="estado">
                <option value="ACTIVO" ${estado == 'ACTIVO' ? 'selected' : ''}>Activos</option>
                <option value="INACTIVO" ${estado == 'INACTIVO' ? 'selected' : ''}>Inactivos</option>
                <option value="TODOS" ${estado == 'TODOS' ? 'selected' : ''}>Todos</option>
            </select>
        </div>
        <div class="col-6 col-lg-2">
            <label class="form-label" for="anio">Año</label>
            <select class="form-select" id="anio" name="anio">
                <option value="${anioFiltro - 1}" ${anioFiltro - 1 == anioActual ? '' : ''}>${anioFiltro - 1}</option>
                <option value="${anioFiltro}" selected>${anioFiltro}</option>
                <option value="${anioFiltro + 1}">${anioFiltro + 1}</option>
            </select>
        </div>
        <div class="col-6 col-lg-2">
            <label class="form-label" for="seccionId">Sección</label>
            <select class="form-select" id="seccionId" name="seccionId">
                <option value="">Todas</option>
                <c:forEach var="s" items="${secciones}">
                    <option value="${s.id}" ${s.id == seccionId ? 'selected' : ''}><c:out value="${s.etiqueta}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-6 col-lg-2">
            <label class="form-label" for="cursoId">Curso</label>
            <select class="form-select" id="cursoId" name="cursoId">
                <option value="">Todos</option>
                <c:forEach var="c" items="${cursos}">
                    <option value="${c.id}" ${c.id == cursoId ? 'selected' : ''}><c:out value="${c.nombre}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="col-6 col-lg-2 d-flex gap-2">
            <button class="btn btn-primary flex-fill" type="submit"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span>Filtrar</button>
            <a class="btn btn-outline-secondary" href="${ctx}/estudiantes" title="Limpiar filtros" aria-label="Limpiar filtros"><span class="material-symbols-outlined" aria-hidden="true">restart_alt</span></a>
        </div>
    </div>
</form>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <p class="mb-0 text-muted"><strong class="text-body">${total}</strong> estudiante(s) en el año <c:out value="${anioFiltro}"/></p>
    <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}"><a class="btn btn-primary" href="${ctx}/estudiantes/nuevo"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nuevo estudiante</a></c:if>
</div>

<div class="card" id="listado">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
            <tr><th>DNI</th><th>Apellidos y nombres</th><th>Sección</th><th>Apoderado</th><th>Teléfono</th><th class="text-end">Acciones</th></tr>
            </thead>
            <tbody>
            <c:forEach var="e" items="${estudiantes}">
                <tr>
                    <td><c:out value="${e.dni}"/></td>
                    <td><a class="enlace-fila" href="${ctx}/estudiantes/${e.id}" data-skeleton="#listado"><c:out value="${e.nombreCompleto}"/></a><c:if test="${!e.activo}"> <span class="etiqueta-estado e-anulada">Inactivo</span></c:if></td>
                    <td><c:choose><c:when test="${not empty e.seccion}"><c:out value="${e.seccion}"/></c:when><c:otherwise><span class="text-muted">Sin matrícula</span></c:otherwise></c:choose></td>
                    <td><c:out value="${e.apoderado}"/></td>
                    <td><c:out value="${e.telefonoApoderado}"/></td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/estudiantes/${e.id}" data-skeleton="#listado"><span class="material-symbols-outlined" aria-hidden="true">badge</span>Ficha</a>
                        <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}">
                            <a class="btn btn-sm btn-outline-secondary" href="${ctx}/estudiantes/${e.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty estudiantes}"><tr><td colspan="6" class="tabla-vacia">No se encontraron estudiantes con esos filtros.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<c:url var="base" value="/estudiantes">
    <c:param name="q" value="${q}"/>
    <c:param name="estado" value="${estado}"/>
    <c:param name="anio" value="${anioFiltro}"/>
    <c:if test="${seccionId != null}"><c:param name="seccionId" value="${seccionId}"/></c:if>
    <c:if test="${cursoId != null}"><c:param name="cursoId" value="${cursoId}"/></c:if>
</c:url>
<nav class="paginacion" aria-label="Paginación">
    <c:if test="${pagina > 1}"><a class="btn btn-sm btn-outline-secondary" href="${base}&pagina=${pagina - 1}" data-skeleton="#listado"><span class="material-symbols-outlined" aria-hidden="true">chevron_left</span>Anterior</a></c:if>
    <span class="text-muted">Página ${pagina} de ${totalPaginas}</span>
    <c:if test="${pagina < totalPaginas}"><a class="btn btn-sm btn-outline-secondary" href="${base}&pagina=${pagina + 1}" data-skeleton="#listado">Siguiente<span class="material-symbols-outlined" aria-hidden="true">chevron_right</span></a></c:if>
</nav>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
