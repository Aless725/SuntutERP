<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="tb tb-docente">
<section class="tb-card tb-hero">
    <p class="tb-fecha"><c:out value="${fechaHoy}"/></p>
    <h2>Hola, <c:out value="${usuarioActual.nombres}"/></h2>
    <nav class="tb-acciones" aria-label="Acciones frecuentes">
        <c:if test="${permisos['ASISTENCIAS'] != null}"><a class="tb-accion principal-accion" href="${ctx}/asistencias"><span class="material-symbols-outlined" aria-hidden="true">event_available</span>Registrar asistencia</a></c:if>
        <c:if test="${permisos['NOTAS'] != null}"><a class="tb-accion" href="${ctx}/notas"><span class="material-symbols-outlined" aria-hidden="true">grading</span>Calificar</a></c:if>
        <c:if test="${permisos['SESIONES'] != null}"><a class="tb-accion" href="${ctx}/sesiones"><span class="material-symbols-outlined" aria-hidden="true">calendar_view_week</span>Mis sesiones</a></c:if>
        <c:if test="${permisos['PROGRAMACION'] != null}"><a class="tb-accion" href="${ctx}/programacion"><span class="material-symbols-outlined" aria-hidden="true">stacks</span>Programación</a></c:if>
    </nav>
</section>

<div class="tb-kpis">
    <div class="tb-card tb-kpi">
        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">menu_book</span></span>
        <span class="tb-kpi-etiqueta">Mis cursos</span>
        <strong><c:out value="${fn:length(cursos)}"/></strong>
        <span class="tb-sub">Curso y sección asignados</span>
    </div>
    <div class="tb-card tb-kpi">
        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">group</span></span>
        <span class="tb-kpi-etiqueta">Mis estudiantes</span>
        <strong><c:out value="${totalAlumnos}"/></strong>
        <span class="tb-sub">En <c:out value="${totalSecciones}"/> <c:out value="${totalSecciones == 1 ? 'sección' : 'secciones'}"/></span>
    </div>
    <div class="tb-card tb-kpi">
        <span class="tb-icono oro"><span class="material-symbols-outlined" aria-hidden="true">grading</span></span>
        <span class="tb-kpi-etiqueta">Tareas por calificar</span>
        <strong><c:out value="${fn:length(porCalificar)}"/></strong>
        <span class="tb-sub">Del <c:out value="${periodo.nombre}"/></span>
    </div>
    <div class="tb-card tb-kpi">
        <span class="tb-icono oro"><span class="material-symbols-outlined" aria-hidden="true">edit_calendar</span></span>
        <span class="tb-kpi-etiqueta">Asistencia pendiente</span>
        <strong><c:out value="${sinAsistencia}"/></strong>
        <span class="tb-sub">Secciones sin completar hoy</span>
    </div>
</div>

<div class="tb-rejilla">
    <div class="tb-columna">
        <section class="tb-card">
            <div class="tb-card-cab"><h3>Tareas por calificar</h3><c:if test="${permisos['NOTAS'] != null}"><a class="tb-ver" href="${ctx}/notas">Ver todo</a></c:if></div>
            <ul class="tb-lista">
                <c:forEach var="t" items="${porCalificar}" end="5">
                    <li><a href="${ctx}/notas/tareas/${t.id}">
                        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">assignment</span></span>
                        <span class="tb-texto"><strong><c:out value="${t.titulo}"/></strong><span><c:out value="${t.curso}"/> · <c:out value="${t.seccion}"/></span>
                            <span class="tb-progreso mini"><span style="width:${t.porcentaje}%"></span></span></span>
                        <span class="tb-dato">Faltan <c:out value="${t.faltan}"/></span>
                    </a></li>
                </c:forEach>
            </ul>
            <c:if test="${empty porCalificar}"><div class="vacio-grafico ok"><span class="material-symbols-outlined" aria-hidden="true">task_alt</span><strong>Nada por calificar</strong><span class="text-muted">No hay tareas de este bimestre con notas pendientes.</span></div></c:if>
        </section>

        <section class="tb-card">
            <div class="tb-card-cab"><h3>Mis cursos</h3></div>
            <ul class="tb-lista tb-doble">
                <c:forEach var="a" items="${cursos}">
                    <li><a href="${ctx}/notas?seccionId=${a.seccionId}&amp;cursoId=${a.cursoId}">
                        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">menu_book</span></span>
                        <span class="tb-texto"><strong><c:out value="${a.curso}"/></strong><span><c:out value="${a.seccion}"/> · <c:out value="${empty alumnosPorSeccion[a.seccionId] ? 0 : alumnosPorSeccion[a.seccionId]}"/> alumnos</span></span>
                    </a></li>
                </c:forEach>
            </ul>
            <c:if test="${empty cursos}"><p class="tb-vacio">Aún no tienes cursos asignados. Pídelo a dirección o secretaría.</p></c:if>
        </section>
<%@ include file="/WEB-INF/views/fragments/tablero-promedios.jspf" %>
    </div>

    <div class="tb-columna">
        <section class="tb-card">
            <div class="tb-card-cab">
                <h3><c:choose><c:when test="${clasesSonDeHoy}">Mis clases de hoy</c:when><c:otherwise>Próximas clases</c:otherwise></c:choose></h3>
                <c:if test="${not clasesSonDeHoy and not empty clases}"><span class="tb-chip-estado"><c:out value="${clases[0].diaNombre}"/></span></c:if>
            </div>
            <ul class="tb-lista">
                <c:forEach var="b" items="${clases}">
                    <li><span class="tb-fila">
                        <span class="tb-hora"><c:out value="${b.inicio}"/><span><c:out value="${b.fin}"/></span></span>
                        <span class="tb-texto"><strong><c:out value="${b.curso}"/></strong><span><c:out value="${b.seccion}"/></span></span>
                    </span></li>
                </c:forEach>
            </ul>
            <c:if test="${empty clases}"><p class="tb-vacio">No tienes horario registrado todavía.</p></c:if>
        </section>

        <c:if test="${permisos['ASISTENCIAS'] != null}">
            <section class="tb-card">
                <div class="tb-card-cab"><h3>Asistencia de hoy</h3></div>
                <ul class="tb-lista">
                    <c:forEach var="s" items="${asistencia}">
                        <li><a href="${ctx}/asistencias?seccionId=${s.id}&amp;fecha=${hoyIso}">
                            <span class="tb-icono ${s.completa ? 'ok' : 'oro'}"><span class="material-symbols-outlined" aria-hidden="true">${s.completa ? 'check' : 'schedule'}</span></span>
                            <span class="tb-texto"><strong><c:out value="${s.seccion}"/></strong><span><c:out value="${s.completa ? 'Registrada' : 'Pendiente'}"/></span></span>
                            <span class="tb-dato"><c:out value="${s.marcados}"/>/<c:out value="${s.total}"/></span>
                        </a></li>
                    </c:forEach>
                </ul>
                <c:if test="${empty asistencia}"><p class="tb-vacio">Tus secciones aún no tienen alumnos matriculados.</p></c:if>
            </section>
        </c:if>
<%@ include file="/WEB-INF/views/fragments/tablero-periodo.jspf" %>
    </div>
</div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
