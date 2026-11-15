<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Constancia de matrícula"/>
<c:set var="nav" value="matriculas"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="no-imprimir mb-3 d-flex flex-wrap gap-2">
    <button type="button" class="btn btn-primary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir constancia</button>
    <a class="btn btn-outline-secondary" href="${ctx}/matriculas?anio=${m.anio}"><span class="material-symbols-outlined" aria-hidden="true">arrow_back</span>Volver a matrículas</a>
</div>

<article class="constancia" aria-label="Constancia de matrícula">
    <div class="sello-ok">Matrícula vigente</div>
    <header class="cabecera">
        <div class="escudo" id="escudoIE">
            <img src="${ctx}/img/logo-ie.png" alt="Logo de la I.E." width="64" height="64" style="object-fit:contain" onerror="this.remove()">
            <span class="material-symbols-outlined" aria-hidden="true">school</span>
        </div>
        <div>
            <div class="ie">I.E. San José Marello N° 1220</div>
            <div class="ie-sub">Institución Educativa · Educación Básica Regular</div>
            <div class="ie-sub">Año lectivo <c:out value="${m.anio}"/></div>
        </div>
    </header>

    <h2>Constancia de matrícula</h2>
    <div class="n-doc">N° <fmt:formatNumber value="${m.id}" minIntegerDigits="6" groupingUsed="false"/>-<c:out value="${m.anio}"/></div>

    <p class="cuerpo">
        La Dirección de la Institución Educativa <strong>San José Marello N° 1220</strong> deja
        <strong>CONSTANCIA</strong> de que el/la estudiante <strong><c:out value="${m.estudiante}"/></strong>,
        identificado(a) con DNI N° <strong><c:out value="${m.dni}"/></strong>, se encuentra
        <strong>matriculado(a)</strong> en el <strong><c:out value="${m.grado}"/>° grado</strong> de
        Educación <strong><c:out value="${m.nivel}"/></strong>, sección <strong>“<c:out value="${m.seccionNombre}"/>”</strong>,
        durante el año lectivo <strong><c:out value="${m.anio}"/></strong>, con matrícula registrada el
        <c:out value="${fechaMatricula}"/> y con su expediente documentario completo.
    </p>

    <table class="tabla-datos">
        <tr><th>Estudiante</th><td><c:out value="${m.estudiante}"/></td></tr>
        <tr><th>DNI</th><td><c:out value="${m.dni}"/></td></tr>
        <tr><th>Año lectivo</th><td><c:out value="${m.anio}"/> (<c:out value="${inicioClases}"/> al <c:out value="${finClases}"/>)</td></tr>
        <tr><th>Nivel</th><td><c:out value="${m.nivel}"/></td></tr>
        <tr><th>Grado y sección</th><td><c:out value="${m.grado}"/>° “<c:out value="${m.seccionNombre}"/>”</td></tr>
        <tr><th>Apoderado</th><td><c:out value="${empty m.apoderado ? 'No registrado' : m.apoderado}"/></td></tr>
        <tr><th>Teléfono del apoderado</th><td><c:out value="${empty m.telefonoApoderado ? '—' : m.telefonoApoderado}"/></td></tr>
    </table>

    <p class="cuerpo mt-4">Se expide la presente a solicitud del interesado, para los fines que estime conveniente.</p>
    <div class="pie">Lima, <c:out value="${fechaEmision}"/></div>

    <div class="firmas">
        <div class="firma">Secretaría<br>I.E. San José Marello N° 1220</div>
        <div class="firma">Dirección<br>I.E. San José Marello N° 1220</div>
    </div>
</article>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
