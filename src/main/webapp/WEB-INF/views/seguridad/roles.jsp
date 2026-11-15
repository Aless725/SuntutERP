<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Seguridad"/>
<c:set var="nav" value="seguridad"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de seguridad">
    <a class="" href="${ctx}/seguridad">Usuarios</a>
    <a class="activo" href="${ctx}/seguridad/roles">Roles y permisos</a>
</nav>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <p class="mb-0 text-muted">Cada rol combina un alcance de secciones y un nivel por módulo: sin acceso, lectura o edición.</p>
    <a class="btn btn-primary" href="${ctx}/seguridad/roles/nuevo"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nuevo rol</a>
</div>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Código</th><th>Nombre</th><th>Descripción</th><th>Alcance de secciones</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${roles}">
                <tr>
                    <td><code><c:out value="${r.codigo}"/></code></td>
                    <td><c:out value="${r.nombre}"/> <c:if test="${r.sistema}"><span class="etiqueta-estado e-pendiente">Sistema</span></c:if></td>
                    <td class="text-muted"><c:out value="${r.descripcion}"/></td>
                    <td><c:choose>
                        <c:when test="${r.totalSecciones}"><span class="etiqueta-estado e-activa">Todas</span></c:when>
                        <c:otherwise><span class="etiqueta-estado e-pendiente">Solo asignadas</span></c:otherwise>
                    </c:choose></td>
                    <td class="text-end"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/seguridad/roles/${r.codigo}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
