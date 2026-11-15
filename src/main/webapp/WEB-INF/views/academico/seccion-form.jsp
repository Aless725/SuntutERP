<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="${nueva ? 'Nueva sección' : 'Editar sección'}"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="secciones"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<form method="post" action="${ctx}/academico/secciones/guardar" class="card">
    <div class="card-body">
        <input type="hidden" name="id" value="${s.id}">
        <div class="row g-3">
            <div class="col-md-3"><label class="form-label" for="nivel">Nivel</label>
                <select class="form-select" id="nivel" name="nivel">
                    <option ${s.nivel == 'Primaria' ? 'selected' : ''}>Primaria</option>
                    <option ${s.nivel == 'Secundaria' ? 'selected' : ''}>Secundaria</option>
                </select></div>
            <div class="col-md-3"><label class="form-label" for="grado">Grado</label>
                <input class="form-control" type="number" id="grado" name="grado" min="1" max="6" value="${s.grado == 0 ? 1 : s.grado}" required></div>
            <div class="col-md-3"><label class="form-label" for="nombre">Sección</label>
                <input class="form-control" id="nombre" name="nombre" maxlength="2" pattern="[A-Za-z]{1,2}" value="<c:out value='${s.nombre}'/>" required>
                <div class="form-text text-muted">Una o dos letras (A, B, C).</div></div>
            <div class="col-md-3"><label class="form-label" for="vacantes">Aforo (vacantes)</label>
                <input class="form-control" type="number" id="vacantes" name="vacantes" min="1" max="60" value="${s.vacantes == 0 ? 30 : s.vacantes}" required>
                <div class="form-text text-muted">No puede ser menor a los matriculados.</div></div>
        </div>
    </div>
    <div class="card-body border-top d-flex gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar</button>
        <a class="btn btn-outline-secondary" href="${ctx}/academico/secciones">Cancelar</a>
    </div>
</form>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
