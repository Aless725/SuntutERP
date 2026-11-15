<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Calificaciones"/>
<c:set var="nav" value="notas"/>
<c:set var="minima" value="${empty notaMinima ? 11 : notaMinima}"/>
<c:set var="puedeEditar" value="${permisos['NOTAS'] == 'EDICION'}"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<c:choose>
<c:when test="${sinAsignaciones}">
    <div class="card"><div class="card-body vacio-grafico">
        <span class="material-symbols-outlined" aria-hidden="true">assignment_late</span>
        <strong>Aún no tienes cursos asignados</strong>
        <span class="text-muted">Pide a la administración que te asigne cursos y secciones en Estructura académica › Asignación docente.</span>
    </div></div>
</c:when>
<c:otherwise>

<div class="card mb-3">
    <div class="card-body">
        <form class="row g-3 align-items-end" method="get" action="${ctx}/notas" data-autosubmit>
            <input type="hidden" name="bimestre" value="${bimestre}">
            <div class="col-md-5">
                <label class="form-label" for="seccionId">Sección</label>
                <select class="form-select" id="seccionId" name="seccionId">
                    <option value="">Seleccione una sección</option>
                    <c:forEach var="s" items="${secciones}">
                        <option value="${s.id}" ${s.id == seccionId ? 'selected' : ''}><c:out value="${s.etiqueta}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-5">
                <label class="form-label" for="cursoId">Curso</label>
                <select class="form-select" id="cursoId" name="cursoId" ${empty seccionId ? 'disabled' : ''}>
                    <option value="">${empty seccionId ? 'Primero elige la sección' : 'Seleccione un curso'}</option>
                    <c:forEach var="c" items="${cursos}">
                        <option value="${c.id}" ${c.id == cursoId ? 'selected' : ''}><c:out value="${c.nombre}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2"><button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">refresh</span>Cargar</button></div>
        </form>
        <c:if test="${not empty seccionId and empty cursos}">
            <p class="text-muted small mb-0 mt-3">No tienes cursos asignados en esta sección.</p>
        </c:if>
    </div>
</div>

