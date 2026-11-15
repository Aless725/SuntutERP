<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Ficha del estudiante"/>
<c:set var="nav" value="estudiantes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de estudiantes">
    <a class="activo" href="${ctx}/estudiantes">Directorio</a>
    <c:if test="${permisos['MATRICULAS'] != null}"><a href="${ctx}/matriculas">Matrículas</a></c:if>
</nav>

<c:set var="e" value="${f.estudiante}"/>
<div class="card mb-3">
    <div class="card-body ficha-cabecera">
        <div class="avatar-grande" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(e.nombres, 0, 1))}"/></div>
        <div>
            <h2 class="h4 mb-1"><c:out value="${e.apellidos}"/>, <c:out value="${e.nombres}"/></h2>
            <span class="text-muted">DNI <c:out value="${e.dni}"/></span>
            <span class="etiqueta-estado ${e.estado == 'ACTIVO' ? 'e-activa' : 'e-anulada'} ms-2">${e.estado == 'ACTIVO' ? 'Activo' : 'Inactivo'}</span>
        </div>
        <div class="acciones">
            <a class="btn btn-outline-secondary" href="${ctx}/estudiantes"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver</a>
            <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}">
                <a class="btn btn-primary" href="${ctx}/estudiantes/${e.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar datos</a>
                <c:choose>
                    <c:when test="${e.estado == 'ACTIVO'}">
                        <form method="post" action="${ctx}/estudiantes/${e.id}/eliminar" data-confirmar="¿Dar de baja a este estudiante?">
                            <button class="btn btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">person_off</span>Dar de baja</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/estudiantes/${e.id}/reactivar">
                            <button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">person_check</span>Reactivar</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </div>
    </div>
</div>

<div class="row g-3">
    <div class="col-12 col-xl-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">person</span>Datos personales y de contacto</div>
            <div class="card-body">
                <dl class="datos-lista">
                    <div><dt>Fecha de nacimiento</dt><dd><c:choose><c:when test="${e.fechaNacimiento != null}"><c:out value="${e.fechaNacimiento}"/><c:if test="${f.edad != null}"> (${f.edad} años)</c:if></c:when><c:otherwise>—</c:otherwise></c:choose></dd></div>
                    <div><dt>Dirección</dt><dd><c:out value="${empty e.direccion ? '—' : e.direccion}"/></dd></div>
                    <div><dt>Apoderado</dt><dd><c:out value="${empty e.apoderado ? '—' : e.apoderado}"/></dd></div>
                    <div><dt>Teléfono del apoderado</dt><dd><c:out value="${empty e.telefonoApoderado ? '—' : e.telefonoApoderado}"/></dd></div>
                </dl>
            </div>
        </div>
    </div>
    <div class="col-12 col-xl-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">event_available</span>Asistencia del año <c:out value="${anioActual}"/></div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${f.totalAsistencias == 0}"><p class="text-muted mb-0">Aún no hay asistencias registradas.</p></c:when>
                    <c:otherwise>
                        <div class="mini-stats">
                            <div class="mini-stat"><div class="valor">${f.porcentajeAsistencia}%</div><div class="nombre">Asistencia</div></div>
                            <div class="mini-stat"><div class="valor">${f.presentes}</div><div class="nombre">Presentes</div></div>
                            <div class="mini-stat"><div class="valor">${f.tardanzas}</div><div class="nombre">Tardanzas</div></div>
                            <div class="mini-stat"><div class="valor">${f.faltas}</div><div class="nombre">Faltas</div></div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="col-12">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Historial de matrículas</div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead><tr><th>Año</th><th>Sección</th><th>Estado</th><th>Fecha</th><th class="text-end">Boleta</th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${f.matriculas}">
                        <tr>
                            <td><c:out value="${m.anio}"/></td>
                            <td><c:out value="${m.seccion}"/></td>
                            <td><span class="etiqueta-estado e-${fn:toLowerCase(m.estado)}"><c:out value="${m.estado}"/></span></td>
                            <td><c:out value="${m.fecha}"/></td>
                            <td class="text-end"><c:if test="${permisos['REPORTES'] != null}"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/reportes/boleta/${m.id}"><span class="material-symbols-outlined" aria-hidden="true">description</span>Boleta</a></c:if></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty f.matriculas}"><tr><td colspan="5" class="tabla-vacia">Sin matrículas registradas.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${permisos['PAGOS'] != null}">
    <div class="col-12">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">payments</span>Pagos
                <span class="ms-auto text-muted small">Pendiente: S/ <fmt:formatNumber value="${f.pendiente}" minFractionDigits="2" maxFractionDigits="2"/></span></div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead><tr><th>Actividad</th><th>Monto</th><th>Estado</th><th>Fecha de pago</th></tr></thead>
                    <tbody>
                    <c:forEach var="p" items="${f.pagos}">
                        <tr>
                            <td><c:out value="${p.actividad}"/></td>
                            <td>S/ <fmt:formatNumber value="${p.monto}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td><span class="etiqueta-estado e-${fn:toLowerCase(p.estado)}"><c:out value="${p.estado}"/></span></td>
                            <td><c:out value="${empty p.fechaPago ? '—' : p.fechaPago}"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty f.pagos}"><tr><td colspan="4" class="tabla-vacia">Sin pagos asignados.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    </c:if>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
