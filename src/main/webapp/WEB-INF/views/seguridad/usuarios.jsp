<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Seguridad"/>
<c:set var="nav" value="seguridad"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de seguridad">
    <a class="activo" href="${ctx}/seguridad">Usuarios</a>
    <a class="" href="${ctx}/seguridad/roles">Roles y permisos</a>
</nav>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <p class="mb-0 text-muted">Cuentas de acceso al sistema. El rol define qué módulos ve cada persona.</p>
    <a class="btn btn-primary" href="${ctx}/seguridad/usuarios/nuevo"><span class="material-symbols-outlined" aria-hidden="true">person_add</span>Nuevo usuario</a>
</div>

<div class="card" id="listado">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="us" items="${usuarios}">
                <tr>
                    <td><c:out value="${us.nombreCompleto}"/></td>
                    <td><c:out value="${us.correo}"/></td>
                    <td><span class="etiqueta-estado e-pendiente"><c:out value="${us.rol}"/></span></td>
                    <td><span class="etiqueta-estado ${us.activo ? 'e-activa' : 'e-anulada'}">${us.activo ? 'Activo' : 'Inactivo'}</span></td>
                    <td class="text-end"><a class="btn btn-sm btn-outline-secondary" href="${ctx}/seguridad/usuarios/${us.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty usuarios}"><tr><td colspan="5" class="tabla-vacia">No hay usuarios registrados.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
