<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="tb">
<%-- ================= Saludo y acciones frecuentes ================= --%>
<section class="tb-card tb-hero">
    <p class="tb-fecha"><c:out value="${fechaHoy}"/></p>
    <h2>Hola, <c:out value="${usuarioActual.nombres}"/></h2>
    <nav class="tb-acciones" aria-label="Acciones frecuentes">
        <c:if test="${permisos['MATRICULAS'] == 'EDICION'}"><a class="tb-accion principal-accion" href="${ctx}/matriculas/nueva"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Nueva matrícula</a></c:if>
        <c:if test="${permisos['ESTUDIANTES'] == 'EDICION'}"><a class="tb-accion" href="${ctx}/estudiantes/nuevo"><span class="material-symbols-outlined" aria-hidden="true">person_add</span>Nuevo estudiante</a></c:if>
        <c:if test="${permisos['TRAMITES'] == 'EDICION'}"><a class="tb-accion" href="${ctx}/tramites/nuevo"><span class="material-symbols-outlined" aria-hidden="true">note_add</span>Nuevo trámite</a></c:if>
        <c:if test="${permisos['ASISTENCIAS'] != null}"><a class="tb-accion" href="${ctx}/asistencias"><span class="material-symbols-outlined" aria-hidden="true">event_available</span>Asistencia</a></c:if>
        <c:if test="${permisos['REPORTES'] != null}"><a class="tb-accion" href="${ctx}/reportes"><span class="material-symbols-outlined" aria-hidden="true">bar_chart</span>Reportes</a></c:if>
    </nav>
</section>

<%-- ================= Indicadores ================= --%>
<div class="tb-kpis">
    <div class="tb-card tb-kpi">
        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">group</span></span>
        <span class="tb-kpi-etiqueta">Estudiantes activos</span>
        <strong><c:out value="${resumen.estudiantes}"/></strong>
        <span class="tb-sub">Registrados en el sistema</span>
    </div>
    <div class="tb-card tb-kpi">
        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span></span>
        <span class="tb-kpi-etiqueta">Matrículas <c:out value="${anioActual}"/></span>
        <strong><c:out value="${resumen.matriculas}"/></strong>
        <span class="tb-sub"><c:out value="${resumen.matriculas - resumen.matriculasEnRevision - resumen.matriculasObservadas}"/> activas · <c:out value="${resumen.matriculasEnRevision}"/> en revisión · <c:out value="${resumen.matriculasObservadas}"/> observadas</span>
    </div>
    <div class="tb-card tb-kpi">
        <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">event_seat</span></span>
        <span class="tb-kpi-etiqueta">Vacantes disponibles</span>
        <strong><c:out value="${vacantesDisponibles}"/></strong>
        <span class="tb-sub"><c:out value="${seccionesLlenas}"/> <c:out value="${seccionesLlenas == 1 ? 'sección llena' : 'secciones llenas'}"/></span>
    </div>
    <c:if test="${permisos['PAGOS'] != null}">
        <div class="tb-card tb-kpi">
            <span class="tb-icono oro"><span class="material-symbols-outlined" aria-hidden="true">payments</span></span>
            <span class="tb-kpi-etiqueta">Por cobrar</span>
            <strong>S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/></strong>
            <span class="tb-sub"><c:out value="${resumen.pagosPendientesCantidad}"/> pagos · Cobrado S/ <fmt:formatNumber value="${resumen.pagosCobrados}" pattern="#,##0.00"/></span>
        </div>
    </c:if>
</div>

<div class="tb-rejilla">
    <div class="tb-columna">
        <%-- ================= Pendientes ================= --%>
        <section class="tb-card">
            <div class="tb-card-cab"><h3>Requiere atención</h3></div>
            <div class="pendientes">
                <c:set var="hayPendientes" value="false"/>
                <c:if test="${permisos['MATRICULAS'] != null and resumen.expedientesIncompletos > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/matriculas?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">folder_off</span>
                        <span class="txt"><strong>Expedientes incompletos</strong><span>Reclama los documentos faltantes a los apoderados</span></span>
                        <span class="cuenta"><c:out value="${resumen.expedientesIncompletos}"/></span>
                    </a>
                </c:if>
                <c:if test="${permisos['MATRICULAS'] != null and resumen.matriculasObservadas > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/matriculas?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">flag</span>
                        <span class="txt"><strong>Matrículas observadas</strong><span>Tienen algo por subsanar antes de activarse</span></span>
                        <span class="cuenta"><c:out value="${resumen.matriculasObservadas}"/></span>
                    </a>
                </c:if>
                <c:if test="${permisos['ACADEMICO'] != null and seccionesLlenas > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/academico/secciones?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">event_seat</span>
                        <span class="txt"><strong>Secciones sin vacantes</strong><span>Amplía el aforo o crea una sección nueva</span></span>
                        <span class="cuenta"><c:out value="${seccionesLlenas}"/></span>
                    </a>
                </c:if>
                <c:if test="${permisos['PAGOS'] != null and resumen.pagosPendientesCantidad > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/pagos">
                        <span class="material-symbols-outlined" aria-hidden="true">schedule</span>
                        <span class="txt"><strong>Pagos por cobrar</strong><span>S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/> pendientes en actividades</span></span>
                        <span class="cuenta"><c:out value="${resumen.pagosPendientesCantidad}"/></span>
                    </a>
                </c:if>
                <c:if test="${permisos['ASISTENCIAS'] != null and resumen.registradosHoy == 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/asistencias">
                        <span class="material-symbols-outlined" aria-hidden="true">edit_calendar</span>
                        <span class="txt"><strong>Asistencia de hoy sin registrar</strong><span>Nadie ha registrado asistencia todavía</span></span>
                        <span class="cuenta">!</span>
                    </a>
                </c:if>
                <c:if test="${not hayPendientes}">
                    <div class="vacio-grafico ok">
                        <span class="material-symbols-outlined" aria-hidden="true">task_alt</span>
                        <strong>Todo al día</strong>
                        <span class="text-muted">No hay pendientes que requieran tu atención.</span>
                    </div>
                </c:if>
            </div>
        </section>

        <%-- ================= Aforo y rendimiento ================= --%>
        <section class="tb-card">
            <div class="tb-card-cab"><h3>Ocupación de aforo por sección</h3></div>
            <p class="nota-grafico">Alumnos matriculados sobre las vacantes de cada sección. En rojo: sin vacantes.</p>
            <div class="barras">
                <c:forEach var="s" items="${aforo}">
                    <div class="bar-fila" role="img" aria-label="${s.etiqueta}: ${s.matriculados} de ${s.vacantes} vacantes ocupadas" title="${s.etiqueta}: ${s.matriculados} de ${s.vacantes} (${s.porcentaje}%)">
                        <span class="bar-nombre"><c:out value="${s.etiqueta}"/></span>
                        <span class="bar-pista"><span class="bar-relleno ${s.llena ? 'bajo' : ''}" style="width:${s.porcentaje}%"></span></span>
                        <span class="bar-valor"><c:out value="${s.matriculados}"/>/<c:out value="${s.vacantes}"/></span>
                    </div>
                </c:forEach>
                <c:if test="${empty aforo}"><div class="tabla-vacia">Aún no hay matrículas para mostrar.</div></c:if>
            </div>
        </section>
