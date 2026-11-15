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
    <p class="mb-0 text-muted" style="max-width:640px">Cada rol combina un alcance de secciones y un nivel por módulo: sin acceso, lectura o edición. Duplica un rol para crear uno parecido en segundos.</p>
    <a class="btn btn-primary" href="${ctx}/seguridad/roles/nuevo"><span class="material-symbols-outlined" aria-hidden="true">add</span>Nuevo rol</a>
</div>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Rol</th><th>Accesos</th><th>Alcance</th><th class="text-end">Usuarios</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${roles}">
                <c:set var="perm" value="${permisosPorRol[r.codigo]}"/>
                <c:set var="nUsuarios" value="${empty usuariosPorRol[r.codigo] ? 0 : usuariosPorRol[r.codigo]}"/>
                <tr>
                    <td><strong><c:out value="${r.nombre}"/></strong> <code><c:out value="${r.codigo}"/></code>
                        <span class="sub-dato"><c:out value="${r.descripcion}"/></span></td>
                    <td>
                        <div class="d-flex flex-wrap gap-1">
                            <c:forEach var="m" items="${modulos}">
                                <c:if test="${not empty perm[m.codigo]}">
                                    <span class="chip ${perm[m.codigo] == 'EDICION' ? 'chip-ok' : 'chip-vacio'}" title="${m.etiqueta}: ${perm[m.codigo] == 'EDICION' ? 'edición' : 'solo lectura'}"><c:out value="${m.etiqueta}"/></span>
                                </c:if>
                            </c:forEach>
                        </div>
                        <span class="sub-dato">Verde = puede editar · Gris = solo lectura</span>
                    </td>
                    <td><c:choose>
                        <c:when test="${r.totalSecciones}"><span class="etiqueta-estado e-activa">Todas</span></c:when>
                        <c:otherwise><span class="etiqueta-estado e-pendiente">Solo asignadas</span></c:otherwise>
                    </c:choose></td>
                    <td class="text-end">${nUsuarios}</td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/seguridad/roles/${r.codigo}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a>
                        <a class="btn btn-sm btn-outline-secondary btn-icono" href="${ctx}/seguridad/roles/${r.codigo}/duplicar" title="Duplicar rol" aria-label="Duplicar rol ${r.nombre}"><span class="material-symbols-outlined" aria-hidden="true">content_copy</span></a>
                        <c:if test="${r.codigo != 'ADMIN' and r.codigo != 'DOCENTE' and nUsuarios == 0}">
                            <form class="d-inline" method="post" action="${ctx}/seguridad/roles/${r.codigo}/eliminar" data-confirmar="¿Eliminar el rol ${fn:escapeXml(r.nombre)}?">
                                <button class="btn btn-sm btn-outline-danger btn-icono" type="submit" title="Eliminar rol" aria-label="Eliminar rol ${r.nombre}"><span class="material-symbols-outlined" aria-hidden="true">delete</span></button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
