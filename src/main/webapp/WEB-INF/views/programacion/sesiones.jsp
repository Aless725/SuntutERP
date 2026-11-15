<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Sesiones"/>
<c:set var="nav" value="sesiones"/>
<c:set var="sub" value="sesiones"/>
<c:set var="puedeEditar" value="${permisos['SESIONES'] == 'EDICION'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-programacion.jspf" %>

<c:choose>
<c:when test="${sinCursos}">
    <div class="card"><div class="card-body tabla-vacia">No tienes cursos asignados en ${anio}. Pide a administración que te asigne tus cursos en Estructura académica → Asignación docente.</div></div>
</c:when>
<c:otherwise>

<c:url var="pgBase" value="/sesiones">
    <c:param name="anio" value="${anio}"/><c:param name="cursoId" value="${cursoSel}"/><c:param name="bimestre" value="${bimestreSel}"/>
    <c:param name="unidad" value="${unidadSel}"/><c:param name="q" value="${q}"/><c:param name="pendientes" value="${pendientes}"/><c:param name="tam" value="${tam}"/>
</c:url>

<form class="card filtros mb-3" method="get" action="${ctx}/sesiones" data-autosubmit>
    <div class="row g-2 align-items-end">
        <div class="col-6 col-md-2"><label class="form-label" for="anio">Año</label>
            <select class="form-select" id="anio" name="anio"><c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anio ? 'selected' : ''}>${a.año}</option></c:forEach></select></div>
        <div class="col-6 col-md-3"><label class="form-label" for="cursoId">Curso</label>
            <select class="form-select" id="cursoId" name="cursoId"><c:forEach var="c" items="${cursos}"><option value="${c.id}" ${c.id == cursoSel ? 'selected' : ''}><c:out value="${c.nombre}"/></option></c:forEach></select></div>
        <div class="col-6 col-md-2"><label class="form-label" for="bimestre">Bimestre</label>
            <select class="form-select" id="bimestre" name="bimestre"><option value="">Todos</option>
                <c:forEach var="p" items="${bimestres}"><option value="${p.numero}" ${p.numero == bimestreSel ? 'selected' : ''}><c:out value="${p.nombre}"/></option></c:forEach></select></div>
        <div class="col-6 col-md-3"><label class="form-label" for="unidad">Unidad</label>
            <select class="form-select" id="unidad" name="unidad"><option value="">Todas</option>
                <c:forEach var="u" items="${unidades}"><option value="${u.id}" ${u.id == unidadSel ? 'selected' : ''}>U${u.numero} · <c:out value="${u.titulo}"/></option></c:forEach></select></div>
        <div class="col-6 col-md-2"><label class="form-label" for="tam">Semanas por página</label>
            <select class="form-select" id="tam" name="tam"><c:forEach var="op" items="${[10, 20, 30]}"><option value="${op}" ${tam == op ? 'selected' : ''}>${op}</option></c:forEach></select></div>
        <div class="col-12 col-md-5"><label class="form-label" for="q">Buscar en los temas</label>
            <div class="input-icono"><span class="material-symbols-outlined" aria-hidden="true">search</span>
                <input class="form-control" type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Palabra del tema de una sesión"></div></div>
        <div class="col-6 col-md-3"><label class="form-check mb-2"><input class="form-check-input" type="checkbox" name="pendientes" value="true" ${pendientes ? 'checked' : ''} onchange="this.form.submit()"> <span class="form-check-label">Solo semanas por planificar</span></label></div>
        <div class="col-6 col-md-2"><button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span>Filtrar</button></div>
        <div class="col-12 col-md-2"><a class="btn btn-outline-secondary w-100" href="${ctx}/sesiones?anio=${anio}&amp;cursoId=${cursoSel}">Limpiar</a></div>
    </div>
</form>

