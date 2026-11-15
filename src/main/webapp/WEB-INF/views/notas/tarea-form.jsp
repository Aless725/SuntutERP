<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="${tarea.id == 0 ? 'Nueva tarea' : 'Editar tarea'}"/>
<c:set var="nav" value="notas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="resumen-alumno">
    <div><span class="k">Sección</span><span class="v"><c:out value="${seccionNombre}"/></span></div>
    <div><span class="k">Curso</span><span class="v"><c:out value="${cursoNombre}"/></span></div>
    <div><span class="k">Bimestre</span><span class="v"><c:out value="${periodo.nombre}"/> · <c:out value="${periodo.fechaInicio}"/> al <c:out value="${periodo.fechaFin}"/></span></div>
</div>

<form method="post" action="${ctx}/notas/tareas/guardar" style="max-width:760px">
    <input type="hidden" name="id" value="${tarea.id}">
    <input type="hidden" name="seccionId" value="${tarea.seccionId}">
    <input type="hidden" name="cursoId" value="${tarea.cursoId}">
    <input type="hidden" name="bimestre" value="${tarea.bimestre}">
    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">assignment</span>Datos de la tarea</div>
        <div class="card-body">
            <div class="mb-3">
                <label class="form-label" for="titulo">Título</label>
                <input class="form-control" id="titulo" name="titulo" maxlength="150" required value="<c:out value='${tarea.titulo}'/>"
                       placeholder="Ej.: Realizar una infografía sobre el arte del Perú en la época virreinal">
            </div>
            <div class="mb-3">
                <label class="form-label" for="descripcion">Indicaciones <span class="text-muted fw-normal">(opcional)</span></label>
                <textarea class="form-control" id="descripcion" name="descripcion" rows="3" maxlength="500"
                          placeholder="Qué deben entregar, criterios de evaluación, materiales…"><c:out value="${tarea.descripcion}"/></textarea>
            </div>
            <div class="row g-3">
                <div class="col-md-5">
                    <label class="form-label" for="unidadId">Unidad de aprendizaje <span class="text-muted fw-normal">(opcional)</span></label>
                    <select class="form-select" id="unidadId" name="unidadId">
                        <option value="">Sin unidad</option>
                        <c:forEach var="u" items="${unidades}">
                            <option value="${u.id}" ${u.id == tarea.unidadId ? 'selected' : ''}><c:out value="${u.etiqueta}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label" for="fechaEntrega">Fecha de entrega</label>
                    <input class="form-control" type="date" id="fechaEntrega" name="fechaEntrega" value="${tarea.fechaEntrega}">
                </div>
                <div class="col-md-3">
                    <label class="form-label" for="peso">Peso (1 a 5)</label>
                    <input class="form-control" type="number" id="peso" name="peso" min="1" max="5" value="${tarea.peso}" required>
                </div>
            </div>
            <p class="form-text mt-2 mb-0">El peso indica cuánto cuenta esta tarea en el promedio del bimestre (una tarea de peso 2 cuenta el doble que una de peso 1).</p>
        </div>
    </div>
    <div class="d-flex gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>${tarea.id == 0 ? 'Crear y calificar' : 'Guardar cambios'}</button>
        <a class="btn btn-outline-secondary" href="${ctx}/notas?seccionId=${tarea.seccionId}&amp;cursoId=${tarea.cursoId}&amp;bimestre=${tarea.bimestre}">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
