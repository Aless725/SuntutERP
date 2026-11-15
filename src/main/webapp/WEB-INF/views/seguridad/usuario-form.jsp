<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="${u.id == 0 ? 'Nuevo usuario' : 'Editar usuario'}"/>
<c:set var="nav" value="seguridad"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de seguridad">
    <a class="activo" href="${ctx}/seguridad">Usuarios</a>
    <a class="" href="${ctx}/seguridad/roles">Roles y permisos</a>
</nav>

<form method="post" action="${ctx}/seguridad/usuarios/guardar" class="card">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">badge</span>Datos de la cuenta</div>
    <div class="card-body">
        <input type="hidden" name="id" value="${u.id}">
        <div class="row g-3">
            <div class="col-md-6">
                <label class="form-label" for="nombres">Nombres</label>
                <input class="form-control" id="nombres" name="nombres" maxlength="80" value="<c:out value='${u.nombres}'/>" required>
            </div>
            <div class="col-md-6">
                <label class="form-label" for="apellidos">Apellidos</label>
                <input class="form-control" id="apellidos" name="apellidos" maxlength="80" value="<c:out value='${u.apellidos}'/>" required>
            </div>
            <div class="col-md-6">
                <label class="form-label" for="correo">Correo electrónico</label>
                <input class="form-control" type="email" id="correo" name="correo" maxlength="120" value="<c:out value='${u.correo}'/>" required>
            </div>
            <div class="col-md-3">
                <label class="form-label" for="rol">Rol</label>
                <select class="form-select" id="rol" name="rol" required>
                    <c:forEach var="r" items="${roles}">
                        <option value="${r.codigo}" ${r.codigo == u.rol ? 'selected' : ''}><c:out value="${r.nombre}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3 d-flex align-items-end">
                <div class="form-check form-switch mb-2">
                    <input class="form-check-input" type="checkbox" role="switch" id="activo" name="activo" ${u.id == 0 || u.activo ? 'checked' : ''}>
                    <label class="form-check-label" for="activo">Cuenta activa</label>
                </div>
            </div>
            <div class="col-md-6">
                <label class="form-label" for="clave">${u.id == 0 ? 'Contraseña' : 'Nueva contraseña'}</label>
                <input class="form-control" type="password" id="clave" name="clave" minlength="8" ${u.id == 0 ? 'required' : ''} autocomplete="new-password">
                <div class="form-text text-muted">Mínimo 8 caracteres.${u.id == 0 ? '' : ' Déjala vacía para no cambiarla.'}</div>
            </div>
            <div class="col-md-6">
                <label class="form-label" for="confirmar">Confirmar contraseña</label>
                <input class="form-control" type="password" id="confirmar" name="confirmar" minlength="8" ${u.id == 0 ? 'required' : ''} autocomplete="new-password">
            </div>
        </div>
    </div>

    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">meeting_room</span>Secciones asignadas</div>
    <div class="card-body">
        <p class="text-muted small mb-3">Se aplican solo a roles que <strong>no</strong> ven todas las secciones (por ejemplo, Docente). Un rol con acceso total ignora esta lista.</p>
        <div class="seccion-grid">
            <c:forEach var="s" items="${secciones}">
                <label class="opcion-seccion">
                    <input type="checkbox" name="secciones" value="${s.id}" ${seleccionadas.contains(s.id) ? 'checked' : ''}>
                    <span><c:out value="${s.etiqueta}"/></span>
                </label>
            </c:forEach>
        </div>
    </div>

    <div class="card-body border-top d-flex gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar usuario</button>
        <a class="btn btn-outline-secondary" href="${ctx}/seguridad">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
