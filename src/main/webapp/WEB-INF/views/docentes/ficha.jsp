<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Ficha del docente"/>
<c:set var="nav" value="docentes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<c:set var="d" value="${f.docente}"/>

<nav class="subnav" aria-label="Docentes">
    <a href="${ctx}/docentes">Directorio</a>
    <a class="activo" href="${ctx}/docentes/${d.id}"><c:out value="${d.nombreCompleto}"/></a>
</nav>

<div class="card mb-3">
    <div class="card-body ficha-cabecera">
        <div class="avatar-grande" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(d.nombres, 0, 1))}"/></div>
        <div>
            <h2 class="h4 mb-1"><c:out value="${d.nombreCompleto}"/> <c:if test="${!d.activo}"><span class="etiqueta-estado e-anulada">Inactivo</span></c:if></h2>
            <div class="text-muted"><c:out value="${empty d.especialidad ? 'Sin especialidad registrada' : d.especialidad}"/> · <c:out value="${d.condicionEtiqueta}"/> · <c:out value="${d.rol}"/></div>
        </div>
        <div class="acciones no-imprimir">
            <c:if test="${permisos['DOCENTES'] == 'EDICION'}"><a class="btn btn-outline-secondary" href="${ctx}/docentes/${d.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar datos</a></c:if>
            <button type="button" class="btn btn-outline-secondary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir</button>
        </div>
    </div>
</div>

<div class="row g-3 mb-3">
    <div class="col-lg-7">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">badge</span>Datos personales</div>
            <div class="card-body">
                <dl class="datos-lista">
                    <div><dt>DNI</dt><dd><c:out value="${empty d.dni ? '—' : d.dni}"/></dd></div>
                    <div><dt>Correo</dt><dd><c:out value="${d.correo}"/></dd></div>
                    <div><dt>Teléfono</dt><dd><c:out value="${empty d.telefono ? '—' : d.telefono}"/></dd></div>
                    <div><dt>Dirección</dt><dd><c:out value="${empty d.direccion ? '—' : d.direccion}"/></dd></div>
                    <div><dt>Título profesional</dt><dd><c:out value="${empty d.titulo ? '—' : d.titulo}"/></dd></div>
                    <div><dt>Fecha de ingreso</dt><dd><c:out value="${empty d.fechaIngreso ? '—' : d.fechaIngreso}"/></dd></div>
                </dl>
            </div>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="card h-100">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span class="d-inline-flex align-items-center gap-2"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Carga semanal</span>
                <form method="get" action="${ctx}/docentes/${d.id}" class="no-imprimir" data-autosubmit>
                    <select class="form-select form-select-sm" name="anio" aria-label="Año">
                        <c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anioSel ? 'selected' : ''}>${a.año}</option></c:forEach>
                    </select>
                </form>
            </div>
            <div class="card-body">
                <div class="d-flex align-items-baseline gap-2"><span class="valor-grande ${f.sobrecargado ? 'texto-error' : ''}">${f.horas}</span><span class="text-muted">de ${f.maximo} horas pedagógicas</span></div>
                <div class="barra ${f.sobrecargado ? 'barra-llena' : ''}" role="progressbar" aria-valuenow="${f.porcentaje}" aria-valuemin="0" aria-valuemax="100"><span style="width:${f.porcentaje}%"></span></div>
                <div class="small text-muted mt-2">${fn:length(f.asignaciones)} curso(s) en ${fn:length(f.secciones)} sección(es)</div>
                <c:if test="${not empty f.secciones}"><div class="d-flex flex-wrap gap-1 mt-2"><c:forEach var="s" items="${f.secciones}"><span class="chip chip-aviso"><c:out value="${s}"/></span></c:forEach></div></c:if>
            </div>
        </div>
    </div>
</div>

<div class="card mb-3">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">menu_book</span>Cursos asignados en ${anioSel}</div>
    <div class="table-responsive">
        <table class="table align-middle">
            <thead><tr><th>Sección</th><th>Curso</th><th class="text-end">Horas</th><th class="text-end no-imprimir">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="a" items="${f.asignaciones}">
                <tr>
                    <td><c:out value="${a.seccion}"/></td><td><c:out value="${a.curso}"/></td><td class="text-end">${a.horasSemanales}</td>
                    <td class="text-end no-imprimir text-nowrap">
                        <c:if test="${permisos['ACADEMICO'] != null}"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/academico/cursos/${a.cursoId}/programacion?anio=${anioSel}"><span class="material-symbols-outlined" aria-hidden="true">event_note</span>Programación</a></c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty f.asignaciones}"><tr><td colspan="4" class="tabla-vacia">Sin cursos asignados en este año. Asígnalos en Estructura académica → Asignación docente.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">calendar_view_week</span>Horario semanal</div>
    <div class="card-body">
        <c:choose>
            <c:when test="${empty f.horario}"><p class="text-muted mb-0">Aún no hay franjas horarias registradas para este docente.</p></c:when>
            <c:otherwise>
                <div class="semana-docente">
                    <c:forEach var="dia" items="${[1,2,3,4,5]}">
                        <div class="dia-col">
                            <div class="dia-titulo"><c:out value="${dia == 1 ? 'Lunes' : dia == 2 ? 'Martes' : dia == 3 ? 'Miércoles' : dia == 4 ? 'Jueves' : 'Viernes'}"/></div>
                            <c:forEach var="b" items="${f.bloquesDelDia(dia)}">
                                <div class="bloque-horario"><strong><c:out value="${b.rango}"/></strong><span><c:out value="${b.curso}"/></span><small><c:out value="${b.seccion}"/></small></div>
                            </c:forEach>
                            <c:if test="${empty f.bloquesDelDia(dia)}"><div class="bloque-vacio">—</div></c:if>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
