<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Programación del curso"/>
<c:set var="nav" value="${soloLectura ? 'notas' : 'academico'}"/>
<c:set var="sub" value="cursos"/>
<c:set var="puedeEditar" value="${not soloLectura and permisos['ACADEMICO'] == 'EDICION'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<c:if test="${not soloLectura}"><%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %></c:if>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <div>
        <h2 class="h5 mb-0"><c:out value="${curso.nombre}"/></h2>
        <span class="text-muted small">Año lectivo <c:out value="${anio}"/> · <c:out value="${fn:length(semanas)}"/> semanas · <c:out value="${sesionesPorSemana}"/> sesiones por semana</span>
    </div>
    <div class="d-flex flex-wrap gap-2">
        <c:if test="${not soloLectura}">
            <form class="d-flex gap-2 align-items-center" method="get" action="${ctx}/academico/cursos/${curso.id}/programacion">
                <label class="form-label mb-0" for="anioSel">Año</label>
                <select class="form-select" id="anioSel" name="anio" style="width:110px" data-autosubmit-select>
                    <c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anio ? 'selected' : ''}>${a.año}</option></c:forEach>
                </select>
            </form>
            <a class="btn btn-outline-secondary" href="${ctx}/academico/cursos"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Cursos</a>
        </c:if>
        <c:if test="${soloLectura}"><a class="btn btn-outline-secondary" href="${ctx}/notas"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Calificaciones</a></c:if>
    </div>
</div>

<%-- ================= Unidades de aprendizaje ================= --%>
<div class="card mb-3">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">stacks</span>Unidades de aprendizaje</div>
    <c:if test="${puedeEditar}">
    <form class="card-body border-bottom" method="post" action="${ctx}/academico/cursos/${curso.id}/unidades/guardar">
        <input type="hidden" name="anio" value="${anio}">
        <input type="hidden" name="id" value="${empty edicion ? 0 : edicion.id}">
        <div class="row g-2 align-items-end">
            <div class="col-4 col-md-1"><label class="form-label" for="numero">N°</label>
                <input class="form-control" type="number" id="numero" name="numero" min="1" max="30" value="${empty edicion ? siguienteNumero : edicion.numero}" required></div>
            <div class="col-8 col-md-4"><label class="form-label" for="titulo">Título de la unidad</label>
                <input class="form-control" id="titulo" name="titulo" maxlength="120" required value="<c:out value='${edicion.titulo}'/>" placeholder="Ej.: Los números y sus operaciones"></div>
            <div class="col-12 col-md-3"><label class="form-label" for="descripcion">Descripción</label>
                <input class="form-control" id="descripcion" name="descripcion" maxlength="250" value="<c:out value='${edicion.descripcion}'/>" placeholder="Opcional"></div>
            <div class="col-6 col-md-2"><label class="form-label" for="bimestre">Bimestre</label>
                <select class="form-select" id="bimestre" name="bimestre">
                    <c:forEach var="p" items="${bimestres}"><option value="${p.numero}" ${p.numero == edicion.bimestre ? 'selected' : ''}><c:out value="${p.nombre}"/></option></c:forEach>
                </select></div>
            <div class="col-6 col-md-2 d-flex gap-2">
                <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">${empty edicion ? 'add' : 'save'}</span>${empty edicion ? 'Agregar' : 'Guardar'}</button>
                <c:if test="${not empty edicion}"><a class="btn btn-outline-secondary" href="${ctx}/academico/cursos/${curso.id}/programacion?anio=${anio}">Cancelar</a></c:if>
            </div>
        </div>
    </form>
    </c:if>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead><tr><th style="width:70px">N°</th><th>Unidad</th><th>Bimestre</th><c:if test="${puedeEditar}"><th class="text-end">Acciones</th></c:if></tr></thead>
            <tbody>
            <c:forEach var="u" items="${unidades}">
                <tr>
                    <td><c:out value="${u.numero}"/></td>
                    <td><strong><c:out value="${u.titulo}"/></strong><c:if test="${not empty u.descripcion}"><span class="sub-dato"><c:out value="${u.descripcion}"/></span></c:if></td>
                    <td><c:forEach var="p" items="${bimestres}"><c:if test="${p.numero == u.bimestre}"><c:out value="${p.nombre}"/></c:if></c:forEach></td>
                    <c:if test="${puedeEditar}">
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/academico/cursos/${curso.id}/programacion?anio=${anio}&amp;unidad=${u.id}"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a>
                        <form class="d-inline" method="post" action="${ctx}/academico/cursos/${curso.id}/unidades/${u.id}/eliminar" data-confirmar="¿Eliminar la unidad ${fn:escapeXml(u.titulo)}?">
                            <input type="hidden" name="anio" value="${anio}">
                            <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Eliminar</button>
                        </form>
                    </td>
                    </c:if>
                </tr>
            </c:forEach>
            <c:if test="${empty unidades}"><tr><td colspan="4" class="tabla-vacia">Aún no hay unidades para este curso en ${anio}.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%-- ================= Programación semanal ================= --%>
<form method="post" action="${ctx}/academico/cursos/${curso.id}/sesiones/guardar">
    <input type="hidden" name="anio" value="${anio}">
    <div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-2">
        <h3 class="h6 mb-0"><span class="material-symbols-outlined align-middle" aria-hidden="true">calendar_view_week</span> Programación semanal</h3>
        <c:if test="${puedeEditar}"><button class="btn btn-primary btn-sm" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar programación</button></c:if>
    </div>
    <p class="text-muted small">Cada semana tiene <c:out value="${sesionesPorSemana}"/> sesiones. Escribe el tema de cada una y, si quieres, asócialo a una unidad.</p>

    <c:forEach var="w" items="${semanas}">
        <div class="semana" ${w.numero > semanasIniciales ? 'hidden data-semana-extra' : ''}>
            <div class="semana-cab">
                <strong>Semana <c:out value="${w.numero}"/></strong>
                <span class="text-muted"><c:out value="${w.inicio}"/> al <c:out value="${w.fin}"/></span>
                <span class="etiqueta-estado e-pendiente"><c:forEach var="p" items="${bimestres}"><c:if test="${p.numero == w.bimestre}"><c:out value="${p.nombre}"/></c:if></c:forEach></span>
                <c:if test="${w.planificadas == sesionesPorSemana}"><span class="material-symbols-outlined text-success" aria-label="Semana completa" title="Semana completa">check_circle</span></c:if>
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

    <c:if test="${fn:length(semanas) > semanasIniciales}">
        <button type="button" class="btn btn-outline-secondary mb-3" data-mostrar-semanas>
            <span class="material-symbols-outlined" aria-hidden="true">expand_more</span>Mostrar las <c:out value="${fn:length(semanas) - semanasIniciales}"/> semanas restantes
        </button>
    </c:if>
    <c:if test="${puedeEditar}">
        <div class="d-flex gap-2"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar programación</button></div>
    </c:if>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
