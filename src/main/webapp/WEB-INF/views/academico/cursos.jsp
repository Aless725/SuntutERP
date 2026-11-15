<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Cursos"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="cursos"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<form class="card filtros mb-3" method="post" action="${ctx}/academico/cursos/guardar">
    <input type="hidden" name="id" value="${empty edicion ? 0 : edicion.id}">
    <div class="row g-2 align-items-end">
        <div class="col-12 col-md-6"><label class="form-label" for="nombre">${empty edicion || edicion.id == 0 ? 'Nuevo curso' : 'Editar curso'}</label>
            <input class="form-control" id="nombre" name="nombre" maxlength="80" value="<c:out value='${edicion.nombre}'/>" placeholder="Nombre del curso o área" required></div>
        <div class="col-12 col-md-4 d-flex gap-2">
            <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar</button>
            <c:if test="${not empty edicion}"><a class="btn btn-outline-secondary" href="${ctx}/academico/cursos">Cancelar</a></c:if>
        </div>
    </div>
</form>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Curso</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="c" items="${cursos}">
                <tr>
                    <td><c:out value="${c.nombre}"/></td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-primary" href="${ctx}/academico/cursos/${c.id}/programacion"><span class="material-symbols-outlined" aria-hidden="true">event_note</span>Programación</a>
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/academico/cursos/${c.id}/editar"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Editar</a>
                        <form class="d-inline" method="post" action="${ctx}/academico/cursos/${c.id}/eliminar" data-confirmar="¿Eliminar el curso ${c.nombre}?">
                            <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Eliminar</button></form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty cursos}"><tr><td colspan="2" class="tabla-vacia">No hay cursos registrados.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
