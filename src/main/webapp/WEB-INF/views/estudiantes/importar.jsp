<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Importar estudiantes"/>
<c:set var="nav" value="estudiantes"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>

<nav class="subnav" aria-label="Submódulos de estudiantes">
    <a href="${ctx}/estudiantes">Directorio</a>
    <a class="activo" href="${ctx}/estudiantes/importar">Importar desde Excel</a>
</nav>

<c:choose>
<c:when test="${empty filas}">
    <div class="row g-3">
        <div class="col-lg-7">
            <div class="card">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">upload_file</span>Carga masiva en 3 pasos</div>
                <div class="card-body">
                    <ol class="pasos-import">
                        <li><strong>Descarga la plantilla</strong><span>Trae las columnas listas, la lista de secciones válidas y un ejemplo.</span></li>
                        <li><strong>Llénala en Excel</strong><span>Una fila por estudiante. Obligatorios: DNI, apellidos, nombres y fecha de nacimiento.</span></li>
                        <li><strong>Súbela y revisa</strong><span>Verás una vista previa con los errores antes de guardar nada.</span></li>
                    </ol>
                    <a class="btn btn-outline-secondary mb-4" href="${ctx}/estudiantes/importar/plantilla"><span class="material-symbols-outlined" aria-hidden="true">download</span>Descargar plantilla (.xlsx)</a>
                    <form method="post" action="${ctx}/estudiantes/importar/analizar" enctype="multipart/form-data">
                        <label class="form-label" for="archivo">Archivo de Excel</label>
                        <div class="d-flex flex-wrap gap-2">
                            <input class="form-control" style="flex:1;min-width:240px" type="file" id="archivo" name="archivo" accept=".xlsx" required>
                            <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">fact_check</span>Revisar archivo</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
        <div class="col-lg-5">
            <div class="card">
                <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">rule</span>Reglas</div>
                <div class="card-body small">
                    <ul class="mb-0 ps-3">
                        <li>Máximo <strong>${maxFilas}</strong> filas por archivo.</li>
                        <li>Los DNI que ya existen <strong>se omiten</strong>: no se duplican ni se sobrescriben.</li>
                        <li>Si llenas la columna <strong>Sección</strong>, se matricula en el año <strong>${anioActual}</strong> (queda EN REVISIÓN hasta completar el expediente).</li>
                        <li>La fecha puede ser <code>dd/mm/aaaa</code> o una fecha de Excel.</li>
                        <li>Si hay errores, se importan solo las filas correctas y puedes corregir el resto y volver a cargar.</li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</c:when>
<c:otherwise>
    <div class="row g-3 mb-3">
        <div class="col-6 col-lg-3"><div class="stat destacado"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">check_circle</span>Se crearán</div><div class="valor">${listas}</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">assignment_ind</span>Con matrícula</div><div class="valor">${conSeccion}</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">content_copy</span>Ya existen</div><div class="valor">${existentes}</div></div></div>
        <div class="col-6 col-lg-3"><div class="stat"><div class="etiqueta"><span class="material-symbols-outlined" aria-hidden="true">error</span>Con errores</div><div class="valor">${errores}</div></div></div>
    </div>

    <div class="card mb-3">
        <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">table_view</span>Vista previa</div>
        <div class="table-responsive" style="max-height:480px">
            <table class="table table-hover align-middle">
                <thead><tr><th>Fila</th><th>DNI</th><th>Estudiante</th><th>Nacimiento</th><th>Sección</th><th>Resultado</th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${filas}">
                    <tr>
                        <td>${f.fila}</td>
                        <td><c:out value="${f.dni}"/></td>
                        <td><c:out value="${f.apellidos}"/>, <c:out value="${f.nombres}"/></td>
                        <td><c:out value="${f.fechaNacimiento}"/></td>
                        <td><c:out value="${empty f.seccionTexto ? '—' : f.seccionTexto}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${f.lista}"><span class="etiqueta-estado e-activa">Lista</span></c:when>
                                <c:when test="${f.existe}"><span class="etiqueta-estado e-pendiente">Ya existe</span></c:when>
                                <c:otherwise><span class="etiqueta-estado e-anulada">Error</span></c:otherwise>
                            </c:choose>
                            <c:if test="${not empty f.mensaje}"><span class="sub-dato"><c:out value="${f.mensaje}"/></span></c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="d-flex flex-wrap gap-2">
        <c:if test="${listas > 0}">
            <form method="post" action="${ctx}/estudiantes/importar/confirmar" data-confirmar="¿Crear ${listas} estudiante(s)? Las filas con error o ya existentes se omiten.">
                <button class="btn btn-primary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">done_all</span>Importar ${listas} estudiante(s)</button>
            </form>
        </c:if>
        <form method="post" action="${ctx}/estudiantes/importar/cancelar">
            <button class="btn btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">close</span>Cancelar y subir otro archivo</button>
        </form>
    </div>
    <c:if test="${listas == 0}"><p class="text-muted mt-3">No hay filas válidas para importar. Corrige el archivo y súbelo de nuevo.</p></c:if>
</c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
