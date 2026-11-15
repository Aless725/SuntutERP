<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="es-PE">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Crear cuenta | Suntur ERP</title>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="tema-flotante"><button class="btn-tema" type="button" data-tema-toggle aria-label="Cambiar a modo oscuro" title="Cambiar a modo oscuro"><span class="material-symbols-outlined i-luna" aria-hidden="true">dark_mode</span><span class="material-symbols-outlined i-sol" aria-hidden="true">light_mode</span></button></div>
<div class="login-pagina">
    <div class="login-caja">
        <section class="login-lado">
            <span class="logo ${ie.tieneLogo ? 'logo-img' : ''}"><c:choose><c:when test="${ie.tieneLogo}"><img src="${ctx}${ie.logoUrl}" alt="" width="32" height="32"></c:when><c:otherwise><span class="material-symbols-outlined" aria-hidden="true">school</span></c:otherwise></c:choose></span>
            <h1>SUNTUR ERP</h1>
            <p><strong>Registro de docentes</strong></p>
            <p>Con tu cuenta podrás registrar calificaciones y asistencias de tus secciones.</p>
        </section>
        <section class="login-form">
            <h2 class="mb-3">Crear cuenta</h2>
            <c:if test="${not empty error}"><div class="aviso aviso-error" role="alert"><span class="material-symbols-outlined" aria-hidden="true">error</span><span><c:out value="${error}"/></span></div></c:if>
            <form method="post" action="${ctx}/registro">
                <div class="row g-3">
                    <div class="col-sm-6">
                        <label class="form-label" for="nombres">Nombres</label>
                        <input class="form-control" id="nombres" name="nombres" maxlength="80" value="<c:out value='${nombres}'/>" required>
                    </div>
                    <div class="col-sm-6">
                        <label class="form-label" for="apellidos">Apellidos</label>
                        <input class="form-control" id="apellidos" name="apellidos" maxlength="80" value="<c:out value='${apellidos}'/>" required>
                    </div>
                    <div class="col-12">
                        <label class="form-label" for="correo">Correo electrónico</label>
                        <div class="input-icono">
                            <span class="material-symbols-outlined" aria-hidden="true">mail</span>
                            <input class="form-control" type="email" id="correo" name="correo" maxlength="120" value="<c:out value='${correo}'/>" required>
                        </div>
                    </div>
                    <div class="col-12">
                        <label class="form-label" for="password">Contraseña (mínimo 8 caracteres)</label>
                        <div class="input-icono">
                            <span class="material-symbols-outlined" aria-hidden="true">lock</span>
                            <input class="form-control" type="password" id="password" name="password" minlength="8" required>
                        </div>
                    </div>
                    <div class="col-12">
                        <label class="form-label" for="confirmar">Confirmar contraseña</label>
                        <div class="input-icono">
                            <span class="material-symbols-outlined" aria-hidden="true">lock</span>
                            <input class="form-control" type="password" id="confirmar" name="confirmar" minlength="8" required>
                        </div>
                    </div>
                    <div class="col-12">
                        <button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">person_add</span>Crear cuenta</button>
                    </div>
                </div>
            </form>
            <p class="mt-3 mb-0 text-muted">¿Ya tienes cuenta? <a href="${ctx}/login">Inicia sesión</a></p>
        </section>
    </div>
</div>
</body>
</html>
