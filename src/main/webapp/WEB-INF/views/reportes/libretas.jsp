<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Libretas de notas"/>
<c:set var="nav" value="reportes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<div class="card mb-3 no-imprimir">
    <div class="card-body">
        <form class="row g-3 align-items-end" method="get" action="${ctx}/reportes/libretas" data-autosubmit>
            <div class="col-md-6">
                <label class="form-label" for="seccionId">Sección</label>
                <select class="form-select" id="seccionId" name="seccionId">
                    <option value="">Seleccione una sección</option>
                    <c:forEach var="s" items="${secciones}"><option value="${s.id}" ${s.id == seccionId ? 'selected' : ''}><c:out value="${s.etiqueta}"/></option></c:forEach>
                </select>
            </div>
            <div class="col-md-6 d-flex gap-2">
                <button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">refresh</span>Cargar</button>
                <c:if test="${not empty libretas}"><a class="btn btn-outline-secondary" href="${ctx}/reportes/excel/notas?seccionId=${seccionId}"><span class="material-symbols-outlined" aria-hidden="true">download</span>Notas (Excel)</a></c:if>
                <c:if test="${not empty libretas}"><button type="button" class="btn btn-primary" data-imprimir><span class="material-symbols-outlined" aria-hidden="true">print</span>Imprimir <c:out value="${fn:length(libretas)}"/> libretas</button></c:if>
                <a class="btn btn-outline-secondary" href="${ctx}/reportes">Volver</a>
            </div>
        </form>
        <p class="form-text mb-0 mt-2">Las notas salen del cierre de bimestre que hacen los docentes en Calificaciones. Cada estudiante se imprime en su propia página.</p>
    </div>
</div>

<c:forEach var="b" items="${libretas}">
    <article class="libreta">
        <header class="libreta-cab">
            <div class="escudo-mini"><c:choose><c:when test="${ie.tieneLogo}"><img src="${ctx}${ie.logoUrl}" alt="" width="48" height="48" style="object-fit:contain"></c:when><c:otherwise><span class="material-symbols-outlined" aria-hidden="true">school</span></c:otherwise></c:choose></div>
            <div>
                <div class="ie"><c:out value="${ieNombre}"/></div>
                <div class="ie-sub">Libreta de notas · Año lectivo <c:out value="${b.matricula.año}"/></div>
            </div>
        </header>
        <div class="libreta-datos">
            <div><span class="k">Estudiante</span><span class="v"><c:out value="${b.matricula.estudiante}"/></span></div>
            <div><span class="k">DNI</span><span class="v"><c:out value="${b.matricula.dni}"/></span></div>
            <div><span class="k">Nivel, grado y sección</span><span class="v"><c:out value="${b.matricula.seccion}"/></span></div>
        </div>
        <table class="table align-middle">
            <thead><tr><th>Área / curso</th><th class="text-center">Bim. 1</th><th class="text-center">Bim. 2</th><th class="text-center">Bim. 3</th><th class="text-center">Bim. 4</th><th class="text-center">Promedio</th></tr></thead>
            <tbody>
            <c:forEach var="f" items="${b.filas}">
                <tr>
                    <td><c:out value="${f.curso}"/></td>
                    <td class="text-center ${not empty f.b1 and f.b1 < 11 ? 'nota-baja' : ''}"><c:out value="${empty f.b1 ? '-' : f.b1}"/></td>
                    <td class="text-center ${not empty f.b2 and f.b2 < 11 ? 'nota-baja' : ''}"><c:out value="${empty f.b2 ? '-' : f.b2}"/></td>
                    <td class="text-center ${not empty f.b3 and f.b3 < 11 ? 'nota-baja' : ''}"><c:out value="${empty f.b3 ? '-' : f.b3}"/></td>
                    <td class="text-center ${not empty f.b4 and f.b4 < 11 ? 'nota-baja' : ''}"><c:out value="${empty f.b4 ? '-' : f.b4}"/></td>
                    <td class="text-center"><strong><c:choose><c:when test="${not empty f.promedio}"><fmt:formatNumber value="${f.promedio}" minFractionDigits="1" maxFractionDigits="1"/></c:when><c:otherwise>-</c:otherwise></c:choose></strong></td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot><tr><td colspan="5" class="text-end"><strong>Promedio general</strong></td>
                <td class="text-center"><strong><c:choose><c:when test="${not empty b.promedioGeneral}"><fmt:formatNumber value="${b.promedioGeneral}" minFractionDigits="1" maxFractionDigits="1"/></c:when><c:otherwise>-</c:otherwise></c:choose></strong></td></tr></tfoot>
        </table>
        <div class="libreta-firmas"><div class="firma">Tutor(a)</div><div class="firma">Dirección</div></div>
    </article>
</c:forEach>
<c:if test="${not empty seccionId and empty libretas}"><div class="card"><div class="card-body tabla-vacia">No hay estudiantes matriculados en esta sección.</div></div></c:if>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
