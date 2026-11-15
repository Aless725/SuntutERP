<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Nueva matrícula"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<form method="post" action="${ctx}/matriculas/guardar" id="formMatricula">
    <input type="hidden" name="anio" value="${anioForm}">
    <div class="row g-3">
        <div class="col-lg-7">
            <div class="card mb-3">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Datos de la matrícula</div>
                <div class="card-body">
                    <div class="mb-3">
                        <label class="form-label" for="anioSel">Año lectivo</label>
                        <select class="form-select" id="anioSel" data-cambiar-anio="${ctx}/matriculas/nueva?anio=">
                            <c:forEach var="a" items="${anios}">
                                <option value="${a.anio}" ${a.anio == anioForm ? 'selected' : ''}><c:out value="${a.anio}"/><c:if test="${a.actual}"> (actual)</c:if><c:if test="${not a.abierto}"> · cerrado</c:if></option>
                            </c:forEach>
                            <c:if test="${empty anios}"><option value="${anioForm}" selected>${anioForm}</option></c:if>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="buscarEstudiante">Estudiante</label>
                        <input class="form-control mb-2" type="search" id="buscarEstudiante" placeholder="Filtrar por DNI o nombre…" autocomplete="off">
                        <select class="form-select" id="estudianteId" name="estudianteId" required size="1">
                            <option value="">Seleccione un estudiante</option>
                            <c:forEach var="e" items="${estudiantes}">
                                <option value="${e.id}" ${e.id == estudianteSel ? 'selected' : ''}><c:out value="${e.dni} - ${e.nombreCompleto}"/></option>
                            </c:forEach>
                        </select>
                        <div class="form-text">¿No aparece? <a href="${ctx}/estudiantes/nuevo">Registrar un estudiante nuevo</a>.</div>
                    </div>
                    <div class="mb-1">
                        <span class="form-label d-block" id="lblSeccion">Sección (aforo del año ${anioForm})</span>
                        <div class="seccion-grid" role="radiogroup" aria-labelledby="lblSeccion">
                            <c:forEach var="s" items="${secciones}">
                                <label class="opcion-seccion-aforo ${s.llena ? 'llena' : ''}">
                                    <span class="top"><input type="radio" name="seccionId" value="${s.id}" required ${s.llena ? 'disabled' : ''} ${s.id == seccionSel ? 'checked' : ''}><c:out value="${s.etiqueta}"/></span>
                                    <span class="barra ${s.llena ? 'barra-llena' : ''}"><span style="width:${s.porcentaje}%"></span></span>
                                    <small><c:choose><c:when test="${s.llena}">Sin vacantes (${s.matriculados}/${s.vacantes})</c:when><c:otherwise>${s.disponibles} vacantes · ${s.matriculados}/${s.vacantes}</c:otherwise></c:choose></small>
                                </label>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-lg-5">
            <div class="card mb-3">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">fact_check</span>Expediente del alumno</div>
                <div class="card-body">
                    <p class="text-muted small mb-3">Marca los documentos que el apoderado ya entregó. Con los tres, la matrícula queda <strong>Activa</strong>; si falta alguno, queda <strong>En revisión</strong>.</p>
                    <div class="progreso-docs"><span id="textoDocs">0 de 3 entregados</span><div class="barra"><span id="barraDocs" style="width:0"></span></div></div>
                    <label class="check-doc"><input type="checkbox" name="docDni" value="true" ${docDni ? 'checked' : ''}><span><strong>Copia de DNI</strong><span class="d">Del estudiante</span></span></label>
                    <label class="check-doc"><input type="checkbox" name="docPartida" value="true" ${docPartida ? 'checked' : ''}><span><strong>Partida de nacimiento</strong><span class="d">Original o copia certificada</span></span></label>
                    <label class="check-doc"><input type="checkbox" name="docCertificado" value="true" ${docCertificado ? 'checked' : ''}><span><strong>Ficha única / Certificado de estudios</strong><span class="d">Del colegio de procedencia</span></span></label>
                    <div class="mt-3">
                        <label class="form-label" for="observacion">Observación <span class="text-muted fw-normal">(opcional)</span></label>
                        <textarea class="form-control" id="observacion" name="observacion" rows="2" maxlength="250" placeholder="Ej.: El apoderado traerá la partida el lunes."><c:out value="${observacion}"/></textarea>
                    </div>
                </div>
            </div>
            <div class="d-flex gap-2">
                <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">check</span>Matricular</button>
                <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${anioForm}">Cancelar</a>
            </div>
        </div>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
