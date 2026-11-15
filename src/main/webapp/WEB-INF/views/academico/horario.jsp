<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Horario de la asignación"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="asignaciones"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>

<div class="card mb-3">
    <div class="card-body ficha-cabecera">
        <div>
            <h2 class="h4 mb-1"><c:out value="${a.curso}"/> · <c:out value="${a.seccion}"/></h2>
            <span class="text-muted">Docente: <strong class="text-body"><c:out value="${a.docente}"/></strong> · Año <c:out value="${a.anio}"/> · ${a.horasSemanales} h pedagógicas semanales</span>
        </div>
        <div class="acciones"><a class="btn btn-outline-secondary" href="${ctx}/academico/asignaciones?anio=${a.anio}&amp;nivel=${fn:startsWith(a.seccion, 'Secundaria') ? 'Secundaria' : 'Primaria'}&amp;seccion=${a.seccionId}"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver a la asignación</a></div>
    </div>
</div>

<div class="row g-3">
    <div class="col-12 col-lg-5">
        <form class="card" method="post" action="${ctx}/academico/asignaciones/${a.id}/horario/agregar">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">add_alarm</span>Agregar franja</div>
            <div class="card-body">
                <div class="row g-2">
                    <div class="col-12"><label class="form-label" for="dia">Día</label>
                        <select class="form-select" id="dia" name="dia">
                            <option value="1">Lunes</option><option value="2">Martes</option><option value="3">Miércoles</option>
                            <option value="4">Jueves</option><option value="5">Viernes</option></select></div>
                    <div class="col-6"><label class="form-label" for="inicio">Inicio</label>
                        <input class="form-control" type="time" id="inicio" name="inicio" min="07:00" max="17:00" required></div>
                    <div class="col-6"><label class="form-label" for="fin">Fin</label>
                        <input class="form-control" type="time" id="fin" name="fin" min="07:00" max="17:00" required></div>
                </div>
                <p class="small text-muted mt-2 mb-0">Se rechaza si el docente o la sección ya tienen clase a esa hora, o si se superan las horas asignadas.</p>
            </div>
            <div class="card-body border-top"><button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">add</span>Agregar</button></div>
        </form>
    </div>
    <div class="col-12 col-lg-7">
        <div class="card mb-3">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Franjas de este curso</div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead><tr><th>Día</th><th>Horario</th><th class="text-end">Acciones</th></tr></thead>
                    <tbody>
                    <c:forEach var="b" items="${bloques}">
                        <tr><td><c:out value="${b.diaNombre}"/></td><td><c:out value="${b.rango}"/></td>
                            <td class="text-end"><form class="d-inline" method="post" action="${ctx}/academico/asignaciones/${a.id}/horario/${b.id}/eliminar" data-confirmar="¿Quitar esta franja?">
                                <button class="btn btn-sm btn-outline-danger" type="submit"><span class="material-symbols-outlined" aria-hidden="true">delete</span>Quitar</button></form></td></tr>
                    </c:forEach>
                    <c:if test="${empty bloques}"><tr><td colspan="3" class="tabla-vacia">Aún no hay franjas.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">calendar_view_week</span>Semana completa del docente</div>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead><tr><th>Día</th><th>Horario</th><th>Curso</th><th>Sección</th></tr></thead>
                    <tbody>
                    <c:forEach var="b" items="${semanaDocente}">
                        <tr class="${b.asignacionId == a.id ? 'fila-resaltada' : ''}"><td><c:out value="${b.diaNombre}"/></td><td><c:out value="${b.rango}"/></td>
                            <td><c:out value="${b.curso}"/></td><td><c:out value="${b.seccion}"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty semanaDocente}"><tr><td colspan="4" class="tabla-vacia">Sin franjas registradas.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
