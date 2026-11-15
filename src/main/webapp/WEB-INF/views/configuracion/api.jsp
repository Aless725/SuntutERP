<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Configuración"/>
<c:set var="nav" value="configuracion"/>
<c:set var="sub" value="api"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-configuracion.jspf" %>

<p class="text-muted" style="max-width:760px">Otros sistemas (plataformas de gestión escolar, reportes, aplicaciones propias) pueden <strong>consultar</strong> los datos de Suntur con una clave de API. La API es de solo lectura y cada sistema usa su propia clave, que puedes desactivar cuando quieras.</p>

<c:if test="${not empty nuevaClave}">
    <div class="clave-nueva" role="status">
        <div class="d-flex align-items-center gap-2 mb-2"><span class="material-symbols-outlined" aria-hidden="true">key</span><strong>Tu nueva clave de API</strong></div>
        <div class="d-flex flex-wrap gap-2">
            <input class="form-control" id="claveNueva" readonly value="<c:out value='${nuevaClave}'/>" aria-label="Clave de API recién creada" style="flex:1;min-width:260px;font-family:monospace">
            <button class="btn btn-primary" type="button" data-copiar="#claveNueva"><span class="material-symbols-outlined" aria-hidden="true">content_copy</span>Copiar</button>
        </div>
        <div class="form-text mt-2">Guárdala en un lugar seguro: por seguridad no se volverá a mostrar completa.</div>
    </div>
</c:if>

<div class="row g-3">
    <div class="col-12">
        <div class="card mb-3">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">vpn_key</span>Claves de acceso</div>
            <form class="card-body border-bottom" method="post" action="${ctx}/configuracion/api/crear">
                <div class="row g-2 align-items-end">
                    <div class="col-12 col-md-8"><label class="form-label" for="nombre">Nueva clave</label>
                        <input class="form-control" id="nombre" name="nombre" maxlength="80" required placeholder="Nombre del sistema que la usará (ej.: Portal de padres)"></div>
                    <div class="col-12 col-md-4"><button class="btn btn-primary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">add</span>Generar clave</button></div>
                </div>
            </form>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead><tr><th>Sistema</th><th>Clave</th><th>Último uso</th><th>Estado</th><th class="text-end">Acciones</th></tr></thead>
                    <tbody>
                    <c:forEach var="k" items="${claves}">
                        <tr>
                            <td><c:out value="${k.nombre}"/><span class="sub-dato">Creada <c:out value="${fn:substring(k.creadoEn, 0, 10)}"/></span></td>
                            <td><code><c:out value="${k.prefijo}"/>…</code></td>
                            <td class="text-nowrap"><c:out value="${empty k.ultimoUso ? 'Nunca' : fn:replace(fn:substring(k.ultimoUso, 0, 16), 'T', ' ')}"/></td>
                            <td><span class="etiqueta-estado ${k.activo ? 'e-activa' : 'e-anulada'}"><c:out value="${k.activo ? 'Activa' : 'Desactivada'}"/></span></td>
                            <td class="text-end text-nowrap">
                                <form class="d-inline" method="post" action="${ctx}/configuracion/api/${k.id}/${k.activo ? 'desactivar' : 'activar'}">
                                    <button class="btn btn-sm btn-outline-secondary" type="submit"><span class="material-symbols-outlined" aria-hidden="true">${k.activo ? 'pause_circle' : 'play_circle'}</span>${k.activo ? 'Desactivar' : 'Activar'}</button>
                                </form>
                                <form class="d-inline" method="post" action="${ctx}/configuracion/api/${k.id}/eliminar" data-confirmar="¿Eliminar la clave de ${fn:escapeXml(k.nombre)}? El sistema que la usa dejará de funcionar.">
                                    <button class="btn btn-sm btn-outline-danger btn-icono" type="submit" title="Eliminar clave" aria-label="Eliminar clave"><span class="material-symbols-outlined" aria-hidden="true">delete</span></button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty claves}"><tr><td colspan="5" class="tabla-vacia">Aún no hay claves. Genera la primera para conectar un sistema.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col-12">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">code</span>Cómo usar la API</div>
            <div class="card-body"><div class="row g-4"><div class="col-lg-6">
                <p class="mb-1 small text-muted">Dirección base</p>
                <pre class="codigo"><c:out value="${urlBase}"/></pre>
                <p class="mb-1 small text-muted">Ejemplo</p>
<pre class="codigo">curl -H "X-API-Key: sk_tu_clave" \
  "<c:out value='${urlBase}'/>/matriculas?anio=${anioActual}"</pre>
                </div><div class="col-lg-6">
                <p class="mb-1 small text-muted">Recursos (solo GET, respuesta JSON)</p>
                <table class="table table-sm mb-0 tabla-api">
                    <tbody>
                    <tr><td><code>/estado</code></td><td>Estado del servicio</td></tr>
                    <tr><td><code>/estudiantes?texto=</code></td><td>Buscar estudiantes</td></tr>
                    <tr><td><code>/estudiantes/{dni}</code></td><td>Un estudiante por DNI</td></tr>
                    <tr><td><code>/matriculas?anio=&amp;estado=</code></td><td>Matrículas del año</td></tr>
                    <tr><td><code>/matriculas/{id}/boleta</code></td><td>Boleta de notas</td></tr>
                    <tr><td><code>/secciones?anio=</code></td><td>Secciones y aforo</td></tr>
                    <tr><td><code>/cursos</code></td><td>Cursos</td></tr>
                    <tr><td><code>/periodos?anio=</code></td><td>Bimestres</td></tr>
                    <tr><td><code>/docentes</code></td><td>Docentes</td></tr>
                    </tbody>
                </table>
                <p class="small text-muted mt-3 mb-0">Sin clave o con una clave inválida la API responde <code>401</code>. Esta versión no envía datos a servicios externos (por ejemplo SIAGIE): permite que otros sistemas los consulten.</p>
                </div></div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
