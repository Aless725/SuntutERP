<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="institucion"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<p class="text-muted" style="max-width:760px">Estos datos aparecen en el menú, el inicio de sesión y en los documentos que imprime el sistema (constancias, certificados, libretas y trámites).</p>

<div class="row g-3">
    <div class="col-lg-4">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">image</span>Logo de la institución</div>
            <div class="card-body">
                <div class="logo-vista" aria-live="polite">
                    <c:choose>
                        <c:when test="${ie.tieneLogo}"><img id="vistaLogo" src="${ctx}${ie.logoUrl}" alt="Logo actual de la institución"></c:when>
                        <c:otherwise><img id="vistaLogo" alt="" hidden><div class="logo-vacio" id="sinLogo"><span class="material-symbols-outlined" aria-hidden="true">school</span><span>Aún no hay logo</span></div></c:otherwise>
                    </c:choose>
                </div>
                <form method="post" action="${ctx}/configuracion/institucion/logo" enctype="multipart/form-data">
                    <label class="form-label" for="logo">Subir imagen</label>
                    <input class="form-control mb-2" type="file" id="logo" name="logo" accept="image/png,image/jpeg,image/webp" required data-vista-previa="#vistaLogo">
                    <div class="form-text mb-3">PNG, JPG o WEBP, hasta 1 MB. Se recomienda un fondo transparente y formato cuadrado.</div>
                    <button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">upload</span>Guardar logo</button>
                </form>
                <c:if test="${ie.tieneLogo}">
                    <form class="mt-2" method="post" action="${ctx}/configuracion/institucion/logo/quitar" data-confirmar="¿Quitar el logo? Los documentos volverán a mostrar el icono por defecto.">
                        <button class="btn btn-outline-danger w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Quitar logo</button>
                    </form>
                </c:if>
            </div>
        </div>
    </div>

    <div class="col-lg-8">
        <form method="post" action="${ctx}/configuracion/institucion/guardar">
            <div class="card mb-3">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">domain</span>Datos generales</div>
                <div class="card-body">
                    <c:forEach var="p" items="${parametros}">
                        <div class="param-fila">
                            <div class="param-texto">
                                <label class="form-label mb-0" for="${p.campo}"><c:out value="${p.etiqueta}"/></label>
                                <span class="form-text d-block"><c:out value="${p.ayuda}"/></span>
                            </div>
                            <div class="param-campo">
                                <input class="form-control" type="text" id="${p.campo}" name="${p.campo}" maxlength="${p.max}" value="<c:out value='${p.valor}'/>" ${p.min > 0 ? 'required' : ''}>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
            <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar datos</button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
