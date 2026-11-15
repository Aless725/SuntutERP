<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Ficha del docente"/>
<c:set var="nav" value="docentes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<form method="post" action="${ctx}/docentes/guardar" class="card">
    <input type="hidden" name="id" value="${d.id}">
    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">badge</span>
        <c:out value="${d.nombreCompleto}"/> <span class="text-muted ms-2"><c:out value="${d.correo}"/> · <c:out value="${d.rol}"/></span></div>
    <div class="card-body">
        <div class="row g-3">
            <div class="col-md-4">
                <label class="form-label" for="dni">DNI</label>
                <input class="form-control" id="dni" name="dni" inputmode="numeric" pattern="[0-9]{8}" maxlength="8" value="<c:out value='${d.dni}'/>">
            </div>
            <div class="col-md-4">
                <label class="form-label" for="telefono">Teléfono</label>
                <input class="form-control" id="telefono" name="telefono" inputmode="tel" maxlength="15" value="<c:out value='${d.telefono}'/>">
            </div>
            <div class="col-md-4">
                <label class="form-label" for="fechaIngreso">Fecha de ingreso</label>
                <input class="form-control" type="date" id="fechaIngreso" name="fechaIngreso" value="<c:out value='${d.fechaIngreso}'/>">
            </div>
            <div class="col-md-6">
                <label class="form-label" for="especialidad">Especialidad</label>
                <input class="form-control" id="especialidad" name="especialidad" maxlength="80" value="<c:out value='${d.especialidad}'/>">
            </div>
            <div class="col-md-6">
                <label class="form-label" for="direccion">Dirección</label>
                <input class="form-control" id="direccion" name="direccion" maxlength="150" value="<c:out value='${d.direccion}'/>">
            </div>
            <div class="col-md-4">
                <label class="form-label" for="condicion">Condición laboral</label>
                <select class="form-select" id="condicion" name="condicion">
                    <option value="">Sin especificar</option>
                    <option value="NOMBRADO" ${d.condicion == 'NOMBRADO' ? 'selected' : ''}>Nombrado</option>
                    <option value="CONTRATADO" ${d.condicion == 'CONTRATADO' ? 'selected' : ''}>Contratado</option>
                </select>
            </div>
            <div class="col-md-8">
                <label class="form-label" for="titulo">Título profesional</label>
                <input class="form-control" id="titulo" name="titulo" maxlength="100" value="<c:out value='${d.titulo}'/>" placeholder="Ej.: Licenciado en Educación Primaria">
            </div>
        </div>
    </div>

    <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">meeting_room</span>Secciones asignadas</div>
    <div class="card-body">
        <c:choose>
            <c:when test="${alcanceTotal}"><p class="text-muted mb-0">El rol <strong><c:out value="${d.rol}"/></strong> ve todas las secciones; no requiere asignación.</p></c:when>
            <c:otherwise>
                <div class="seccion-grid">
                    <c:forEach var="s" items="${secciones}">
                        <label class="opcion-seccion">
                            <input type="checkbox" name="secciones" value="${s.id}" ${seccionesDocente.contains(s.id) ? 'checked' : ''}>
                            <span><c:out value="${s.etiqueta}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card-body border-top d-flex gap-2">
        <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar ficha</button>
        <a class="btn btn-outline-secondary" href="${ctx}/docentes">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
