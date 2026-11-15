<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Grados"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="grados"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<form class="card filtros mb-3" method="post" action="${ctx}/academico/grados/guardar">
    <div class="row g-2 align-items-end">
        <div class="col-6 col-md-3"><label class="form-label" for="nivel">Nivel</label>
            <select class="form-select" id="nivel" name="nivel"><option>Primaria</option><option>Secundaria</option></select></div>
        <div class="col-6 col-md-2"><label class="form-label" for="numero">Grado</label>
            <input class="form-control" type="number" id="numero" name="numero" min="1" max="6" required></div>
        <div class="col-12 col-md-3"><button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">add</span>Agregar grado</button></div>
    </div>
</form>

<div class="card">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>Nivel</th><th>Grado</th><th class="text-end">Acciones</th></tr></thead>
            <tbody>
            <c:forEach var="g" items="${grados}">
                <tr>
                    <td><c:out value="${g.nivel}"/></td>
                    <td><c:out value="${g.numero}"/>°</td>
                    <td class="text-end">
                        <form class="d-inline" method="post" action="${ctx}/academico/grados/${g.id}/eliminar" data-confirmar="¿Eliminar ${g.etiqueta}?">
                            <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Eliminar</button></form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty grados}"><tr><td colspan="3" class="tabla-vacia">No hay grados registrados.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
