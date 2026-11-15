<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Programación"/>
<c:set var="nav" value="programacion"/>
<c:set var="sub" value="unidades"/>
<c:set var="puedeEditar" value="${permisos['PROGRAMACION'] == 'EDICION'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-programacion.jspf" %>

<c:url var="pgBase" value="/programacion">
    <c:param name="anio" value="${anio}"/><c:param name="cursoId" value="${cursoSel}"/><c:param name="bimestre" value="${bimestreSel}"/>
    <c:param name="q" value="${q}"/><c:param name="tam" value="${tam}"/>
</c:url>

<p class="text-muted" style="max-width:760px">Organiza las <strong>unidades de aprendizaje</strong> de tus cursos por bimestre. Cada unidad reúne sus sesiones y tareas; desde aquí puedes pasar a planificar las sesiones.</p>

<form class="card filtros mb-3" method="get" action="${ctx}/programacion" data-autosubmit>
    <div class="row g-2 align-items-end">
        <div class="col-6 col-md-2"><label class="form-label" for="anio">Año</label>
            <select class="form-select" id="anio" name="anio"><c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anio ? 'selected' : ''}>${a.año}</option></c:forEach></select></div>
        <div class="col-6 col-md-3"><label class="form-label" for="cursoId">Curso</label>
            <select class="form-select" id="cursoId" name="cursoId">
                <option value="">Todos mis cursos</option>
                <c:forEach var="c" items="${cursos}"><option value="${c.id}" ${c.id == cursoSel ? 'selected' : ''}><c:out value="${c.nombre}"/></option></c:forEach>
            </select></div>
        <div class="col-6 col-md-2"><label class="form-label" for="bimestre">Bimestre</label>
            <select class="form-select" id="bimestre" name="bimestre">
                <option value="">Todos</option>
                <c:forEach var="p" items="${bimestres}"><option value="${p.numero}" ${p.numero == bimestreSel ? 'selected' : ''}><c:out value="${p.nombre}"/></option></c:forEach>
            </select></div>
        <div class="col-12 col-md-3"><label class="form-label" for="q">Buscar</label>
            <div class="input-icono"><span class="material-symbols-outlined" aria-hidden="true">search</span>
                <input class="form-control" type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Título, descripción o curso"></div></div>
        <div class="col-6 col-md-1"><label class="form-label" for="tam">Filas</label>
            <select class="form-select" id="tam" name="tam"><c:forEach var="op" items="${[10, 20, 30]}"><option value="${op}" ${tam == op ? 'selected' : ''}>${op}</option></c:forEach></select></div>
        <div class="col-6 col-md-1"><button class="btn btn-outline-secondary w-100" type="submit" aria-label="Filtrar"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span></button></div>
    </div>
</form>

<div class="row g-3 mb-3">
    <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">stacks</span>Unidades</div><div class="valor">${pg.total}</div><div class="sub">con los filtros actuales</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">event_note</span>Sesiones planificadas</div><div class="valor">${totalSesiones}</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">assignment</span>Tareas vinculadas</div><div class="valor">${totalTareas}</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">pending_actions</span>Sin sesiones</div><div class="valor ${sinSesiones > 0 ? 'texto-error' : ''}">${sinSesiones}</div><div class="sub">unidades por planificar</div></div></div>
</div>

