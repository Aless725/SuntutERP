<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Calificar tarea"/>
<c:set var="nav" value="notas"/>
<c:set var="puedeEditar" value="${permisos['NOTAS'] == 'EDICION' and periodo.abierto}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card mb-3">
    <div class="card-body">
        <div class="d-flex flex-wrap justify-content-between gap-2">
            <div>
                <h2 class="h5 mb-1"><c:out value="${tarea.titulo}"/></h2>
                <div class="text-muted small"><c:out value="${cursoNombre}"/> · <c:out value="${seccionNombre}"/> · <c:out value="${periodo.nombre}"/>
                    <c:if test="${not empty unidadEtiqueta}"> · <c:out value="${unidadEtiqueta}"/></c:if></div>
            </div>
            <div class="text-end small">
                <div><strong>Entrega:</strong> <c:out value="${empty tarea.fechaEntrega ? 'sin fecha' : tarea.fechaEntrega}"/></div>
                <div><strong>Peso:</strong> <c:out value="${tarea.peso}"/></div>
            </div>
        </div>
        <c:if test="${not empty tarea.descripcion}"><p class="mt-3 mb-0"><c:out value="${tarea.descripcion}"/></p></c:if>
        <c:if test="${not periodo.abierto}"><div class="aviso aviso-error mt-3 mb-0" role="status"><span class="material-symbols-outlined" aria-hidden="true">lock</span><span>Este bimestre está cerrado: las notas son de solo lectura.</span></div></c:if>
    </div>
</div>

<form method="post" action="${ctx}/notas/tareas/${tarea.id}/calificar">
    <div class="card">
        <div class="card-header"><span class="text-muted small" id="resumenNotas" aria-live="polite"></span></div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead><tr><th style="width:60px">N°</th><th>Estudiante</th><th style="width:130px">Nota (0-20)</th><th>Comentario</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${filas}" varStatus="st">
                    <tr>
                        <td>${st.count}</td>
                        <td><c:out value="${f.estudiante}"/></td>
                        <td><input class="form-control input-nota" type="text" inputmode="numeric" maxlength="2" ${puedeEditar ? '' : 'readonly'}
                                   name="nota_${f.matriculaId}" value="<c:out value='${f.valor}'/>" aria-label="Nota de <c:out value='${f.estudiante}'/>"></td>
                        <td><input class="form-control" type="text" maxlength="200" ${puedeEditar ? '' : 'readonly'}
                                   name="comentario_${f.matriculaId}" value="<c:out value='${f.comentario}'/>" placeholder="Opcional" aria-label="Comentario para <c:out value='${f.estudiante}'/>"></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty filas}"><tr><td colspan="4" class="tabla-vacia">No hay alumnos matriculados en esta sección.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
    <div class="d-flex flex-wrap gap-2 mt-3">
        <c:if test="${puedeEditar}"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar notas</button></c:if>
        <a class="btn btn-outline-secondary" href="${ctx}/notas?seccionId=${tarea.seccionId}&amp;cursoId=${tarea.cursoId}&amp;bimestre=${tarea.bimestre}"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver a las tareas</a>
        <span class="text-muted small align-self-center">Deja una nota vacía para quitarla. Después de calificar, usa <strong>Cerrar notas del bimestre</strong> para enviarlas a la boleta.</span>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
