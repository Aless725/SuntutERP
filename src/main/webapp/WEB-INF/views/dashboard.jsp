<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Tablero"/>
<c:set var="nav" value="dashboard"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="saludo">
    <div>
        <h2>Hola, <c:out value="${usuarioActual.nombres}"/></h2>
        <p class="text-muted mb-0"><span class="fecha-hoy"><c:out value="${fechaHoy}"/></span> · Año académico <c:out value="${anioActual}"/></p>
    </div>
    <c:if test="${permisos['ASISTENCIAS'] != null}">
        <a class="btn btn-primary" href="${ctx}/asistencias"><span class="material-symbols-outlined" aria-hidden="true">edit_calendar</span>Registrar asistencia</a>
    </c:if>
</div>

<%-- ================= Indicadores ================= --%>
<c:if test="${alcanceTotal}">
<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
        <div class="stat destacado">
            <div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">school</span>Estudiantes activos</div>
            <div class="valor"><c:out value="${resumen.estudiantes}"/></div>
            <div class="sub">Registrados en el sistema</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat">
            <div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Matrículas <c:out value="${anioActual}"/></div>
            <div class="valor"><c:out value="${resumen.matriculas}"/></div>
            <div class="sub"><c:out value="${resumen.matriculas - resumen.matriculasEnRevision - resumen.matriculasObservadas}"/> activas · <c:out value="${resumen.matriculasEnRevision}"/> en revisión · <c:out value="${resumen.matriculasObservadas}"/> observadas</div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="stat">
            <div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">event_seat</span>Vacantes disponibles</div>
            <div class="valor"><c:out value="${vacantesDisponibles}"/></div>
            <div class="sub"><c:out value="${seccionesLlenas}"/> <c:out value="${seccionesLlenas == 1 ? 'sección llena' : 'secciones llenas'}"/></div>
        </div>
    </div>
    <c:if test="${permisos['PAGOS'] != null}">
        <div class="col-6 col-lg-3">
            <div class="stat">
                <div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">payments</span>Por cobrar</div>
                <div class="valor">S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/></div>
                <div class="sub"><c:out value="${resumen.pagosPendientesCantidad}"/> pagos · Cobrado S/ <fmt:formatNumber value="${resumen.pagosCobrados}" pattern="#,##0.00"/></div>
            </div>
        </div>
    </c:if>
</div>
</c:if>

