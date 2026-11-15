<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="tramites"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<p class="text-muted" style="max-width:760px">Define el costo y el plazo de atención de cada trámite. Un trámite desactivado deja de ofrecerse al registrar nuevas solicitudes (los ya registrados no cambian).</p>

<div class="card">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead><tr><th>Trámite</th><th>Descripción</th><th style="width:130px">Costo (S/)</th><th style="width:120px">Días hábiles</th><th>Activo</th><th class="text-end"></th></tr></thead>
            <tbody>
            <c:forEach var="t" items="${tipos}">
                <tr>
                    <form id="f_${t.codigo}" method="post" action="${ctx}/configuracion/tramites/guardar"></form>
                    <td><strong><c:out value="${t.nombre}"/></strong><input form="f_${t.codigo}" type="hidden" name="codigo" value="${t.codigo}"></td>
                    <td><input form="f_${t.codigo}" class="form-control" name="descripcion" maxlength="200" value="<c:out value='${t.descripcion}'/>" aria-label="Descripción de <c:out value='${t.nombre}'/>"></td>
                    <td><input form="f_${t.codigo}" class="form-control" name="costo" inputmode="decimal" value="<fmt:formatNumber value='${t.costo}' pattern='0.00' groupingUsed='false'/>" required aria-label="Costo"></td>
                    <td><input form="f_${t.codigo}" class="form-control" type="number" name="dias" min="1" max="60" value="${t.diasAtencion}" required aria-label="Días de atención"></td>
                    <td><div class="form-check form-switch"><input form="f_${t.codigo}" class="form-check-input" type="checkbox" role="switch" name="activo" value="true" ${t.activo ? 'checked' : ''} aria-label="Activo"></div></td>
                    <td class="text-end"><button form="f_${t.codigo}" class="btn btn-sm btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar</button></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
