<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Expediente de matrícula"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="resumen-alumno">
    <div><span class="k">Estudiante</span><span class="v"><c:out value="${m.estudiante}"/></span></div>
    <div><span class="k">DNI</span><span class="v"><c:out value="${m.dni}"/></span></div>
    <div><span class="k">Sección · Año</span><span class="v"><c:out value="${m.seccion}"/> · <c:out value="${m.anio}"/></span></div>
    <div><span class="k">Apoderado</span><span class="v"><c:out value="${empty m.apoderado ? '—' : m.apoderado}"/><c:if test="${not empty m.telefonoApoderado}"> · <c:out value="${m.telefonoApoderado}"/></c:if></span></div>
</div>

<form method="post" action="${ctx}/matriculas/${m.id}/expediente" style="max-width:720px" id="formMatricula">
    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">fact_check</span>Checklist de requisitos</div>
        <div class="card-body">
            <div class="progreso-docs"><span id="textoDocs">0 de 3 entregados</span><div class="barra"><span id="barraDocs" style="width:0"></span></div></div>
            <label class="check-doc"><input type="checkbox" name="docDni" value="true" ${m.docDni ? 'checked' : ''}><span><strong>Copia de DNI</strong><span class="d">Del estudiante</span></span></label>
            <label class="check-doc"><input type="checkbox" name="docPartida" value="true" ${m.docPartida ? 'checked' : ''}><span><strong>Partida de nacimiento</strong><span class="d">Original o copia certificada</span></span></label>
            <label class="check-doc"><input type="checkbox" name="docCertificado" value="true" ${m.docCertificado ? 'checked' : ''}><span><strong>Ficha única / Certificado de estudios</strong><span class="d">Del colegio de procedencia</span></span></label>
            <div class="alert alert-light border mt-3 mb-0 py-2 small" id="avisoFaltantes" hidden></div>
        </div>
    </div>

    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">flag</span>Estado de la matrícula</div>
        <div class="card-body">
            <div class="mb-3">
                <label class="form-label" for="estado">Estado</label>
                <select class="form-select" id="estado" name="estado">
                    <option value="ACTIVA" ${m.estado == 'ACTIVA' ? 'selected' : ''}>Activa — expediente completo</option>
                    <option value="EN_REVISION" ${m.estado == 'EN_REVISION' ? 'selected' : ''}>En revisión — faltan documentos</option>
                    <option value="OBSERVADA" ${m.estado == 'OBSERVADA' ? 'selected' : ''}>Observada — requiere subsanar algo</option>
                </select>
                <div class="form-text">Para anular la matrícula usa el botón Anular del listado.</div>
            </div>
            <div>
                <label class="form-label" for="observacion">Observación</label>
                <textarea class="form-control" id="observacion" name="observacion" rows="3" maxlength="250" placeholder="Qué falta o qué se debe subsanar (obligatoria si está Observada)."><c:out value="${m.observacion}"/></textarea>
            </div>
        </div>
    </div>

    <div class="d-flex gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar expediente</button>
        <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${m.anio}">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
