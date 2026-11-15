<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/fragments/taglibs.jspf" %>
<c:set var="titulo" value="Asignación docente"/>
<c:set var="nav" value="academico"/>
<c:set var="sub" value="asignaciones"/>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<%@ include file="/WEB-INF/views/fragments/subnav-academico.jspf" %>
<c:set var="puedeEditar" value="${permisos['ACADEMICO'] == 'EDICION'}"/>
<c:set var="anioCerrado" value="false"/>
<c:forEach var="a" items="${anios}"><c:if test="${a.año == anioFiltro && !a.abierto}"><c:set var="anioCerrado" value="true"/></c:if></c:forEach>
<c:set var="editable" value="${puedeEditar && !anioCerrado}"/>
<c:set var="qBase" value="anio=${anioFiltro}&nivel=${nivel}"/><c:if test="${grado != null}"><c:set var="qBase" value="${qBase}&grado=${grado}"/></c:if>

<%-- Totales del filtro actual --%>
<c:set var="totAsignados" value="0"/><c:set var="totSinHorario" value="0"/><c:set var="totCeldas" value="0"/><c:set var="totCompletas" value="0"/>
<c:forEach var="cb" items="${cobertura}">
    <c:set var="totAsignados" value="${totAsignados + cb.asignados}"/>
    <c:set var="totSinHorario" value="${totSinHorario + cb.sinHorario}"/>
    <c:set var="totCeldas" value="${totCeldas + cb.totalCursos}"/>
    <c:if test="${cb.completa}"><c:set var="totCompletas" value="${totCompletas + 1}"/></c:if>
</c:forEach>

<div class="pasos-asig mb-3" aria-label="Cómo funciona">
    <div class="paso"><span class="num">1</span><div><strong>Elige una sección</strong><span>En la lista de la izquierda.</span></div></div>
    <div class="paso"><span class="num">2</span><div><strong>Asigna docente y horas</strong><span>Un docente por curso. Mira su carga a la derecha.</span></div></div>
    <div class="paso"><span class="num">3</span><div><strong>Guarda y define el horario</strong><span>Con el botón <em>Horario</em> de cada curso.</span></div></div>
</div>

<form class="card filtros mb-3" method="get" action="${ctx}/academico/asignaciones">
    <div class="row g-2 align-items-end">
        <div class="col-6 col-md-2"><label class="form-label" for="anio">Año</label>
            <select class="form-select" id="anio" name="anio">
                <c:forEach var="a" items="${anios}"><option value="${a.año}" ${a.año == anioFiltro ? 'selected' : ''}>${a.año}${a.abierto ? '' : ' (cerrado)'}</option></c:forEach>
                <c:if test="${empty anios}"><option value="${anioFiltro}">${anioFiltro}</option></c:if>
            </select></div>
        <div class="col-6 col-md-3"><label class="form-label" for="nivel">Nivel</label>
            <select class="form-select" id="nivel" name="nivel">
                <option ${nivel == 'Primaria' ? 'selected' : ''}>Primaria</option>
                <option ${nivel == 'Secundaria' ? 'selected' : ''}>Secundaria</option>
            </select></div>
        <div class="col-6 col-md-2"><label class="form-label" for="grado">Grado</label>
            <select class="form-select" id="grado" name="grado">
                <option value="">Todos</option>
                <c:forEach var="g" items="${grados}"><c:if test="${g.nivel == nivel}"><option value="${g.numero}" ${g.numero == grado ? 'selected' : ''}>${g.numero}°</option></c:if></c:forEach>
            </select></div>
        <div class="col-6 col-md-2"><button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">filter_alt</span>Ver</button></div>
    </div>
</form>

<c:if test="${anioCerrado}">
    <div class="aviso aviso-error"><span class="material-symbols-outlined" aria-hidden="true">lock</span>El año ${anioFiltro} está cerrado: puedes consultar las asignaciones, pero no modificarlas.</div>
</c:if>

<c:if test="${not empty cobertura}">
<div class="mini-stats mb-3">
    <div class="mini-stat"><div class="valor">${totCompletas}<span class="de">/${cobertura.size()}</span></div><div class="nombre">Secciones completas</div></div>
    <div class="mini-stat"><div class="valor">${totAsignados}<span class="de">/${totCeldas}</span></div><div class="nombre">Cursos con docente</div></div>
    <div class="mini-stat"><div class="valor ${totCeldas - totAsignados > 0 ? 'texto-error' : ''}">${totCeldas - totAsignados}</div><div class="nombre">Sin docente</div></div>
    <div class="mini-stat"><div class="valor">${totSinHorario}</div><div class="nombre">Sin horario</div></div>