<%@ include file="/WEB-INF/views/fragments/tablero-promedios.jspf" %>
    </div>

    <div class="tb-columna">
        <%-- ================= Asistencia de hoy ================= --%>
        <section class="tb-card">
            <div class="tb-card-cab"><h3>Asistencia de hoy</h3></div>
            <c:choose>
                <c:when test="${resumen.registradosHoy == 0}">
                    <div class="vacio-grafico">
                        <span class="material-symbols-outlined" aria-hidden="true">event_busy</span>
                        <strong>Aún no se registró asistencia hoy</strong>
                        <span class="text-muted">Cuando los docentes la registren, verás el resumen aquí.</span>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="asistencia-porcentaje"><span class="num"><c:out value="${resumen.porcentajeAsistenciaHoy}"/>%</span> <span class="text-muted">· <c:out value="${resumen.registradosHoy}"/> alumnos registrados</span></div>
                    <div class="pila" role="img" aria-label="Presentes ${resumen.presentesHoy}, tardanzas ${resumen.tardanzasHoy}, faltas ${resumen.faltasHoy}">
                        <c:if test="${resumen.presentesHoy > 0}"><span class="seg seg-p" style="width:${resumen.presentesHoy * 100 / resumen.registradosHoy}%"></span></c:if>
                        <c:if test="${resumen.tardanzasHoy > 0}"><span class="seg seg-t" style="width:${resumen.tardanzasHoy * 100 / resumen.registradosHoy}%"></span></c:if>
                        <c:if test="${resumen.faltasHoy > 0}"><span class="seg seg-f" style="width:${resumen.faltasHoy * 100 / resumen.registradosHoy}%"></span></c:if>
                    </div>
                    <ul class="leyenda">
                        <li><span class="marca-ley seg-p"></span>Presentes <strong><c:out value="${resumen.presentesHoy}"/></strong></li>
                        <li><span class="marca-ley seg-t"></span>Tardanzas <strong><c:out value="${resumen.tardanzasHoy}"/></strong></li>
                        <li><span class="marca-ley seg-f"></span>Faltas <strong><c:out value="${resumen.faltasHoy}"/></strong></li>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <%-- ================= Trámites ================= --%>
        <c:if test="${permisos['TRAMITES'] != null}">
            <section class="tb-card">
                <div class="tb-card-cab"><h3>Trámites por atender</h3><a class="tb-ver" href="${ctx}/tramites">Ver todo</a></div>
                <c:if test="${tramitesPendientes > 0}">
                    <p class="tb-sub"><c:out value="${tramitesPendientes}"/> <c:out value="${tramitesPendientes == 1 ? 'pendiente' : 'pendientes'}"/> · <c:out value="${tramitesVencidos}"/> fuera de plazo</p>
                </c:if>
                <ul class="tb-lista">
                    <c:forEach var="t" items="${tramitesProximos}">
                        <li><a href="${ctx}/tramites/${t.id}">
                            <span class="tb-icono"><span class="material-symbols-outlined" aria-hidden="true">contract</span></span>
                            <span class="tb-texto"><strong><c:out value="${t.tipo}"/></strong><span><c:out value="${t.estudiante}"/> · <c:out value="${t.estado}"/></span></span>
                            <span class="tb-dato ${t.vencido ? 'vencido' : ''}"><c:out value="${t.vencido ? 'Vencido' : t.limite}"/></span>
                        </a></li>
                    </c:forEach>
                </ul>
                <c:if test="${empty tramitesProximos}"><p class="tb-vacio">No hay trámites pendientes.</p></c:if>
            </section>
        </c:if>
<%@ include file="/WEB-INF/views/fragments/tablero-periodo.jspf" %>
    </div>
</div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
