// Suntur ERP - modo claro / oscuro.
// Se carga en <head> (sin defer) para aplicar el tema ANTES de pintar y evitar el parpadeo.
// Prioridad: elección manual del usuario (localStorage) > preferencia del sistema operativo.
(function () {
    'use strict';
    var CLAVE = 'suntur_tema';
    var raiz = document.documentElement;

    function guardado() {
        try { return localStorage.getItem(CLAVE); } catch (e) { return null; }
    }
    function delSistema() {
        return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    }
    function sincronizarBotones(t) {
        var oscuro = t === 'dark';
        var txt = oscuro ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro';
        document.querySelectorAll('[data-tema-toggle]').forEach(function (b) {
            b.setAttribute('aria-pressed', oscuro ? 'true' : 'false');
            b.setAttribute('aria-label', txt);
            b.setAttribute('title', txt);
        });
    }
    function aplicar(t) {
        raiz.setAttribute('data-theme', t);
        raiz.setAttribute('data-bs-theme', t); // componentes de Bootstrap (flechas de select, etc.)
        sincronizarBotones(t);
    }

    aplicar(guardado() || delSistema());

    // Si el usuario nunca eligió, seguir los cambios del sistema operativo
    if (window.matchMedia) {
        var mq = window.matchMedia('(prefers-color-scheme: dark)');
        var alCambiar = function () { if (!guardado()) { aplicar(delSistema()); } };
        if (mq.addEventListener) { mq.addEventListener('change', alCambiar); }
    }

    document.addEventListener('DOMContentLoaded', function () {
        sincronizarBotones(raiz.getAttribute('data-theme'));
        document.querySelectorAll('[data-tema-toggle]').forEach(function (b) {
            b.addEventListener('click', function () {
                var nuevo = raiz.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
                raiz.classList.add('cambiando-tema'); // transición suave solo durante el cambio
                aplicar(nuevo);
                try { localStorage.setItem(CLAVE, nuevo); } catch (e) { /* sin almacenamiento */ }
                window.setTimeout(function () { raiz.classList.remove('cambiando-tema'); }, 400);
            });
        });
    });

    // Los documentos se imprimen siempre en claro (ahorra tinta y se lee mejor)
    var previo = null;
    window.addEventListener('beforeprint', function () {
        previo = raiz.getAttribute('data-theme');
        if (previo === 'dark') { raiz.setAttribute('data-theme', 'light'); raiz.setAttribute('data-bs-theme', 'light'); }
    });
    window.addEventListener('afterprint', function () { if (previo === 'dark') { aplicar('dark'); } previo = null; });
})();