<c:if test="${puedeEditar}">
<details class="card mb-3" ${not empty edicion or not empty cursoSel ? 'open' : ''}>
    <summary class="card-header" style="cursor:pointer"><span class="material-symbols-outlined" aria-hidden="true">${empty edicion ? 'add_circle' : 'edit'}</span>${empty edicion ? 'Nueva unidad de aprendizaje' : 'Editar unidad'}</summary>
    <form class="card-body" method="post" action="${ctx}/programacion/unidades/guardar">
        <input type="hidden" name="anio" value="${anio}">
        <input type="hidden" name="id" value="${empty edicion ? 0 : edicion.id}">
        <div class="row g-2 align-items-end">
            <div class="col-12 col-md-3"><label class="form-label" for="fCurso">Curso</label>
                <c:choose>
                    <c:when test="${not empty edicion}">
                        <input type="hidden" name="cursoId" value="${edicion.cursoId}">
                        <select class="form-select" id="fCurso" disabled><c:forEach var="c" items="${cursos}"><option ${c.id == edicion.cursoId ? 'selected' : ''}><c:out value="${c.nombre}"/></option></c:forEach></select>
                    </c:when>
                    <c:otherwise>
                        <select class="form-select" id="fCurso" name="cursoId" required>
                            <option value="">Elegir…</option>
                            <c:forEach var="c" items="${cursos}"><option value="${c.id}" ${c.id == cursoSel ? 'selected' : ''}><c:out value="${c.nombre}"/></option></c:forEach>
                        </select>
                    </c:otherwise>
                </c:choose></div>
            <div class="col-4 col-md-1"><label class="form-label" for="numero">N°</label>
                <input class="form-control" type="number" id="numero" name="numero" min="1" max="30" value="${empty edicion ? siguienteNumero : edicion.numero}" required></div>
            <div class="col-8 col-md-3"><label class="form-label" for="titulo">Título</label>
                <input class="form-control" id="titulo" name="titulo" maxlength="120" required value="<c:out value='${edicion.titulo}'/>" placeholder="Ej.: Los números y sus operaciones"></div>
            <div class="col-12 col-md-2"><label class="form-label" for="descripcion">Descripción</label>
                <input class="form-control" id="descripcion" name="descripcion" maxlength="250" value="<c:out value='${edicion.descripcion}'/>" placeholder="Opcional"></div>
            <div class="col-6 col-md-2"><label class="form-label" for="fBim">Bimestre</label>
                <select class="form-select" id="fBim" name="bimestre"><c:forEach var="p" items="${bimestres}"><option value="${p.numero}" ${p.numero == (empty edicion ? bimestreSel : edicion.bimestre) ? 'selected' : ''}><c:out value="${p.nombre}"/></option></c:forEach></select></div>
            <div class="col-6 col-md-1 d-flex gap-2">
                <button class="btn btn-primary w-100" type="submit" aria-label="${empty edicion ? 'Agregar unidad' : 'Guardar unidad'}"><span class="material-symbols-outlined" aria-hidden="true">${empty edicion ? 'add' : 'save'}</span></button>
            </div>
        </div>
        <c:if test="${not empty edicion}"><a class="btn btn-sm btn-outline-secondary mt-2" href="${pgBase}">Cancelar edición</a></c:if>
    </form>
</details>
</c:if>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Curso</th><th style="width:60px">N°</th><th>Unidad</th><th>Bimestre</th><th class="text-end">Sesiones</th><th class="text-end">Tareas</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="u" items="${pg.items}">
                <tr>
                    <td><c:out value="${u.curso}"/></td>
                    <td><strong><c:out value="${u.numero}"/></strong></td>
                    <td><strong><c:out value="${u.titulo}"/></strong><c:if test="${not empty u.descripcion}"><span class="sub-dato"><c:out value="${u.descripcion}"/></span></c:if></td>
                    <td><c:forEach var="p" items="${bimestres}"><c:if test="${p.numero == u.bimestre}"><span class="etiqueta-estado e-pendiente"><c:out value="${p.nombre}"/></span></c:if></c:forEach></td>
                    <td class="text-end">${u.sesiones}</td>
                    <td class="text-end">${u.tareas}</td>
                    <td class="text-end text-nowrap">
                        <c:if test="${permisos['SESIONES'] != null}"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/sesiones?anio=${anio}&amp;cursoId=${u.cursoId}&amp;unidad=${u.id}" title="Ver y planificar las sesiones de esta unidad"><span class="material-symbols-outlined" aria-hidden="true">calendar_view_week</span>Sesiones</a></c:if>
                        <c:if test="${puedeEditar}">
                            <a class="btn btn-sm btn-outline-secondary btn-icono" href="${pgBase}&amp;editar=${u.id}" title="Editar" aria-label="Editar unidad ${u.titulo}"><span class="material-symbols-outlined" aria-hidden="true">edit</span></a>
                            <form class="d-inline" method="post" action="${ctx}/programacion/unidades/${u.id}/eliminar" data-confirmar="¿Eliminar la unidad ${fn:escapeXml(u.titulo)}?">
                                <input type="hidden" name="anio" value="${anio}"><input type="hidden" name="cursoId" value="${cursoSel}">
                                <button class="btn btn-sm btn-outline-danger btn-icono" type="submit" title="Eliminar" aria-label="Eliminar unidad ${u.titulo}"><span class="material-symbols-outlined" aria-hidden="true">delete</span></button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${pg.vacia}"><tr><td colspan="7" class="tabla-vacia"><c:choose><c:when test="${empty cursos}">No tienes cursos asignados en ${anio}. Pide a administración que te asigne tus cursos.</c:when><c:otherwise>No hay unidades con estos filtros.</c:otherwise></c:choose></td></tr></c:if>
            </tbody>
        </table>
    </div>
    <%@ include file="/WEB-INF/views/fragments/paginador-simple.jspf" %>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