</div>
</c:if>

<c:choose>
<c:when test="${empty cobertura}">
    <div class="card"><div class="card-body tabla-vacia">
        No hay secciones de ${nivel}<c:if test="${grado != null}"> ${grado}°</c:if> en ${anioFiltro}.
        <a href="${ctx}/academico/secciones">Crea secciones en «Secciones y aforo».</a>
    </div></div>
</c:when>
<c:otherwise>
<div class="row g-3">
    <%-- 1. Secciones --%>
    <div class="col-12 col-lg-4 col-xl-3">
        <div class="card">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">meeting_room</span>Secciones</div>
            <div class="card-body py-2 border-bottom"><label class="form-check mb-0"><input class="form-check-input" type="checkbox" id="soloPendientes"> <span class="form-check-label small">Mostrar solo secciones pendientes</span></label></div>
            <nav class="lista-secciones" aria-label="Secciones">
                <c:forEach var="cb" items="${cobertura}">
                    <a href="${ctx}/academico/asignaciones?${qBase}&seccion=${cb.seccion.id}" data-completa="${cb.completa}"
                       class="${cb.seccion.id == actual.seccion.id ? 'activo' : ''}" ${cb.seccion.id == actual.seccion.id ? 'aria-current="page"' : ''}>
                        <span class="titulo">
                            <span>${cb.seccion.grado}° ${cb.seccion.nombre}</span>
                            <c:choose>
                                <c:when test="${cb.completa}"><span class="chip chip-ok"><span class="material-symbols-outlined" aria-hidden="true">check</span>Completa</span></c:when>
                                <c:when test="${cb.pendientes > 0}"><span class="chip chip-vacio">${cb.pendientes} sin docente</span></c:when>
                                <c:otherwise><span class="chip chip-aviso">${cb.sinHorario} sin horario</span></c:otherwise>
                            </c:choose>
                        </span>
                        <span class="barra barra-fina"><span style="width:${cb.porcentaje}%"></span></span>
                        <span class="detalle">${cb.asignados} de ${cb.totalCursos} cursos con docente</span>
                    </a>
                </c:forEach>
            </nav>
        </div>
    </div>

    <%-- 2. Cursos de la sección elegida --%>
    <div class="col-12 col-lg-8 col-xl-6">
        <form method="post" action="${ctx}/academico/asignaciones/guardar" class="card" id="formAsignacion">
            <input type="hidden" name="anio" value="${anioFiltro}">
            <input type="hidden" name="nivel" value="${nivel}">
            <c:if test="${grado != null}"><input type="hidden" name="grado" value="${grado}"></c:if>
            <input type="hidden" name="seccion" value="${actual.seccion.id}">
            <input type="hidden" name="seccionIds" value="${actual.seccion.id}">
            <div class="card-header flex-wrap">
                <span class="material-symbols-outlined" aria-hidden="true">co_present</span>
                <span><c:out value="${actual.seccion.etiqueta}"/></span>
                <a class="btn btn-sm btn-outline-secondary" href="#" id="btnSiguientePend" hidden title="Ir a la siguiente sección sin completar"><span class="material-symbols-outlined" aria-hidden="true">skip_next</span>Siguiente pendiente</a>
                <span class="ms-auto small text-muted fw-normal"><span id="progresoSeccion">${actual.asignados}</span> de ${cursos.size()} cursos con docente</span>
            </div>
            <div class="leyenda-asig">
                <span class="chip chip-ok"><span class="material-symbols-outlined" aria-hidden="true">check</span>Listo</span> docente y horario
                <span class="chip chip-aviso"><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Falta horario</span>
                <span class="chip chip-vacio">Sin docente</span>
                <span class="chip chip-cambio"><span class="material-symbols-outlined" aria-hidden="true">edit</span>Sin guardar</span>
            </div>
            <div class="table-responsive">
                <table class="table tabla-asig align-middle mb-0">
                    <thead><tr><th>Curso</th><th>Docente</th><th class="col-horas">Horas/sem.</th><th>Estado</th><th class="text-end">Horario</th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${cursos}">
                        <c:set var="clave" value="${actual.seccion.id}-${c.id}"/><c:set var="asig" value="${mapa[clave]}"/>
                        <c:set var="estado" value="${asig == null ? 'vacio' : (asig.bloques == 0 ? 'aviso' : 'ok')}"/>
                        <tr data-fila-asig data-orig-doc="${asig != null ? asig.usuarioId : ''}" data-orig-hrs="${asig != null ? asig.horasSemanales : ''}" data-estado="${estado}"
                            class="${asig == null ? 'fila-vacia' : ''}">
                            <th scope="row" class="curso"><c:out value="${c.nombre}"/></th>
                            <td class="col-docente">
                                <select class="form-select sel-docente" name="doc_${actual.seccion.id}_${c.id}" aria-label="Docente de ${c.nombre}" ${editable ? '' : 'disabled'}>
                                    <option value="">Sin asignar</option>
                                    <c:forEach var="d" items="${cargas}">
                                        <option value="${d.usuarioId}" data-nombre="${fn:escapeXml(d.docente)}" ${asig != null && asig.usuarioId == d.usuarioId ? 'selected' : ''}><c:out value="${d.docente}"/> · ${d.maximo - d.horas} h libres</option>
                                    </c:forEach>
                                </select>
                            </td>
                            <td class="col-horas">
                                <div class="input-horas">
                                    <input class="form-control inp-horas" type="number" min="1" max="20" name="hrs_${actual.seccion.id}_${c.id}"
                                           value="${asig != null ? asig.horasSemanales : 2}" aria-label="Horas semanales de ${c.nombre}" ${editable && asig != null ? '' : 'disabled'}>
                                    <span>h</span>
                                </div>
                            </td>
                            <td class="col-estado">
                                <span class="chip chip-ok" data-chip="ok" ${estado == 'ok' ? '' : 'hidden'}><span class="material-symbols-outlined" aria-hidden="true">check</span>Listo</span>
                                <span class="chip chip-aviso" data-chip="aviso" ${estado == 'aviso' ? '' : 'hidden'}><span class="material-symbols-outlined" aria-hidden="true">schedule</span>Falta horario</span>
                                <span class="chip chip-vacio" data-chip="vacio" ${estado == 'vacio' ? '' : 'hidden'}>Sin docente</span>
                                <span class="chip chip-cambio" data-chip="cambio" hidden><span class="material-symbols-outlined" aria-hidden="true">edit</span>Sin guardar</span>
                            </td>
                            <td class="text-end col-horario">
                                <c:choose>
                                    <c:when test="${asig != null}">
                                        <a class="btn btn-sm ${asig.bloques == 0 ? 'btn-primary' : 'btn-outline-secondary'}" href="${ctx}/academico/asignaciones/${asig.id}/horario" data-horario
                                           title="Franjas horarias de ${c.nombre}">
                                            <span class="material-symbols-outlined" aria-hidden="true">schedule</span><c:choose><c:when test="${asig.bloques == 0}">Definir</c:when><c:otherwise>${asig.bloques} ${asig.bloques == 1 ? 'franja' : 'franjas'}</c:otherwise></c:choose>
                                        </a>
                                    </c:when>
                                    <c:otherwise><span class="small text-muted">Asigna y guarda</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty cursos}"><tr><td colspan="5" class="tabla-vacia">No hay cursos registrados. <a href="${ctx}/academico/cursos">Créalos en «Cursos».</a></td></tr></c:if>
                    </tbody>
                </table>
            </div>
            <c:if test="${editable && not empty cursos}">
            <div class="barra-guardar">
                <span class="small text-muted" id="estadoCambios" role="status">Sin cambios.</span>
                <a class="btn btn-outline-secondary ms-auto" href="${ctx}/academico/asignaciones?${qBase}&seccion=${actual.seccion.id}" id="btnDescartar" hidden>Descartar</a>
                <button class="btn btn-primary" type="submit" id="btnGuardarAsig"><span class="material-symbols-outlined" aria-hidden="true">save</span>Guardar sección</button>
            </div>
            </c:if>
        </form>
        <p class="small text-muted mt-2 mb-0">Al guardar se valida la carga máxima (${cargaMaxima} h por docente) y los cruces de horario. Si algo falla, no se guarda nada.
            Para quitar un docente elige «Sin asignar».</p>
    </div>

    <%-- 3. Carga docente (se actualiza en vivo) --%>
    <div class="col-12 col-xl-3">
        <div class="card mb-3">
            <div class="card-header"><span class="material-symbols-outlined" aria-hidden="true">badge</span>Carga docente ${anioFiltro}</div>
            <div class="card-body py-2 border-bottom"><div class="input-icono"><span class="material-symbols-outlined" aria-hidden="true">search</span><input class="form-control form-control-sm" type="search" id="buscarDocente" placeholder="Buscar docente" aria-label="Buscar docente"></div></div>
            <div class="card-body lista-carga" id="panelCarga">
                <div class="aviso aviso-error py-2 px-3 small" id="alertaCarga" hidden><span class="material-symbols-outlined" aria-hidden="true">warning</span><span></span></div>
                <c:forEach var="c" items="${cargas}">
                    <div class="item-carga" data-carga-docente="${c.usuarioId}" data-total="${c.horas}" data-max="${c.maximo}" data-nombre="${fn:escapeXml(c.docente)}">
                        <div class="d-flex justify-content-between gap-2 small">
                            <span class="nombre"><c:out value="${c.docente}"/></span>
                            <strong class="horas ${c.excedida ? 'texto-error' : ''}">${c.horas}/${c.maximo} h</strong>
                        </div>
                        <div class="barra ${c.excedida ? 'barra-llena' : ''}"><span style="width:${c.porcentaje}%"></span></div>
                        <span class="en-seccion small" hidden></span>
                    </div>
                </c:forEach>
                <c:if test="${empty cargas}"><p class="text-muted mb-0">No hay docentes activos. Crea cuentas con rol Docente en Seguridad.</p></c:if>
            </div>
        </div>
        <c:if test="${editable}">
        <details class="card plegable">
            <summary class="card-header"><span class="material-symbols-outlined" aria-hidden="true">content_copy</span>Copiar de otro año</summary>
            <form class="card-body" method="post" action="${ctx}/academico/asignaciones/copiar" data-confirmar="¿Copiar todas las asignaciones al año ${anioFiltro}? Las que ya existen no se modifican.">
                <input type="hidden" name="destino" value="${anioFiltro}">
                <input type="hidden" name="nivel" value="${nivel}">
                <input type="hidden" name="seccion" value="${actual.seccion.id}">
                <p class="small text-muted">Trae docentes, horas y franjas de un año anterior (todas las secciones y niveles).</p>
                <label class="form-label" for="origen">Año de origen</label>
                <select class="form-select mb-2" id="origen" name="origen">
                    <c:forEach var="a" items="${anios}"><c:if test="${a.año != anioFiltro}"><option value="${a.año}">${a.año}</option></c:if></c:forEach>
                </select>
                <button class="btn btn-outline-secondary w-100" type="submit"><span class="material-symbols-outlined" aria-hidden="true">content_copy</span>Copiar al ${anioFiltro}</button>
            </form>
        </details>
        </c:if>
    </div>
