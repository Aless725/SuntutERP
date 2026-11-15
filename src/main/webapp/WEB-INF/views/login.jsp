<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="es-PE">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | Suntur ERP</title>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="tema-flotante"><button class="btn-tema" type="button" data-tema-toggle aria-label="Cambiar a modo oscuro" title="Cambiar a modo oscuro"><span class="material-symbols-outlined i-luna" aria-hidden="true">dark_mode</span><span class="material-symbols-outlined i-sol" aria-hidden="true">light_mode</span></button></div>
<div class="login-pagina">
    <div class="login-caja">
        <section class="login-lado">
            <span class="logo ${ie.tieneLogo ? 'logo-img' : ''}"><c:choose><c:when test="${ie.tieneLogo}"><img src="${ctx}${ie.logoUrl}" alt="" width="32" height="32"></c:when><c:otherwise><span class="material-symbols-outlined" aria-hidden="true">school</span></c:otherwise></c:choose></span>
            <h1>SUNTUR ERP</h1>
            <p><strong>I.E. San José Marello N° 1220</strong></p>
            <p>Gestión académica y administrativa: matrículas, calificaciones, asistencias y pagos en un solo lugar.</p>
        </section>
        <section class="login-form">
            <h2 class="mb-3">Iniciar sesión</h2>
            <c:if test="${not empty ok}"><div class="aviso aviso-ok"><span class="material-symbols-outlined" aria-hidden="true">check_circle</span><span><c:out value="${ok}"/></span></div></c:if>
            <c:if test="${not empty error}"><div class="aviso aviso-error" role="alert"><span class="material-symbols-outlined" aria-hidden="true">error</span><span><c:out value="${error}"/></span></div></c:if>
            <form method="post" action="${ctx}/login" autocomplete="on">
                <div class="mb-3">
                    <label class="form-label" for="correo">Correo electrónico</label>
                    <div class="input-icono">
                        <span class="material-symbols-outlined" aria-hidden="true">mail</span>
                        <input class="form-control" type="email" id="correo" name="correo" value="<c:out value='${correo}'/>" required autofocus>
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="password">Contraseña</label>
                    <div class="input-icono">
                        <span class="material-symbols-outlined" aria-hidden="true">lock</span>
                        <input class="form-control" type="password" id="password" name="password" required>
                    </div>
                </div>
                <button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">login</span>Ingresar</button>
            </form>
            <p class="mt-3 mb-0 text-muted">¿Eres docente y no tienes cuenta? <a href="${ctx}/registro">Regístrate</a></p>
        </section>
    </div>
</div>
</body>
</html>
