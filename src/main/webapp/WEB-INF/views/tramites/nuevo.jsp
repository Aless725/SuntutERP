<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Nuevo trámite"/>
<c:set var="nav" value="tramites"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Trámites">
    <a href="${ctx}/tramites">Bandeja</a>
    <a class="activo" href="${ctx}/tramites/nuevo">Nuevo trámite</a>
</nav>

<form method="post" action="${ctx}/tramites/guardar" style="max-width:920px">
    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">description</span>1. ¿Qué trámite se solicita?</div>
        <div class="card-body">
            <div class="tipos-tramite" role="radiogroup" aria-label="Tipo de trámite">
                <c:forEach var="t" items="${tipos}" varStatus="st">
                    <label class="tipo-tramite">
                        <input type="radio" name="tipo" value="${t.codigo}" data-etiqueta="<c:out value='${t.etiquetaDetalle}'/>" ${(tipoSel == t.codigo or (empty tipoSel and st.first)) ? 'checked' : ''} required>
                        <span class="tt-cuerpo">
                            <strong><c:out value="${t.nombre}"/></strong>
                            <span><c:out value="${t.descripcion}"/></span>
                            <span class="tt-pie"><c:choose><c:when test="${t.gratuito}">Gratis</c:when><c:otherwise>S/ <fmt:formatNumber value="${t.costo}" pattern="#,##0.00"/></c:otherwise></c:choose> · ${t.diasAtencion} día(s) hábiles</span>
                        </span>
                    </label>
                </c:forEach>
            </div>
        </div>
    </div>

    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">person_search</span>2. Estudiante y solicitante</div>
        <div class="card-body">
            <div class="row g-3">
                <div class="col-md-7">
                    <label class="form-label" for="estudiante">Estudiante (busca por DNI o apellido)</label>
                    <input class="form-control" id="estudiante" name="estudiante" list="listaEstudiantes" value="<c:out value='${dniSel}'/>" autocomplete="off" required placeholder="Escribe el DNI o el apellido">
                    <datalist id="listaEstudiantes">
                        <c:forEach var="e" items="${estudiantes}"><option value="<c:out value='${e.dni} · ${e.apellidos}, ${e.nombres}'/>"></option></c:forEach>
                    </datalist>
                </div>
                <div class="col-md-5">
                    <label class="form-label" for="solicitante">Solicitante</label>
                    <input class="form-control" id="solicitante" name="solicitante" maxlength="120" placeholder="Por defecto: el apoderado">
                </div>
                <div class="col-12">
                    <label class="form-label" for="detalle" id="etiquetaDetalle">Detalle (opcional)</label>
                    <input class="form-control" id="detalle" name="detalle" maxlength="200">
                </div>
            </div>
        </div>
    </div>

    <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">send</span>Registrar trámite</button>
    <a class="btn btn-outline-secondary" href="${ctx}/tramites">Cancelar</a>
</form>

<script>
(function () {
    var radios = document.querySelectorAll('input[name=tipo]');
    var etiqueta = document.getElementById('etiquetaDetalle');
    function pintar() {
        radios.forEach(function (r) { if (r.checked) { etiqueta.textContent = r.getAttribute('data-etiqueta'); } });
    }
    radios.forEach(function (r) { r.addEventListener('change', pintar); });
    pintar();
})();
</script>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
