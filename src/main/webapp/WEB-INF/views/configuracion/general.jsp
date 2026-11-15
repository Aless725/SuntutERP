<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="general"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<form method="post" action="${ctx}/configuracion/guardar" style="max-width:820px">
    <c:set var="grupoActual" value=""/>
    <c:forEach var="p" items="${parametros}">
        <c:if test="${p.grupo != grupoActual}">
            <c:if test="${not empty grupoActual}"></div></div></c:if>
            <c:set var="grupoActual" value="${p.grupo}"/>
            <div class="card mb-3">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">tune</span><c:out value="${p.grupo}"/></div>
                <div class="card-body">
        </c:if>
        <div class="param-fila">
            <div class="param-texto">
                <label class="form-label mb-0" for="${p.campo}"><c:out value="${p.etiqueta}"/></label>
                <span class="form-text d-block"><c:out value="${p.ayuda}"/></span>
            </div>
            <div class="param-campo">
                <c:choose>
                    <c:when test="${p.tipo == 'numero'}"><input class="form-control" type="number" id="${p.campo}" name="${p.campo}" min="${p.min}" max="${p.max}" value="<c:out value='${p.valor}'/>" required></c:when>
                    <c:when test="${p.tipo == 'hora'}"><input class="form-control" type="time" id="${p.campo}" name="${p.campo}" value="<c:out value='${p.valor}'/>" required></c:when>
                    <c:otherwise><input class="form-control" type="text" id="${p.campo}" name="${p.campo}" maxlength="${p.max}" value="<c:out value='${p.valor}'/>" ${p.min > 0 ? 'required' : ''}></c:otherwise>
                </c:choose>
                <c:if test="${p.modificado}"><span class="form-text">Por defecto: <c:out value="${p.porDefecto}"/></span></c:if>
            </div>
        </div>
    </c:forEach>
    <c:if test="${not empty grupoActual}"></div></div></c:if>

    <div class="d-flex flex-wrap gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar configuración</button>
    </div>
</form>

<form class="mt-3" method="post" action="${ctx}/configuracion/restablecer" data-confirmar="¿Volver todos los parámetros a sus valores por defecto?">
    <button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">restart_alt</span>Restablecer valores por defecto</button>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
