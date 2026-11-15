<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="${nuevo ? 'Nuevo rol' : 'Editar rol'}"/>
<c:set var="nav" value="seguridad"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de seguridad">
    <a class="" href="${ctx}/seguridad">Usuarios</a>
    <a class="activo" href="${ctx}/seguridad/roles">Roles y permisos</a>
</nav>

<form method="post" action="${ctx}/seguridad/roles/guardar" class="card">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">shield_person</span>Datos del rol</div>
    <div class="card-body">
        <input type="hidden" name="nuevo" value="${nuevo}">
        <div class="row g-3">
            <div class="col-md-3">
                <label class="form-label" for="codigo">Código</label>
                <input class="form-control" id="codigo" name="codigo" value="<c:out value='${r.codigo}'/>" maxlength="30" pattern="[A-Za-z][A-Za-z_]{2,29}" ${nuevo ? 'required' : 'readonly'} placeholder="COORDINADOR">
                <div class="form-text text-muted">Letras y guion bajo. No se puede cambiar después.</div>
            </div>
            <div class="col-md-5">
                <label class="form-label" for="nombre">Nombre</label>
                <input class="form-control" id="nombre" name="nombre" maxlength="60" value="<c:out value='${r.nombre}'/>" required>
            </div>
            <div class="col-md-4 d-flex align-items-end">
                <div class="form-check form-switch mb-2">
                    <input class="form-check-input" type="checkbox" role="switch" id="totalSecciones" name="totalSecciones" ${r.totalSecciones ? 'checked' : ''} ${r.codigo == 'ADMIN' ? 'disabled' : ''}>
                    <label class="form-check-label" for="totalSecciones">Ve todas las secciones</label>
                </div>
            </div>
            <div class="col-12">
                <label class="form-label" for="descripcion">Descripción</label>
                <input class="form-control" id="descripcion" name="descripcion" maxlength="160" value="<c:out value='${r.descripcion}'/>">
            </div>
        </div>
    </div>

    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">tune</span>Permisos por módulo</div>
    <div class="table-responsive">
        <table class="table align-middle tabla-permisos">
            <thead><tr><th>Módulo</th><th class="text-center">Sin acceso</th><th class="text-center">Lectura</th><th class="text-center">Edición</th></tr></thead>
            <tbody>
            <c:forEach var="m" items="${modulos}">
                <tr>
                    <td><c:out value="${m.etiqueta}"/></td>
                    <td class="text-center"><input type="radio" class="form-check-input" name="nivel_${m.codigo}" value="NONE" aria-label="Sin acceso a ${m.etiqueta}" ${empty r.permisos[m.codigo] ? 'checked' : ''}></td>
                    <td class="text-center"><input type="radio" class="form-check-input" name="nivel_${m.codigo}" value="LECTURA" aria-label="Lectura de ${m.etiqueta}" ${r.permisos[m.codigo] == 'LECTURA' ? 'checked' : ''}></td>
                    <td class="text-center"><input type="radio" class="form-check-input" name="nivel_${m.codigo}" value="EDICION" aria-label="Edición de ${m.etiqueta}" ${r.permisos[m.codigo] == 'EDICION' ? 'checked' : ''} ${r.codigo == 'ADMIN' ? 'disabled' : ''}></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card-body border-top d-flex gap-2 align-items-center flex-wrap">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar rol</button>
        <a class="btn btn-outline-secondary" href="${ctx}/seguridad/roles">Cancelar</a>
        <c:if test="${r.codigo == 'ADMIN'}"><span class="text-muted small">El rol Administrador siempre conserva acceso total.</span></c:if>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