<c:if test="${not empty seccionId and not empty cursoId and not empty matriz}">

    <div class="filtros-estado" role="group" aria-label="Bimestres">
        <c:forEach var="p" items="${bimestres}">
            <a class="filtro-pill ${p.numero == bimestre ? 'activo' : ''}" href="${ctx}/notas?seccionId=${seccionId}&amp;cursoId=${cursoId}&amp;bimestre=${p.numero}">
                <c:out value="${p.nombre}"/> <span class="n"><c:out value="${p.abierto ? 'Abierto' : 'Cerrado'}"/></span>
            </a>
        </c:forEach>
    </div>

    <div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
        <div>
            <h2 class="h5 mb-0"><c:out value="${curso.nombre}"/></h2>
            <span class="text-muted small"><c:out value="${periodo.nombre}"/> · <c:out value="${periodo.fechaInicio}"/> al <c:out value="${periodo.fechaFin}"/>
                <c:if test="${not periodo.abierto}"> · <strong>Cerrado: solo lectura</strong></c:if></span>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-outline-secondary" href="${ctx}/notas/programacion?cursoId=${cursoId}"><span class="material-symbols-outlined" aria-hidden="true">event_note</span>Programación</a>
            <c:if test="${puedeEditar and periodo.abierto}">
                <a class="btn btn-primary" href="${ctx}/notas/tareas/nueva?seccionId=${seccionId}&amp;cursoId=${cursoId}&amp;bimestre=${bimestre}"><span class="material-symbols-outlined" aria-hidden="true">add_task</span>Nueva tarea</a>
            </c:if>
        </div>
    </div>

    <%-- ================= Tareas del bimestre ================= --%>
    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">assignment</span>Tareas del bimestre</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead><tr><th>Tarea</th><th>Entrega</th><th class="text-center">Peso</th><th style="min-width:150px">Calificadas</th><th class="text-center">Promedio</th><th class="text-end">Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="t" items="${matriz.tareas}">
                    <tr>
                        <td>
                            <a class="enlace-fila" href="${ctx}/notas/tareas/${t.id}"><c:out value="${t.titulo}"/></a>
                            <c:if test="${not empty t.unidad}"><span class="sub-dato"><c:out value="${t.unidad}"/></span></c:if>
                        </td>
                        <td class="text-nowrap"><c:out value="${empty t.fechaEntrega ? '—' : t.fechaEntrega}"/></td>
                        <td class="text-center"><c:out value="${t.peso}"/></td>
                        <td>
                            <div class="d-flex align-items-center gap-2">
                                <span class="barra flex-grow-1 mb-0"><span style="width:${t.porcentaje}%"></span></span>
                                <span class="small text-nowrap"><c:out value="${t.calificadas}"/>/<c:out value="${t.totalAlumnos}"/></span>
                            </div>
                        </td>
                        <td class="text-center <c:if test="${not empty t.promedio and t.promedio < minima}">nota-baja</c:if>">
                            <c:choose><c:when test="${not empty t.promedio}"><fmt:formatNumber value="${t.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when><c:otherwise>—</c:otherwise></c:choose>
                        </td>
                        <td class="text-end text-nowrap">
                            <span class="acciones-fila">
                                <a class="btn btn-sm btn-primary" href="${ctx}/notas/tareas/${t.id}"><span class="material-symbols-outlined" aria-hidden="true">edit_note</span>${periodo.abierto ? 'Calificar' : 'Ver'}</a>
                                <c:if test="${puedeEditar and periodo.abierto}">
                                    <a class="btn btn-sm btn-outline-secondary btn-icono" href="${ctx}/notas/tareas/${t.id}/editar" title="Editar tarea" aria-label="Editar tarea"><span class="material-symbols-outlined" aria-hidden="true">edit</span></a>
                                    <form class="d-inline" method="post" action="${ctx}/notas/tareas/${t.id}/eliminar" data-confirmar="¿Eliminar la tarea y todas sus notas?">
                                        <button class="btn btn-sm btn-outline-danger btn-icono" type="submit" title="Eliminar tarea" aria-label="Eliminar tarea"><span class="material-symbols-outlined" aria-hidden="true">delete</span></button>
                                    </form>
                                </c:if>
                            </span>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty matriz.tareas}">
                    <tr><td colspan="6" class="tabla-vacia">Aún no hay tareas en este bimestre.<c:if test="${puedeEditar and periodo.abierto}"> Crea la primera con <strong>Nueva tarea</strong>.</c:if></td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <%-- ================= Cuadro del bimestre y cierre ================= --%>
    <c:if test="${not empty matriz.tareas}">
    <div class="card">
        <div class="card-header justify-content-between">
            <span class="d-inline-flex align-items-center gap-2"><span class="material-symbols-outlined" aria-hidden="true">table_chart</span>Cuadro del bimestre</span>
            <c:if test="${puedeEditar and periodo.abierto}">
                <form method="post" action="${ctx}/notas/bimestre/cerrar" data-confirmar="Se registrará en la boleta el promedio de cada alumno. Podrás volver a cerrar si cambias alguna nota. ¿Continuar?">
                    <input type="hidden" name="seccionId" value="${seccionId}">
                    <input type="hidden" name="cursoId" value="${cursoId}">
                    <input type="hidden" name="bimestre" value="${bimestre}">
                    <button class="btn btn-sm btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">lock_clock</span>Cerrar notas del bimestre</button>
                </form>
            </c:if>
        </div>
        <div class="card-body border-bottom py-2 small text-muted">
            El promedio de cada alumno es el promedio ponderado de sus tareas (según el peso). Al cerrar las notas se registra en la boleta.
            <c:if test="${matriz.pendientesDeCierre > 0}"><strong class="text-dark"><c:out value="${matriz.pendientesDeCierre}"/> alumno(s) con nota pendiente de cierre.</strong></c:if>
        </div>
        <div class="table-responsive">
            <table class="table align-middle mb-0 tabla-matriz">
                <thead>
                    <tr>
                        <th>Estudiante</th>
                        <c:forEach var="t" items="${matriz.tareas}"><th class="text-center" title="<c:out value='${t.titulo}'/>"><c:out value="${fn:length(t.titulo) > 14 ? fn:substring(t.titulo, 0, 14).concat('…') : t.titulo}"/></th></c:forEach>
                        <th class="text-center">Promedio</th>
                        <th class="text-center">En boleta</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="f" items="${matriz.filas}">
                    <tr>
                        <td><c:out value="${f.estudiante}"/></td>
                        <c:forEach var="v" items="${f.valores}">
                            <td class="text-center ${not empty v and v < minima ? 'nota-baja' : ''}"><c:out value="${empty v ? '—' : v}"/></td>
                        </c:forEach>
                        <td class="text-center fw-bold ${not empty f.promedio and f.promedio < minima ? 'nota-baja' : ''}">
                            <c:choose><c:when test="${not empty f.promedio}"><fmt:formatNumber value="${f.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when><c:otherwise>—</c:otherwise></c:choose>
                        </td>
                        <td class="text-center">
                            <c:choose>
                                <c:when test="${empty f.notaRegistrada}"><span class="etiqueta-estado e-pendiente">Sin cerrar</span></c:when>
                                <c:when test="${f.desactualizada}"><span class="etiqueta-estado e-observada" title="La nota en la boleta es distinta al promedio actual">${f.notaRegistrada} · desactualizada</span></c:when>
                                <c:otherwise><span class="etiqueta-estado e-activa">${f.notaRegistrada}</span></c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty matriz.filas}"><tr><td colspan="${fn:length(matriz.tareas) + 3}" class="tabla-vacia">No hay alumnos matriculados en esta sección.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
    </c:if>
</c:if>

<c:if test="${empty seccionId or empty cursoId}">
    <div class="card"><div class="card-body vacio-grafico">
        <span class="material-symbols-outlined" aria-hidden="true">touch_app</span>
        <strong>Elige una sección y un curso</strong>
        <span class="text-muted">Solo aparecen los cursos que tienes asignados. Luego crea tareas, califica y cierra las notas del bimestre.</span>
    </div></div>
</c:if>

</c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
