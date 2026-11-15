<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Docentes"/>
<c:set var="nav" value="docentes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<form class="card filtros mb-3" method="get" action="${ctx}/docentes" data-skeleton="#listado">
    <div class="row g-2 align-items-end">
        <div class="col-12 col-md-6">
            <label class="form-label" for="q">Buscar</label>
            <div class="input-icono">
                <span class="material-symbols-outlined" aria-hidden="true">search</span>
                <input class="form-control" type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Nombre, DNI, correo o especialidad">
            </div>
        </div>
        <div class="col-6 col-md-3">
            <label class="form-label" for="estado">Estado</label>
            <select class="form-select" id="estado" name="estado">
                <option value="ACTIVO" ${estado == 'ACTIVO' ? 'selected' : ''}>Activos</option>
                <option value="INACTIVO" ${estado == 'INACTIVO' ? 'selected' : ''}>Inactivos</option>
                <option value="" ${empty estado ? 'selected' : ''}>Todos</option>
            </select>
        </div>
        <div class="col-6 col-md-3 d-flex gap-2">
            <button class="btn btn-primary flex-fill" type="submit"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span>Filtrar</button>
            <a class="btn btn-outline-secondary" href="${ctx}/docentes" title="Limpiar filtros" aria-label="Limpiar filtros"><span class="material-symbols-outlined" aria-hidden="true">restart_alt</span></a>
        </div>
    </div>
</form>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <p class="mb-0 text-muted"><strong class="text-body">${docentes.size()}</strong> persona(s) del personal</p>
    <c:url var="urlExpD" value="/docentes/exportar"><c:param name="q" value="${q}"/><c:param name="estado" value="${estado}"/></c:url>
    <a class="btn btn-outline-secondary" href="${urlExpD}"><span class="material-symbols-outlined" aria-hidden="true">download</span>Exportar Excel</a>
    <c:if test="${permisos['SEGURIDAD'] == 'EDICION'}"><a class="btn btn-outline-secondary" href="${ctx}/seguridad/usuarios/nuevo"><span class="material-symbols-outlined" aria-hidden="true">person_add</span>Nueva cuenta</a></c:if>
</div>

<div class="card" id="listado">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Apellidos y nombres</th><th>DNI</th><th>Especialidad</th><th>Teléfono</th><th>Condición</th><th>Carga semanal</th><th>Secciones</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="d" items="${docentes}">
                <tr>
                    <td><a class="enlace-fila" href="${ctx}/docentes/${d.id}"><c:out value="${d.nombreCompleto}"/></a>
                        <c:if test="${!d.activo}"> <span class="etiqueta-estado e-anulada">Inactivo</span></c:if>
                        <div class="text-muted small"><c:out value="${d.correo}"/> · <c:out value="${d.rol}"/></div></td>
                    <td><c:out value="${empty d.dni ? '—' : d.dni}"/></td>
                    <td><c:out value="${empty d.especialidad ? '—' : d.especialidad}"/></td>
                    <td><c:out value="${empty d.telefono ? '—' : d.telefono}"/></td>
                    <td><c:out value="${d.condicionEtiqueta}"/></td>
                    <td class="text-nowrap"><c:set var="h" value="${empty horasPorDocente[d.id] ? 0 : horasPorDocente[d.id]}"/><span class="${h > cargaMaxima ? 'texto-error' : ''}">${h} / ${cargaMaxima} h</span></td>
                    <td>${d.numSecciones}</td>
                    <td class="text-end text-nowrap">
                        <c:if test="${permisos['DOCENTES'] == 'EDICION'}"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/docentes/${d.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar ficha</a></c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty docentes}"><tr><td colspan="8" class="tabla-vacia">No se encontró personal con esos filtros.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
