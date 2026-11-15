<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Años lectivos"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="anios"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<c:if test="${anioFijado}">
    <div class="aviso aviso-error" role="note"><span class="material-symbols-outlined" aria-hidden="true">info</span>
        <span>El año actual está fijado en <code>application.properties</code> (<code>suntur.anio</code>); marcar otro año aquí no lo cambiará hasta que quites esa propiedad.</span></div>
</c:if>

<form class="card filtros mb-3" method="post" action="${ctx}/academico/anios/guardar">
    <input type="hidden" name="nuevo" value="true">
    <div class="row g-2 align-items-end">
        <div class="col-6 col-md-2"><label class="form-label" for="anio">Año</label>
            <input class="form-control" type="number" id="anio" name="anio" min="2000" max="2100" required></div>
        <div class="col-6 col-md-3"><label class="form-label" for="inicio">Inicio de clases</label>
            <input class="form-control" type="date" id="inicio" name="inicio" required></div>
        <div class="col-6 col-md-3"><label class="form-label" for="fin">Fin de clases</label>
            <input class="form-control" type="date" id="fin" name="fin" required></div>
        <div class="col-6 col-md-2"><button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">add</span>Crear año</button></div>
    </div>
</form>

<div class="card" id="listado">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Año</th><th>Inicio</th><th>Fin</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="a" items="${anios}">
                <tr>
                    <td><strong><c:out value="${a.anio}"/></strong>
                        <c:if test="${a.actual}"> <span class="etiqueta-estado e-activa">Actual</span></c:if></td>
                    <td><c:out value="${a.fechaInicio}"/></td>
                    <td><c:out value="${a.fechaFin}"/></td>
                    <td><span class="etiqueta-estado ${a.abierto ? 'e-pagado' : 'e-pendiente'}">${a.abierto ? 'Abierto' : 'Cerrado'}</span></td>
                    <td class="text-end text-nowrap">
                        <c:if test="${!a.actual && a.abierto}">
                            <form class="d-inline" method="post" action="${ctx}/academico/anios/${a.anio}/actual" data-confirmar="¿Marcar ${a.anio} como año actual? Matrículas, notas y asistencias usarán este año por defecto.">
                                <button class="btn btn-sm btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">check_circle</span>Marcar actual</button></form>
                        </c:if>
                        <c:choose>
                            <c:when test="${a.abierto && !a.actual}">
                                <form class="d-inline" method="post" action="${ctx}/academico/anios/${a.anio}/cerrar" data-confirmar="¿Cerrar el año ${a.anio}? No admitirá matrículas ni cambios de asignación.">
                                    <button class="btn btn-sm btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">lock</span>Cerrar</button></form>
                            </c:when>
                            <c:when test="${!a.abierto}">
                                <form class="d-inline" method="post" action="${ctx}/academico/anios/${a.anio}/reabrir">
                                    <button class="btn btn-sm btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">lock_open</span>Reabrir</button></form>
                            </c:when>
                        </c:choose>
                        <c:if test="${!a.actual}">
                            <form class="d-inline" method="post" action="${ctx}/academico/anios/${a.anio}/eliminar" data-confirmar="¿Eliminar el año ${a.anio}?">
                                <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Eliminar</button></form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty anios}"><tr><td colspan="5" class="tabla-vacia">Aún no hay años lectivos.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