<%-- ================= Asistencia de hoy y pendientes ================= --%>
<div class="row g-3 mb-3">
    <div class="col-lg-5">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">event_available</span>Asistencia de hoy</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${!alcanceTotal}">
                        <p class="text-muted mb-0">Registra la asistencia de tus secciones asignadas.</p>
                    </c:when>
                    <c:when test="${resumen.registradosHoy == 0}">
                        <div class="vacio-grafico">
                            <span class="material-symbols-outlined" aria-hidden="true">event_busy</span>
                            <strong>Aún no se registró asistencia hoy</strong>
                            <span class="text-muted">Cuando los docentes la registren, verás el resumen aquí.</span>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="asistencia-porcentaje"><span class="num"><c:out value="${resumen.porcentajeAsistenciaHoy}"/>%</span> <span class="text-muted">de asistencia · <c:out value="${resumen.registradosHoy}"/> alumnos registrados</span></div>
                        <div class="pila" role="img" aria-label="Presentes ${resumen.presentesHoy}, tardanzas ${resumen.tardanzasHoy}, faltas ${resumen.faltasHoy}">
                            <c:if test="${resumen.presentesHoy > 0}"><span class="seg seg-p" style="width:${resumen.presentesHoy * 100 / resumen.registradosHoy}%" title="Presentes: ${resumen.presentesHoy}"></span></c:if>
                            <c:if test="${resumen.tardanzasHoy > 0}"><span class="seg seg-t" style="width:${resumen.tardanzasHoy * 100 / resumen.registradosHoy}%" title="Tardanzas: ${resumen.tardanzasHoy}"></span></c:if>
                            <c:if test="${resumen.faltasHoy > 0}"><span class="seg seg-f" style="width:${resumen.faltasHoy * 100 / resumen.registradosHoy}%" title="Faltas: ${resumen.faltasHoy}"></span></c:if>
                        </div>
                        <ul class="leyenda">
                            <li><span class="marca-ley seg-p"></span>Presentes <strong><c:out value="${resumen.presentesHoy}"/></strong></li>
                            <li><span class="marca-ley seg-t"></span>Tardanzas <strong><c:out value="${resumen.tardanzasHoy}"/></strong></li>
                            <li><span class="marca-ley seg-f"></span>Faltas <strong><c:out value="${resumen.faltasHoy}"/></strong></li>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="col-lg-7">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">notifications_active</span>Requiere atención</div>
            <div class="card-body pendientes">
                <c:set var="hayPendientes" value="false"/>
                <c:if test="${alcanceTotal and permisos['MATRICULAS'] != null and resumen.expedientesIncompletos > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/matriculas?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">folder_off</span>
                        <span class="txt"><strong>Expedientes incompletos</strong><span>Reclama los documentos faltantes a los apoderados</span></span>
                        <span class="cuenta"><c:out value="${resumen.expedientesIncompletos}"/></span>
                    </a>
                </c:if>
                <c:if test="${alcanceTotal and permisos['MATRICULAS'] != null and resumen.matriculasObservadas > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/matriculas?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">flag</span>
                        <span class="txt"><strong>Matrículas observadas</strong><span>Tienen algo por subsanar antes de activarse</span></span>
                        <span class="cuenta"><c:out value="${resumen.matriculasObservadas}"/></span>
                    </a>
                </c:if>
                <c:if test="${alcanceTotal and permisos['ACADEMICO'] != null and seccionesLlenas > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/academico/secciones?anio=${anioActual}">
                        <span class="material-symbols-outlined" aria-hidden="true">event_seat</span>
                        <span class="txt"><strong>Secciones sin vacantes</strong><span>Amplía el aforo o crea una sección nueva</span></span>
                        <span class="cuenta"><c:out value="${seccionesLlenas}"/></span>
                    </a>
                </c:if>
                <c:if test="${alcanceTotal and permisos['PAGOS'] != null and resumen.pagosPendientesCantidad > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/pagos">
                        <span class="material-symbols-outlined" aria-hidden="true">schedule</span>
                        <span class="txt"><strong>Pagos por cobrar</strong><span>S/ <fmt:formatNumber value="${resumen.pagosPendientes}" pattern="#,##0.00"/> pendientes en actividades</span></span>
                        <span class="cuenta"><c:out value="${resumen.pagosPendientesCantidad}"/></span>
                    </a>
                </c:if>
                <c:if test="${permisos['TRAMITES'] != null and tramitesPendientes > 0}">
                    <c:set var="hayPendientes" value="true"/>
                    <a class="pendiente" href="${ctx}/tramites">
                        <span class="material-symbols-outlined" aria-hidden="true">contract</span>
                        <span class="txt"><strong>Trámites pendientes</strong><span><c:choose><c:when test="${tramitesVencidos > 0}">${tramitesVencidos} fuera de plazo</c:when><c:otherwise>Todos dentro del plazo</c:otherwise></c:choose></span></span>
                        <span class="cuenta"><c:out value="${tramitesPendientes}"/></span>
                    </a>
                </c:if>
                <c:if test="${alcanceTotal and permisos['ASISTENCIAS'] != null and resumen.registradosHoy == 0}">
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
        </div>
    </div>
</div>

<%-- ================= Aforo y rendimiento por sección ================= --%>
<div class="row g-3">
    <div class="col-lg-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">event_seat</span>Ocupación de aforo por sección</div>
            <div class="card-body">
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
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card h-100">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">bar_chart</span>Promedio de notas por sección</div>
            <div class="card-body">
                <p class="nota-grafico">Escala de 0 a 20. La línea punteada marca el mínimo aprobatorio (11); en rojo, por debajo.</p>
                <div class="barras">
                    <c:forEach var="p" items="${promedios}">
                        <div class="bar-fila" role="img"
                             aria-label="${p.seccion}: ${empty p.promedio ? 'sin notas' : 'promedio '}${empty p.promedio ? '' : p.promedio}"
                             title="${p.seccion}: ${p.alumnos} alumnos">
                            <span class="bar-nombre"><c:out value="${p.seccion}"/></span>
                            <span class="bar-pista umbral">
                                <c:if test="${not empty p.promedio}"><span class="bar-relleno ${p.promedio < 11 ? 'bajo' : ''}" style="width:${p.promedio * 5}%"></span></c:if>
                            </span>
                            <span class="bar-valor">
                                <c:choose>
                                    <c:when test="${not empty p.promedio}"><fmt:formatNumber value="${p.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when>
                                    <c:otherwise>&mdash;</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </c:forEach>
                    <c:if test="${empty promedios}"><div class="tabla-vacia">Aún no hay matrículas para mostrar.</div></c:if>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
