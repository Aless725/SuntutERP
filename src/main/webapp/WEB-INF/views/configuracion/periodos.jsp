<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="periodos"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<div class="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
    <p class="text-muted mb-0" style="max-width:640px">El año lectivo se divide en 4 bimestres. Ajusta sus nombres y fechas, y ciérralos cuando termine el periodo: un bimestre cerrado ya no admite tareas ni notas nuevas.</p>
    <form class="d-flex gap-2 align-items-center" method="get" action="${ctx}/configuracion/periodos">
        <label class="form-label mb-0" for="anioSel">Año</label>
        <select class="form-select" id="anioSel" name="anio" style="width:110px" data-autosubmit-select>
            <c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anio ? 'selected' : ''}>${a.año}</option></c:forEach>
            <c:if test="${empty anios}"><option value="${anio}" selected>${anio}</option></c:if>
        </select>
    </form>
</div>

<form method="post" action="${ctx}/configuracion/periodos/guardar">
    <input type="hidden" name="anio" value="${anio}">
    <div class="card mb-3">
        <div class="table-responsive">
            <table class="table align-middle mb-0">
                <thead><tr><th style="width:60px">N°</th><th>Nombre</th><th>Inicio</th><th>Fin</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="p" items="${periodos}">
                    <tr>
                        <td><c:out value="${p.numero}"/></td>
                        <td><input class="form-control" name="nombre_${p.numero}" maxlength="40" required value="<c:out value='${p.nombre}'/>" aria-label="Nombre del bimestre ${p.numero}"></td>
                        <td><input class="form-control" type="date" name="inicio_${p.numero}" required value="${p.fechaInicio}" aria-label="Inicio del bimestre ${p.numero}"></td>
                        <td><input class="form-control" type="date" name="fin_${p.numero}" required value="${p.fechaFin}" aria-label="Fin del bimestre ${p.numero}"></td>
                        <td><span class="etiqueta-estado ${p.abierto ? 'e-activa' : 'e-anulada'}"><c:out value="${p.abierto ? 'Abierto' : 'Cerrado'}"/></span></td>
                        <td class="text-end text-nowrap">
                            <c:choose>
                                <c:when test="${p.abierto}">
                                    <button class="btn btn-sm btn-outline-danger" type="submit" formaction="${ctx}/configuracion/periodos/${p.numero}/cerrar" formnovalidate
                                            data-confirmar-boton="¿Cerrar el ${p.nombre}? Ya no se podrán crear ni calificar tareas en él."><span class="material-symbols-outlined" aria-hidden="true">lock</span>Cerrar</button>
                                </c:when>
                                <c:otherwise>
                                    <button class="btn btn-sm btn-outline-secondary" type="submit" formaction="${ctx}/configuracion/periodos/${p.numero}/abrir" formnovalidate><span class="material-symbols-outlined" aria-hidden="true">lock_open</span>Reabrir</button>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar bimestres</button>
</form>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