</div>

<%-- Vista general: todas las secciones del filtro --%>
<details class="card plegable mt-3" id="vistaGeneral">
    <summary class="card-header"><span class="material-symbols-outlined" aria-hidden="true">grid_view</span>Vista general de ${nivel}<span class="ms-auto small text-muted fw-normal">Clic en una sección para editarla</span></summary>
    <div class="table-responsive">
        <table class="table cobertura mb-0">
            <thead><tr><th class="fija">Sección</th><c:forEach var="c" items="${cursos}"><th title="${fn:escapeXml(c.nombre)}"><span class="corto"><c:out value="${c.nombre}"/></span></th></c:forEach></tr></thead>
            <tbody>
            <c:forEach var="cb" items="${cobertura}">
                <tr class="${cb.seccion.id == actual.seccion.id ? 'actual' : ''}">
                    <th class="fija" scope="row"><a href="${ctx}/academico/asignaciones?${qBase}&seccion=${cb.seccion.id}">${cb.seccion.grado}° ${cb.seccion.nombre}</a></th>
                    <c:forEach var="c" items="${cursos}">
                        <c:set var="clave" value="${cb.seccion.id}-${c.id}"/><c:set var="asig" value="${mapa[clave]}"/>
                        <td>
                            <c:choose>
                                <c:when test="${asig == null}"><span class="punto punto-vacio" title="${fn:escapeXml(c.nombre)}: sin docente">—</span></c:when>
                                <c:otherwise>
                                    <c:set var="nom" value="${fn:substringAfter(asig.docente, ', ')}"/>
                                    <span class="punto ${asig.bloques == 0 ? 'punto-aviso' : 'punto-ok'}"
                                          title="${fn:escapeXml(c.nombre)}: ${fn:escapeXml(asig.docente)} · ${asig.horasSemanales} h${asig.bloques == 0 ? ' · sin horario' : ''}">${fn:toUpperCase(fn:substring(nom, 0, 1))}${fn:toUpperCase(fn:substring(asig.docente, 0, 1))}</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</details>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