<div class="row g-3 mb-3">
    <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">task_alt</span>Planificación</div><div class="valor">${porcentaje}%</div><div class="sub"><c:out value="${curso.nombre}"/> · ${planificadas} sesiones con tema</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">date_range</span>Semanas del año</div><div class="valor">${totalSemanas}</div><div class="sub">${sesionesPorSemana} sesiones por semana</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">pending_actions</span>Semanas por planificar</div><div class="valor ${semanasPendientes > 0 ? 'texto-error' : ''}">${semanasPendientes}</div></div></div>
    <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">today</span>Semana actual</div><div class="valor"><c:out value="${semanaActual == 0 ? '—' : semanaActual}"/></div></div></div>
</div>

<form method="post" action="${ctx}/sesiones/guardar">
    <input type="hidden" name="anio" value="${anio}"><input type="hidden" name="cursoId" value="${cursoSel}">
    <input type="hidden" name="f_bimestre" value="${bimestreSel}"><input type="hidden" name="f_unidad" value="${unidadSel}">
    <input type="hidden" name="f_q" value="<c:out value='${q}'/>"><input type="hidden" name="f_pendientes" value="${pendientes}">
    <input type="hidden" name="f_tam" value="${tam}"><input type="hidden" name="f_pag" value="${pg.pagina}">

    <c:forEach var="w" items="${pg.items}">
        <div class="semana ${w.numero == semanaActual ? 'semana-actual' : ''}">
            <div class="semana-cab">
                <strong>Semana <c:out value="${w.numero}"/></strong>
                <span class="text-muted"><c:out value="${w.inicio}"/> al <c:out value="${w.fin}"/></span>
                <span class="etiqueta-estado e-pendiente"><c:forEach var="p" items="${bimestres}"><c:if test="${p.numero == w.bimestre}"><c:out value="${p.nombre}"/></c:if></c:forEach></span>
                <c:if test="${w.numero == semanaActual}"><span class="chip chip-aviso">Esta semana</span></c:if>
                <c:if test="${w.planificadas == sesionesPorSemana}"><span class="material-symbols-outlined text-success" title="Semana completa" aria-label="Semana completa">check_circle</span></c:if>
            </div>
            <c:forEach var="s" items="${w.sesiones}">
                <div class="sesion-fila">
                    <span class="sesion-num">Sesión <c:out value="${s.numero}"/></span>
                    <c:choose>
                        <c:when test="${puedeEditar}">
                            <input class="form-control" name="s_${w.numero}_${s.numero}" maxlength="150" value="<c:out value='${s.titulo}'/>" placeholder="Tema de la sesión" aria-label="Semana ${w.numero}, sesión ${s.numero}: tema">
                            <select class="form-select" name="u_${w.numero}_${s.numero}" aria-label="Unidad de la semana ${w.numero}, sesión ${s.numero}">
                                <option value="">Sin unidad</option>
                                <c:forEach var="u" items="${unidades}"><option value="${u.id}" ${u.id == s.unidadId ? 'selected' : ''}>U<c:out value="${u.numero}"/> · <c:out value="${u.titulo}"/></option></c:forEach>
                            </select>
                        </c:when>
                        <c:otherwise>
                            <span class="${empty s.titulo ? 'text-muted' : ''}"><c:out value="${empty s.titulo ? 'Sin planificar' : s.titulo}"/></span>
                            <span class="text-muted small"><c:forEach var="u" items="${unidades}"><c:if test="${u.id == s.unidadId}">Unidad <c:out value="${u.numero}"/></c:if></c:forEach></span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>
        </div>
    </c:forEach>
    <c:if test="${pg.vacia}"><div class="card"><div class="card-body tabla-vacia">Ninguna semana coincide con estos filtros.</div></div></c:if>

    <c:if test="${puedeEditar and not pg.vacia}">
        <div class="barra-guardar mb-3 rounded">
            <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar esta página</button>
            <span class="text-muted small">Se guardan solo las semanas visibles; el resto no cambia.</span>
        </div>
    </c:if>
</form>

<div class="card"><%@ include file="/WEB-INF/views/fragments/paginador-simple.jspf" %></div>

</c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
