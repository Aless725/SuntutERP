<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="${d.tramite.tipoNombre}"/>
<c:set var="nav" value="tramites"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<c:set var="e" value="${d.estudiante}"/>
<c:set var="m" value="${d.matricula}"/>

<div class="no-imprimir mb-3 d-flex flex-wrap gap-2">
    <button type="button" class="btn btn-primary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir documento</button>
    <a class="btn btn-outline-secondary" href="${ctx}/tramites/${d.tramite.id}"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver al trámite</a>
</div>

<article class="constancia" aria-label="${d.tramite.tipoNombre}">
    <%@ include file="/WEB-INF/views/fragments/doc-cabecera.jspf" %>

    <c:choose>
        <c:when test="${tipoDoc == 'CERTIFICADO'}"><h2>Certificado oficial de estudios</h2></c:when>
        <c:when test="${tipoDoc == 'TRASLADO'}"><h2>Constancia de traslado</h2></c:when>
        <c:when test="${tipoDoc == 'MATRICULA'}"><h2>Constancia de solicitud de matrícula</h2></c:when>
        <c:when test="${tipoDoc == 'CONDUCTA'}"><h2>Constancia de conducta</h2></c:when>
        <c:when test="${tipoDoc == 'TERCIO'}"><h2>Constancia de tercio superior</h2></c:when>
        <c:otherwise><h2>Constancia de estudios</h2></c:otherwise>
    </c:choose>
    <div class="n-doc">N° <c:out value="${d.tramite.codigo}"/></div>

    <p class="cuerpo">
        La Dirección de <strong><c:out value="${ie.nombre}"/></strong> deja
        <strong>CONSTANCIA</strong> de que <strong><c:out value="${e.apellidos}"/>, <c:out value="${e.nombres}"/></strong>,
        identificado(a) con DNI N° <strong><c:out value="${e.dni}"/></strong>,
        <c:choose>
            <c:when test="${tipoDoc == 'CERTIFICADO'}">cursó estudios en esta institución, con las siguientes calificaciones finales por grado:</c:when>
            <c:when test="${tipoDoc == 'TRASLADO'}">
                ha solicitado su <strong>traslado de matrícula</strong> a la institución educativa <strong><c:out value="${d.tramite.detalle}"/></strong>
                <c:if test="${not empty m}">, habiendo cursado el <strong><c:out value="${m.grado}"/>° grado</strong> de Educación <c:out value="${m.nivel}"/> en el año <c:out value="${m.año}"/></c:if>.
                La institución no registra deudas pendientes por este trámite.
            </c:when>
            <c:when test="${tipoDoc == 'MATRICULA'}">
                ha solicitado su <strong>matrícula / ratificación</strong>
                <c:if test="${not empty d.tramite.detalle}"> (<c:out value="${d.tramite.detalle}"/>)</c:if>
                <c:if test="${not empty m}">; su última matrícula corresponde al <strong><c:out value="${m.grado}"/>° grado</strong> de Educación <c:out value="${m.nivel}"/>, sección “<c:out value="${m.seccionNombre}"/>”, año <c:out value="${m.año}"/></c:if>.
            </c:when>
            <c:when test="${tipoDoc == 'CONDUCTA'}">
                registra, durante el año lectivo <strong><c:out value="${m.año}"/></strong> (<c:out value="${m.grado}"/>° grado de Educación <c:out value="${m.nivel}"/>),
                un calificativo de conducta <strong><c:out value="${d.conducta}"/></strong>, correspondiente a una conducta <strong><c:out value="${d.conductaTexto}"/></strong>.
            </c:when>
            <c:when test="${tipoDoc == 'TERCIO'}">
                obtuvo en el año lectivo <strong><c:out value="${d.añoReferencia}"/></strong> (<c:out value="${m.grado}"/>° grado de Educación <c:out value="${m.nivel}"/>)
                el puesto <strong><c:out value="${d.puesto}"/></strong> de <strong><c:out value="${d.total}"/></strong> estudiantes,
                con promedio general de <strong><fmt:formatNumber value="${d.promedio}" minFractionDigits="1" maxFractionDigits="1"/></strong>,
                perteneciendo al <strong>TERCIO SUPERIOR</strong> de su grado.
            </c:when>
            <c:otherwise>
                se encuentra <strong>matriculado(a)</strong> en el <strong><c:out value="${m.grado}"/>° grado</strong> de Educación <strong><c:out value="${m.nivel}"/></strong>,
                sección <strong>“<c:out value="${m.seccionNombre}"/>”</strong>, durante el año lectivo <strong><c:out value="${m.año}"/></strong>.
            </c:otherwise>
        </c:choose>
    </p>

    <c:if test="${tipoDoc == 'CERTIFICADO'}">
        <c:forEach var="b" items="${d.boletas}">
            <h3 class="cert-grado"><c:out value="${b.matricula.grado}"/>° grado · Educación <c:out value="${b.matricula.nivel}"/> · Año <c:out value="${b.matricula.año}"/></h3>
            <table class="tabla-datos cert-tabla">
                <thead><tr><th>Área / curso</th><th>I</th><th>II</th><th>III</th><th>IV</th><th>Promedio final</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${b.filas}">
                    <tr>
                        <td><c:out value="${f.curso}"/></td>
                        <td class="text-center"><c:out value="${f.b1}"/></td><td class="text-center"><c:out value="${f.b2}"/></td>
                        <td class="text-center"><c:out value="${f.b3}"/></td><td class="text-center"><c:out value="${f.b4}"/></td>
                        <td class="text-center"><strong><c:if test="${not empty f.promedio}"><fmt:formatNumber value="${f.promedio}" maxFractionDigits="0"/></c:if></strong></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <p class="cert-situacion">Promedio general:
                <strong><c:choose><c:when test="${not empty b.promedioGeneral}"><fmt:formatNumber value="${b.promedioGeneral}" minFractionDigits="1" maxFractionDigits="1"/></c:when><c:otherwise>—</c:otherwise></c:choose></strong>
                · Situación: <strong><c:choose><c:when test="${empty b.promedioGeneral}">En proceso</c:when><c:when test="${b.promedioGeneral >= d.notaMinima}">Aprobado</c:when><c:otherwise>Desaprobado</c:otherwise></c:choose></strong></p>
        </c:forEach>
    </c:if>

    <c:if test="${tipoDoc != 'CERTIFICADO'}">
        <table class="tabla-datos">
            <tr><th>Estudiante</th><td><c:out value="${e.apellidos}"/>, <c:out value="${e.nombres}"/></td></tr>
            <tr><th>DNI</th><td><c:out value="${e.dni}"/></td></tr>
            <c:if test="${not empty m}">
                <tr><th>Nivel, grado y sección</th><td><c:out value="${m.nivel}"/> · <c:out value="${m.grado}"/>° “<c:out value="${m.seccionNombre}"/>” (<c:out value="${m.año}"/>)</td></tr>
            </c:if>
            <tr><th>Solicitante</th><td><c:out value="${empty d.tramite.solicitante ? '—' : d.tramite.solicitante}"/></td></tr>
        </table>
    </c:if>

    <p class="cuerpo mt-4">Se expide la presente a solicitud del interesado, para los fines que estime conveniente.</p>
    <div class="pie"><c:out value="${empty ie.ciudad ? 'Lima' : ie.ciudad}"/>, <c:out value="${emisionTexto}"/></div>
    <div class="doc-verifica">Código de verificación: <strong><c:out value="${d.tramite.codigo}"/></strong></div>

    <%@ include file="/WEB-INF/views/fragments/doc-firmas.jspf" %>
</article>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
