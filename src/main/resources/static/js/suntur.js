// Suntur ERP - comportamiento mínimo del frontend (sin dependencias adicionales a Bootstrap)
(function () {
    'use strict';

    // Menú lateral: en pantallas pequeñas es un cajón; en escritorio se contrae a solo iconos (se recuerda).
    var boton = document.getElementById('btnMenu');
    var menu = document.getElementById('menuLateral');
    var fondo = document.getElementById('fondoMenu');
    var colapsar = document.getElementById('btnColapsar');
    var app = document.querySelector('.app');
    if (menu) {
        menu.querySelectorAll('nav a').forEach(function (a) {
            // Solo el texto del enlace: textContent incluiría el nombre del icono (la ligadura de Material Symbols)
            var t = Array.prototype.filter.call(a.childNodes, function (n) { return n.nodeType === 3; })
                .map(function (n) { return n.textContent; }).join('').trim();
            if (t) { a.setAttribute('data-etiqueta', t); }
        });
    }
    if (colapsar && app) {
        var pintar = function (colapsado) {
            app.classList.toggle('menu-colapsado', colapsado);
            colapsar.setAttribute('aria-expanded', colapsado ? 'false' : 'true');
            var txt = colapsado ? 'Expandir menú' : 'Contraer menú';
            colapsar.setAttribute('aria-label', txt);
            colapsar.setAttribute('title', txt);
        };
        pintar(app.classList.contains('menu-colapsado'));
        colapsar.addEventListener('click', function () {
            var estado = !app.classList.contains('menu-colapsado');
            pintar(estado);
            try { localStorage.setItem('suntur_menu', estado ? '1' : '0'); } catch (e) { /* sin almacenamiento */ }
        });
    }
    if (boton && menu) {
        boton.addEventListener('click', function () { menu.classList.toggle('abierto'); });
        if (fondo) { fondo.addEventListener('click', function () { menu.classList.remove('abierto'); }); }
        document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { menu.classList.remove('abierto'); } });
    }

    // Confirmación en acciones destructivas: <form data-confirmar="¿Seguro?">
    document.querySelectorAll('form[data-confirmar]').forEach(function (f) {
        f.addEventListener('submit', function (e) {
            if (!window.confirm(f.getAttribute('data-confirmar'))) { e.preventDefault(); }
        });
    });

    // Validación de notas en vivo: solo enteros de 0 a 20
    document.querySelectorAll('input.input-nota').forEach(function (inp) {
        inp.addEventListener('input', function () {
            var v = inp.value.replace(/[^0-9]/g, '');
            if (v !== '' && parseInt(v, 10) > 20) { v = '20'; }
            inp.value = v;
        });
    });

    // Marcar a todos como Presente en el registro de asistencia
    var todos = document.getElementById('marcarTodosP');
    if (todos) {
        todos.addEventListener('click', function () {
            document.querySelectorAll('input[type=radio][value=P]').forEach(function (r) { r.checked = true; });
        });
    }

    // Asistencia: contador en vivo de presentes, tardanzas y faltas
    var contAsis = document.getElementById('contadorAsis');
    if (contAsis) {
        var actualizarAsis = function () {
            var n = { P: 0, T: 0, F: 0, J: 0 };
            document.querySelectorAll('input[type=radio][name^=asis_]:checked').forEach(function (r) { if (n[r.value] !== undefined) { n[r.value]++; } });
            contAsis.textContent = 'Presentes: ' + n.P + ' · Tardanzas: ' + n.T + ' · Faltas: ' + n.F + ' · Justificadas: ' + n.J;
        };
        document.querySelectorAll('input[type=radio][name^=asis_]').forEach(function (r) { r.addEventListener('change', actualizarAsis); });
        if (todos) { todos.addEventListener('click', actualizarAsis); }
        actualizarAsis();
    }

    // Notas: marca en rojo las notas bajas (menores a 11) y calcula el promedio de la sección
    var resumenNotas = document.getElementById('resumenNotas');
    if (resumenNotas) {
        var inputsNota = document.querySelectorAll('input.input-nota');
        var actualizarNotas = function () {
            var suma = 0, cant = 0;
            inputsNota.forEach(function (i) {
                var v = i.value === '' ? NaN : parseInt(i.value, 10);
                i.classList.toggle('nota-baja', !isNaN(v) && v < 11);
                if (!isNaN(v)) { suma += v; cant++; }
            });
            resumenNotas.textContent = cant === 0 ? 'Aún no hay notas ingresadas.'
                : 'Notas ingresadas: ' + cant + ' de ' + inputsNota.length + ' · Promedio: ' + (suma / cant).toFixed(1);
        };
        inputsNota.forEach(function (i) { i.addEventListener('input', actualizarNotas); });
        actualizarNotas();
    }

    // Asignación docente: estado por curso, carga docente en vivo y aviso de cambios sin guardar.
    var formAsig = document.getElementById('formAsignacion');
    if (formAsig) {
        var filas = Array.prototype.slice.call(formAsig.querySelectorAll('tr[data-fila-asig]'));
        var itemsCarga = Array.prototype.slice.call(document.querySelectorAll('[data-carga-docente]'));
        var estadoCambios = document.getElementById('estadoCambios');
        var btnDescartar = document.getElementById('btnDescartar');
        var barraGuardar = formAsig.querySelector('.barra-guardar');
        var alertaCarga = document.getElementById('alertaCarga');
        var progreso = document.getElementById('progresoSeccion');
        var enviando = false, pendientes = 0;
        var horasDe = function (inp) { var v = parseInt(inp.value, 10); return isNaN(v) ? 0 : v; };

        // Carga fuera de esta sección = total del servidor - lo que el docente ya tenía aquí.
        var base = {};
        itemsCarga.forEach(function (it) { base[it.getAttribute('data-carga-docente')] = parseInt(it.getAttribute('data-total'), 10) || 0; });
        filas.forEach(function (f) {
            var d = f.getAttribute('data-orig-doc');
            if (d && base[d] !== undefined) { base[d] -= parseInt(f.getAttribute('data-orig-hrs'), 10) || 0; }
        });

        var actualizar = function () {
            var enSeccion = {}, cursosPorDoc = {}, asignados = 0;
            pendientes = 0;
            filas.forEach(function (f) {
                var sel = f.querySelector('.sel-docente'), inp = f.querySelector('.inp-horas');
                var doc = sel.value, hrs = doc ? horasDe(inp) : 0;
                if (!sel.disabled) { inp.disabled = !doc; }
                if (doc) {
                    asignados++;
                    enSeccion[doc] = (enSeccion[doc] || 0) + hrs;
                    cursosPorDoc[doc] = (cursosPorDoc[doc] || 0) + 1;
                }
                var cambio = doc !== f.getAttribute('data-orig-doc') || (doc && String(hrs) !== f.getAttribute('data-orig-hrs'));
                if (cambio) { pendientes++; }
                f.classList.toggle('fila-cambio', !!cambio);
                f.classList.toggle('fila-vacia', !doc);
                var estado = cambio ? 'cambio' : f.getAttribute('data-estado');
                f.querySelectorAll('[data-chip]').forEach(function (ch) { ch.hidden = ch.getAttribute('data-chip') !== estado; });
                var btnHor = f.querySelector('[data-horario]');
                if (btnHor) { btnHor.classList.toggle('disabled', !!cambio); btnHor.setAttribute('aria-disabled', cambio ? 'true' : 'false'); }
            });
            var excedidos = [];
            itemsCarga.forEach(function (it) {
                var id = it.getAttribute('data-carga-docente');
                var max = parseInt(it.getAttribute('data-max'), 10) || 0;
                var total = base[id] + (enSeccion[id] || 0);
                var excede = total > max;
                if (excede) { excedidos.push(it.getAttribute('data-nombre') + ' (' + total + '/' + max + ' h)'); }
                var h = it.querySelector('.horas');
                h.textContent = total + '/' + max + ' h';
                h.classList.toggle('texto-error', excede);
                it.querySelector('.barra').classList.toggle('barra-llena', excede);
                it.querySelector('.barra > span').style.width = (max ? Math.min(100, Math.round(100 * total / max)) : 0) + '%';
                var nota = it.querySelector('.en-seccion');
                nota.hidden = !cursosPorDoc[id];
                if (cursosPorDoc[id]) { nota.textContent = cursosPorDoc[id] + (cursosPorDoc[id] === 1 ? ' curso' : ' cursos') + ' en esta sección · ' + enSeccion[id] + ' h'; }
                it.classList.toggle('en-uso', !!cursosPorDoc[id]);
                // Las opciones de los selects muestran las horas libres reales.
                formAsig.querySelectorAll('.sel-docente option[value="' + id + '"]').forEach(function (op) {
                    op.textContent = op.getAttribute('data-nombre') + ' · ' + (excede ? 'excede por ' + (total - max) : (max - total) + ' h libres');
                });
            });
            filas.forEach(function (f) {
                var sel = f.querySelector('.sel-docente');
                sel.classList.toggle('excede', excedidos.length > 0 && sel.value !== '' && base[sel.value] + (enSeccion[sel.value] || 0) > parseInt(document.querySelector('[data-carga-docente="' + sel.value + '"]').getAttribute('data-max'), 10));
            });
            if (alertaCarga) {
                alertaCarga.hidden = excedidos.length === 0;
                alertaCarga.lastElementChild.textContent = 'Superaría el máximo: ' + excedidos.join(', ') + '. No se podrá guardar así.';
            }
            if (progreso) { progreso.textContent = asignados; }
            if (estadoCambios) {
                estadoCambios.textContent = pendientes === 0 ? 'Sin cambios.' : pendientes + (pendientes === 1 ? ' curso modificado sin guardar.' : ' cursos modificados sin guardar.');
            }
            if (btnDescartar) { btnDescartar.hidden = pendientes === 0; }
            if (barraGuardar) { barraGuardar.classList.toggle('con-cambios', pendientes > 0); }
        };
        filas.forEach(function (f) {
            f.querySelector('.sel-docente').addEventListener('change', function () {
                var inp = f.querySelector('.inp-horas');
                if (this.value && horasDe(inp) < 1) { inp.value = 2; }
                actualizar();
            });
            f.querySelector('.inp-horas').addEventListener('input', actualizar);
            var btnHor = f.querySelector('[data-horario]');
            if (btnHor) { btnHor.addEventListener('click', function (e) { if (f.classList.contains('fila-cambio')) { e.preventDefault(); } }); }
        });
        formAsig.addEventListener('submit', function () { enviando = true; });
        window.addEventListener('beforeunload', function (e) {
            if (pendientes > 0 && !enviando) { e.preventDefault(); e.returnValue = ''; }
        });
        if (btnDescartar) { btnDescartar.addEventListener('click', function () { pendientes = 0; }); }
        actualizar();
    }


    // Matrículas: filtro por estado + búsqueda en el listado
    var tablaMat = document.getElementById('tablaMatriculas');
    if (tablaMat) {
        var filasMat = Array.prototype.slice.call(tablaMat.querySelectorAll('tbody tr[data-estado]'));
        var pills = document.querySelectorAll('.filtro-pill');
        var buscador = document.getElementById('buscarMatricula');
        var sinRes = document.getElementById('sinResultados');
        var filtroActual = 'todas';
        var aplicarFiltroMat = function () {
            var q = buscador ? buscador.value.trim().toLowerCase() : '';
            var visibles = 0;
            filasMat.forEach(function (f) {
                var estado = f.getAttribute('data-estado');
                var okEstado = filtroActual === 'todas' ? estado !== 'ANULADA'
                    : filtroActual === 'docs-pendientes' ? f.getAttribute('data-docs') === 'pendiente'
                    : estado === filtroActual;
                var okTexto = q === '' || (f.getAttribute('data-texto') || '').indexOf(q) !== -1;
                var ver = okEstado && okTexto;
                f.hidden = !ver;
                if (ver) { visibles++; }
            });
            if (sinRes) { sinRes.hidden = visibles !== 0 || filasMat.length === 0; }
        };
        pills.forEach(function (p) {
            p.addEventListener('click', function () {
                filtroActual = p.getAttribute('data-filtro');
                pills.forEach(function (x) { x.classList.toggle('activo', x === p); });
                aplicarFiltroMat();
            });
        });
        if (buscador) { buscador.addEventListener('input', aplicarFiltroMat); }
        aplicarFiltroMat();
    }

    // Matrícula (nueva / expediente): progreso del checklist, aviso de faltantes y filtro de estudiantes
    var formMat = document.getElementById('formMatricula');
    if (formMat) {
        var checks = formMat.querySelectorAll('.check-doc input[type=checkbox]');
        var textoDocs = document.getElementById('textoDocs');
        var barraDocs = document.getElementById('barraDocs');
        var avisoFalt = document.getElementById('avisoFaltantes');
        var selEstado = document.getElementById('estado');
        var actualizarDocs = function () {
            var n = 0, faltan = [];
            checks.forEach(function (c) {
                if (c.checked) { n++; } else { faltan.push(c.closest('label').querySelector('strong').textContent); }
            });
            if (textoDocs) { textoDocs.textContent = n + ' de ' + checks.length + ' entregados'; }
            if (barraDocs) { barraDocs.style.width = Math.round(100 * n / checks.length) + '%'; }
            if (avisoFalt) {
                avisoFalt.hidden = faltan.length === 0;
                avisoFalt.textContent = 'Pendiente de reclamar al apoderado: ' + faltan.join(', ') + '.';
            }
        };
        checks.forEach(function (c) { c.addEventListener('change', function () {
            actualizarDocs();
            // Sugerencia: con expediente completo propone Activa; si no, En revisión (el usuario puede cambiarlo).
            if (selEstado && selEstado.value !== 'OBSERVADA') {
                var todos = Array.prototype.every.call(checks, function (x) { return x.checked; });
                selEstado.value = todos ? 'ACTIVA' : 'EN_REVISION';
            }
        }); });
        actualizarDocs();

        var buscarEst = document.getElementById('buscarEstudiante');
        var selEst = document.getElementById('estudianteId');
        if (buscarEst && selEst) {
            buscarEst.addEventListener('input', function () {
                var q = buscarEst.value.trim().toLowerCase();
                Array.prototype.forEach.call(selEst.options, function (o) {
                    if (o.value === '') { return; }
                    o.hidden = q !== '' && o.textContent.toLowerCase().indexOf(q) === -1;
                });
                var visibles = Array.prototype.filter.call(selEst.options, function (o) { return o.value !== '' && !o.hidden; });
                if (q !== '' && visibles.length === 1) { selEst.value = visibles[0].value; }
            });
        }
        var selAnio = document.getElementById('anioSel');
        if (selAnio) {
            selAnio.addEventListener('change', function () {
                window.location.href = selAnio.getAttribute('data-cambiar-anio') + encodeURIComponent(selAnio.value);
            });
        }
    }


    // Formularios que se envían solos al cambiar un desplegable: <form data-autosubmit>, <select data-autosubmit-select>
    document.querySelectorAll('form[data-autosubmit] select').forEach(function (s) {
        s.addEventListener('change', function () {
            // al cambiar la sección se limpia el curso elegido, que depende de ella
            if (s.id === 'seccionId') { var c = s.form.querySelector('#cursoId'); if (c) { c.value = ''; } }
            s.form.submit();
        });
    });
    document.querySelectorAll('select[data-autosubmit-select]').forEach(function (s) {
        s.addEventListener('change', function () { s.form.submit(); });
    });

    // Botón con confirmación propia: <button data-confirmar-boton="¿Seguro?">
    document.querySelectorAll('[data-confirmar-boton]').forEach(function (b) {
        b.addEventListener('click', function (e) { if (!window.confirm(b.getAttribute('data-confirmar-boton'))) { e.preventDefault(); } });
    });

    // Programación: mostrar las semanas restantes
    var btnSemanas = document.querySelector('[data-mostrar-semanas]');
    if (btnSemanas) {
        btnSemanas.addEventListener('click', function () {
            document.querySelectorAll('[data-semana-extra]').forEach(function (w) { w.hidden = false; });
            btnSemanas.hidden = true;
        });
    }

    // Copiar al portapapeles: <button data-copiar="#idDelCampo">
    document.querySelectorAll('[data-copiar]').forEach(function (b) {
        b.addEventListener('click', function () {
            var campo = document.querySelector(b.getAttribute('data-copiar'));
            if (!campo) { return; }
            campo.select();
            var listo = function () { b.textContent = 'Copiada'; };
            if (navigator.clipboard) { navigator.clipboard.writeText(campo.value).then(listo, function () { document.execCommand('copy'); listo(); }); }
            else { document.execCommand('copy'); listo(); }
        });
    });

    // Botones de imprimir: <button data-imprimir>
    document.querySelectorAll('[data-imprimir]').forEach(function (b) {
        b.addEventListener('click', function () { window.print(); });
    });
    // Skeleton de carga: <form data-skeleton="#listado"> o <a data-skeleton="#listado"> muestran
    // filas de carga en la tabla del contenedor mientras llega la página siguiente.
    var anchos = ['sk-w-60', 'sk-w-80', 'sk-w-40', 'sk-w-70', 'sk-w-30'];
    function mostrarSkeleton(selector) {
        var cont = document.querySelector(selector);
        var tabla = cont && cont.querySelector('table');
        var cuerpo = tabla && tabla.querySelector('tbody');
        if (!cuerpo) { return; }
        var ths = tabla.querySelectorAll('thead th');
        var cols = ths.length || 5;
        ths.forEach(function (th, i) { if (i >= 3 && i < cols - 1) { th.classList.add('sk-col-opt'); } });
        var html = '';
        for (var r = 0; r < 8; r++) {
            html += '<tr>';
            for (var c = 0; c < cols; c++) {
                var ultima = c === cols - 1 && cols > 3;
                var opc = c >= 3 && c < cols - 1 ? ' class="sk-col-opt"' : '';
                html += '<td' + opc + '>' + (ultima ? '<span class="sk-btn"></span>'
                    : '<span class="sk-line ' + anchos[(r + c) % anchos.length] + '"></span>') + '</td>';
            }
            html += '</tr>';
        }
        tabla.classList.add('skeleton-tabla');
        tabla.setAttribute('aria-hidden', 'true');
        cuerpo.innerHTML = html;
        cont.setAttribute('aria-busy', 'true');
        cont.insertAdjacentHTML('afterbegin', '<span class="visually-hidden-sk" role="status">Cargando datos…</span>');
    }
    document.querySelectorAll('form[data-skeleton]').forEach(function (f) {
        f.addEventListener('submit', function () { mostrarSkeleton(f.getAttribute('data-skeleton')); });
    });
    document.querySelectorAll('a[data-skeleton]').forEach(function (a) {
        a.addEventListener('click', function () { mostrarSkeleton(a.getAttribute('data-skeleton')); });
    });
    // Al volver con "Atrás" el navegador puede restaurar la página con el skeleton: se recarga.
    window.addEventListener('pageshow', function (e) { if (e.persisted) { window.location.reload(); } });

    // ---------------------------------------------------------------------------------------------
    // Experiencia de uso (heurísticas de usabilidad): estado visible, control del usuario,
    // prevención de errores y atajos. Todo respeta prefers-reduced-motion.
    // ---------------------------------------------------------------------------------------------
    var sinMovimiento = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    // 1) Estado del sistema: al enviar un formulario el botón muestra un spinner y se evita el doble envío.
    document.querySelectorAll('form').forEach(function (f) {
        f.addEventListener('submit', function (e) {
            if (e.defaultPrevented || f.getAttribute('target') === '_blank') { return; }
            if (f.getAttribute('data-enviando') === '1') { e.preventDefault(); return; }
            f.setAttribute('data-enviando', '1');
            var b = e.submitter || f.querySelector('button[type=submit], button:not([type])');
            if (b && b.classList && b.classList.contains('btn')) { b.classList.add('cargando'); }
            // Descargas (Excel) no recargan la página: se libera el botón pasado un momento
            window.setTimeout(function () {
                f.removeAttribute('data-enviando');
                if (b && b.classList) { b.classList.remove('cargando'); }
            }, 8000);
        });
    });
    window.addEventListener('pageshow', function () {
        document.querySelectorAll('.btn.cargando').forEach(function (b) { b.classList.remove('cargando'); });
        document.querySelectorAll('form[data-enviando]').forEach(function (f) { f.removeAttribute('data-enviando'); });
    });

    // 2) Control del usuario: los avisos se pueden cerrar; los de éxito se retiran solos (los errores no).
    document.querySelectorAll('.contenido .aviso').forEach(function (a) {
        var cerrar = document.createElement('button');
        cerrar.type = 'button';
        cerrar.className = 'cerrar-aviso';
        cerrar.setAttribute('aria-label', 'Cerrar aviso');
        cerrar.innerHTML = '<span class="material-symbols-outlined" aria-hidden="true">close</span>';
        var quitar = function () {
            if (sinMovimiento) { a.remove(); return; }
            a.classList.add('saliendo');
            window.setTimeout(function () { a.remove(); }, 320);
        };
        cerrar.addEventListener('click', quitar);
        a.appendChild(cerrar);
        if (a.classList.contains('aviso-ok')) { window.setTimeout(quitar, 7000); }
    });

    // 3) Eficiencia: "/" enfoca el buscador de la página; "[" contrae/expande el menú lateral.
    document.addEventListener('keydown', function (e) {
        var t = e.target, tag = t && t.tagName;
        if (e.ctrlKey || e.metaKey || e.altKey) { return; }
        if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || (t && t.isContentEditable)) { return; }
        if (e.key === '/') {
            var q = document.querySelector('input[type=search], input[name=q]');
            if (q) { e.preventDefault(); q.focus(); q.select(); }
        } else if (e.key === '[' && colapsar) {
            colapsar.click();
        }
    });
    var buscador = document.querySelector('input[type=search], input[name=q]');
    if (buscador && !buscador.getAttribute('placeholder')) { buscador.setAttribute('placeholder', 'Buscar…  (atajo: /)'); }

    // 4) Microinteracción: los indicadores numéricos suben desde 0 al cargar el tablero.
    if (!sinMovimiento) {
        document.querySelectorAll('.stat .valor').forEach(function (el) {
            var txt = el.textContent.trim();
            if (!/^\d{1,6}$/.test(txt)) { return; }
            var meta = parseInt(txt, 10);
            if (meta < 2) { return; }
            var t0 = null;
            el.textContent = '0';
            var paso = function (ts) {
                if (t0 === null) { t0 = ts; }
                var p = Math.min((ts - t0) / 650, 1);
                el.textContent = String(Math.round(meta * (1 - Math.pow(1 - p, 3))));
                if (p < 1) { window.requestAnimationFrame(paso); } else { el.textContent = txt; }
            };
            window.requestAnimationFrame(paso);
        });
    }

    // Vista previa de una imagen antes de subirla: <input type="file" data-vista-previa="#idDeLaImagen">
    document.querySelectorAll('input[type=file][data-vista-previa]').forEach(function (inp) {
        inp.addEventListener('change', function () {
            var img = document.querySelector(inp.getAttribute('data-vista-previa'));
            var f = inp.files && inp.files[0];
            if (!img || !f) { return; }
            if (f.size > 1024 * 1024) {
                window.alert('La imagen supera 1 MB. Elige una más liviana.');
                inp.value = '';
                return;
            }
            img.src = URL.createObjectURL(f);
            img.hidden = false;
            var vacio = document.getElementById('sinLogo');
            if (vacio) { vacio.hidden = true; }
        });
    });

    // Asignación docente: filtro de secciones pendientes, búsqueda de docentes y salto a la siguiente sección pendiente.
    var listaSec = document.querySelector('.lista-secciones');
    if (listaSec) {
        var enlaces = Array.prototype.slice.call(listaSec.querySelectorAll('a[data-completa]'));
        var soloPend = document.getElementById('soloPendientes');
        var aplicarFiltroSec = function () {
            enlaces.forEach(function (a) {
                var oculta = soloPend && soloPend.checked && a.getAttribute('data-completa') === 'true' && !a.classList.contains('activo');
                a.hidden = oculta;
            });
        };
        if (soloPend) {
            try { soloPend.checked = localStorage.getItem('suntur_solo_pend') === '1'; } catch (e) { /* sin almacenamiento */ }
            soloPend.addEventListener('change', function () {
                aplicarFiltroSec();
                try { localStorage.setItem('suntur_solo_pend', soloPend.checked ? '1' : '0'); } catch (e) { /* sin almacenamiento */ }
            });
            aplicarFiltroSec();
        }
        var sig = document.getElementById('btnSiguientePend');
        if (sig) {
            var idx = enlaces.findIndex(function (a) { return a.classList.contains('activo'); });
            var orden = enlaces.slice(idx + 1).concat(enlaces.slice(0, Math.max(idx, 0)));
            var siguiente = orden.find(function (a) { return a.getAttribute('data-completa') !== 'true'; });
            if (siguiente) { sig.href = siguiente.href; sig.hidden = false; }
        }
    }
    var buscarDoc = document.getElementById('buscarDocente');
    if (buscarDoc) {
        buscarDoc.addEventListener('input', function () {
            var q = buscarDoc.value.trim().toLowerCase();
            document.querySelectorAll('#panelCarga .item-carga').forEach(function (it) {
                var nombre = (it.getAttribute('data-nombre') || '').toLowerCase();
                it.hidden = q !== '' && nombre.indexOf(q) === -1;
            });
        });
    }
})();
