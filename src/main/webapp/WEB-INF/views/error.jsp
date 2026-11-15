<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="es-PE">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error | Suntur ERP</title>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="tema-flotante"><button class="btn-tema" type="button" data-tema-toggle aria-label="Cambiar a modo oscuro" title="Cambiar a modo oscuro"><span class="material-symbols-outlined i-luna" aria-hidden="true">dark_mode</span><span class="material-symbols-outlined i-sol" aria-hidden="true">light_mode</span></button></div>
<div class="login-pagina">
    <div class="login-caja">
        <section class="login-lado">
            <span class="logo"><span class="material-symbols-outlined" aria-hidden="true">error</span></span>
            <h1><c:out value="${empty status ? 'Error' : status}"/></h1>
            <p>Algo no salió como esperábamos.</p>
        </section>
        <section class="login-form">
            <h2 class="mb-3">No se pudo completar la acción</h2>
            <p class="text-muted"><c:out value="${empty mensaje ? 'La página solicitada no está disponible o ocurrió un error inesperado.' : mensaje}"/></p>
            <a class="btn btn-primary" href="${ctx}/inicio"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver al inicio</a>
        </section>
    </div>
</div>
</body>
</html>
