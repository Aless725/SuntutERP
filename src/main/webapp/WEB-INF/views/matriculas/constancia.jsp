<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Constancia de matrícula"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="no-imprimir mb-3 d-flex flex-wrap gap-2">
    <button type="button" class="btn btn-primary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir constancia</button>
    <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${m.año}"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver a matrículas</a>
</div>

<article class="constancia" aria-label="Constancia de matrícula">
    <div class="sello-ok">Matrícula vigente</div>
    <%@ include file="/WEB-INF/views/fragments/doc-cabecera.jspf" %>

    <h2>Constancia de matrícula</h2>
    <div class="n-doc">N° <fmt:formatNumber value="${m.id}" minIntegerDigits="6" groupingUsed="false"/>-<c:out value="${m.año}"/></div>

    <p class="cuerpo">
        La Dirección de la <strong><c:out value="${ie.nombre}"/></strong> deja
        <strong>CONSTANCIA</strong> de que el/la estudiante <strong><c:out value="${m.estudiante}"/></strong>,
        identificado(a) con DNI N° <strong><c:out value="${m.dni}"/></strong>, se encuentra
        <strong>matriculado(a)</strong> en el <strong><c:out value="${m.grado}"/>° grado</strong> de
        Educación <strong><c:out value="${m.nivel}"/></strong>, sección <strong>“<c:out value="${m.seccionNombre}"/>”</strong>,
        durante el año lectivo <strong><c:out value="${m.año}"/></strong>, con matrícula registrada el
        <c:out value="${fechaMatricula}"/> y con su expediente documentario completo.
    </p>

    <table class="tabla-datos">
        <tr><th>Estudiante</th><td><c:out value="${m.estudiante}"/></td></tr>
        <tr><th>DNI</th><td><c:out value="${m.dni}"/></td></tr>
        <tr><th>Año lectivo</th><td><c:out value="${m.año}"/> (<c:out value="${inicioClases}"/> al <c:out value="${finClases}"/>)</td></tr>
        <tr><th>Nivel</th><td><c:out value="${m.nivel}"/></td></tr>
        <tr><th>Grado y sección</th><td><c:out value="${m.grado}"/>° “<c:out value="${m.seccionNombre}"/>”</td></tr>
        <tr><th>Apoderado</th><td><c:out value="${empty m.apoderado ? 'No registrado' : m.apoderado}"/></td></tr>
        <tr><th>Teléfono del apoderado</th><td><c:out value="${empty m.telefonoApoderado ? '—' : m.telefonoApoderado}"/></td></tr>
    </table>

    <p class="cuerpo mt-4">Se expide la presente a solicitud del interesado, para los fines que estime conveniente.</p>
    <div class="pie"><c:out value="${empty ie.ciudad ? 'Lima' : ie.ciudad}"/>, <c:out value="${fechaEmision}"/></div>

    <%@ include file="/WEB-INF/views/fragments/doc-firmas.jspf" %>
</article>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
