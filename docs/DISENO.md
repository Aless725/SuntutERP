# Suntur ERP · Guía de diseño de interfaz

Documento de contexto para diseñar o modificar pantallas de Suntur (para una persona o un asistente de IA).
**Objetivo:** interfaces minimalistas, rápidas y claras, con estilo **Notion / Coda / Superhuman** y la identidad
institucional **guinda y oro**.

---

## 1. Contexto del producto

| | |
|---|---|
| **Qué es** | ERP escolar: matrículas, estudiantes, trámites, calificaciones, programación, sesiones, asistencia, pagos, reportes, docentes, estructura académica, seguridad y configuración. |
| **Institución** | I.E. San José Marello N° 1220 (nombre y logo configurables). |
| **Usuarios** | Secretaría, docentes, dirección, tesorería, auxiliares y administrador. No son técnicos; muchos trabajan con prisa y desde laptop o celular. |
| **Idioma** | Español (Perú). |
| **Tecnología de la interfaz** | JSP + JSTL, Bootstrap 5.3 (grid y utilidades), CSS propio (`suntur.css`) y JavaScript sin frameworks (`suntur.js`, `tema.js`). |

Cada pantalla responde primero: **¿qué vino a hacer esta persona y cuál es el siguiente paso?**

## 2. Principios

1. **Contenido primero.** La interfaz no compite con los datos: fondos blancos, bordes finos, sin adornos.
2. **Una acción principal por pantalla.** Un solo botón guinda relleno; el resto, secundarios.
3. **Calma visual.** Colores planos, sin degradados ni sombras pesadas. El color comunica significado.
4. **Densidad cómoda.** Compacto como una herramienta de trabajo, pero con aire entre bloques.
5. **Rápido de usar y de cargar.** Menos clics, atajos, filtros visibles y listas paginadas.
6. **Coherencia.** Reutiliza los componentes de la sección 7 antes de crear otros.

## 3. Color

Proporción: **blanco y neutros (principal) · guinda (secundario) · oro (terciario, solo detalles)**.

### 3.1. Tokens vigentes (usar siempre la variable, nunca el hexadecimal)

| Token | Claro | Oscuro | Uso |
|---|---|---|---|
| `--su-page` / `--su-bg` | `#ffffff` | `#141013` | Fondo de página y tarjetas. |
| `--su-surface` | `#faf8f7` | `#1c161a` | Cabeceras de tabla, zonas internas. |
| `--su-border` | `#ece6e3` | `#2e242a` | Bordes de 1px. |
| `--su-border-strong` | `#d6cbc7` | `#4a3a43` | Borde en hover. |
| `--su-text` | `#231418` | `#f5ecee` | Texto principal. |
| `--su-muted` | `#6c5a5f` | `#b9a7ad` | Texto secundario. |
| `--su-accent` | `#800020` | `#a31a40` | Relleno del botón principal, logo, barras. |
| `--su-accent-ink` | `#800020` | `#f29ab2` | Guinda como texto o icono. |
| `--su-accent-soft` | `#fbf0f2` | `#2e1620` | Ítem activo, indicador principal. |
| `--su-gold` | `#ffd700` | `#ffd700` | Rayita del menú activo, insignias de pendiente. |
| `--su-gold-soft` / `--su-gold-ink` | `#fff6cc` / `#5e4a00` | `#3a3000` / `#ffe566` | Estados "en revisión", "listo", "esta semana". |
| `--su-focus` | `#800020` | `#ffd700` | Anillo de foco. |
| `--su-ok-*` | `#166534` sobre `#ecf8ef` | `#7fdc9a` sobre `#12301d` | Éxito. |
| `--su-err-*` | `#b3261e` sobre `#fdecea` | `#ff9a92` sobre `#3b1513` | Error, riesgo, borrar. |
| `--su-warn-*` | `#8a4b00` sobre `#fff1e0` | `#ffc477` sobre `#3a2608` | Observado. |

### 3.2. Contraste medido (WCAG AA pide 4.5:1 en texto normal)

| Combinación | Claro | Oscuro |
|---|---|---|
| Texto sobre fondo | 17.7 | 16.3 |
| Texto secundario sobre fondo | 6.4 | 8.3 |
| Blanco sobre guinda | 10.8 | 7.6 |
| Guinda (texto) sobre fondo | 10.8 | 9.0 |
| Texto sobre oro suave | 7.9 | — |
| **Oro como texto sobre blanco** | **1.4 · prohibido** | 13.4 (permitido) |

### 3.3. Reglas
- El **oro nunca es texto sobre fondo claro**. Va como fondo con texto oscuro, o como línea o punto.
- Guinda y rojo se parecen: un **error** siempre lleva icono y texto, no solo color.
- Ningún estado se comunica solo con color: agrega etiqueta, icono o letra.
- El modo oscuro **no es una inversión**: usa sus propios tokens.

## 4. Tipografía e iconos

- **Fuente:** Titillium Web (400, 600, 700, 900); respaldo `system-ui`.
- **Iconos:** Material Symbols Outlined, 20px. Decorativos con `aria-hidden="true"`; un botón solo con icono lleva `title` y `aria-label`.

| Elemento | Tamaño / peso |
|---|---|
| Título de página (barra superior) | 1.4rem · 700 |
| Título de tarjeta | 1.02rem · 700 |
| Texto base | 1rem · 400 |
| Tabla | 0.95rem |
| Cabecera de tabla | 12px · 600 · mayúsculas, espaciado .05em |
| Etiqueta de formulario | 0.875rem · 600 |
| Ayuda y datos secundarios | 0.78–0.85rem · color `muted` |
| Número de indicador | 2.25rem · 700 · `tabular-nums` |

Jerarquía por **tamaño y peso**, no por más colores.

## 5. Espacio, forma y elevación

- **Escala de espaciado:** 4, 8, 12, 16, 20, 24, 32px.
- **Contenido:** 28px arriba y 32px a los lados (16px en móvil). Tarjetas con 20px (14px en móvil).
- **Radios:** 8px en controles, 12px en tarjetas, 6px en etiquetas.
- **Elevación:** tarjetas **sin sombra**, solo borde. Sombra suave únicamente en elementos flotantes.
- **Altura de controles:** 40px (32px en tamaño pequeño). Área táctil mínima de 40px en móvil.

## 6. Estructura y navegación

```
┌──────────┬──────────────────────────────────────────────┐
│ Menú     │ Barra superior: título · año · tema          │
│ 248px    ├──────────────────────────────────────────────┤
│ (72px    │ Submódulos (pestañas)                        │
│ compacto)│ Filtros                                      │
│          │ Indicadores (máx. 4)                         │
│ usuario  │ Contenido principal (tabla / formulario)     │
└──────────┴──────────────────────────────────────────────┘
```

- **Menú lateral** claro, agrupado. Ítem activo: fondo guinda suave, texto guinda y rayita dorada.
  Compacto: solo iconos con etiqueta flotante que muestra **el nombre del módulo**.
- El menú muestra solo lo que el rol puede ver.
- **Puntos de quiebre:** 575, 767 y 991px. Bajo 992px el menú es un cajón.
- La página nunca se desplaza en horizontal; las tablas anchas se desplazan dentro de su contenedor.

## 7. Componentes (reutilizar)

| Necesidad | Clase o fragmento | Notas |
|---|---|---|
| Tarjeta | `.card`, `.card-header`, `.card-body` | Icono + título en la cabecera. |
| Indicador | `.stat`, `.stat.destacado` | Solo **uno** destacado por fila. |
| Botones | `.btn-primary`, `.btn-outline-secondary`, `.btn-outline-danger`, `.btn-sm`, `.btn-icono` | Texto con verbo: "Guardar", "Registrar pago". |
| Filtros | `form.card.filtros` con `data-autosubmit` | Etiqueta visible en cada campo. |
| Filtro por estado | `.filtros-estado` + `.filtro-pill` | Con contador cuando aporte. |
| Pestañas | `.subnav` | Submódulos de un mismo tema. |
| Tabla | `.table.table-hover` | Números a la derecha; acciones al final. |
| Vacío | `.tabla-vacia` | Explica el porqué y qué hacer. |
| Paginación | `Pagina` + `paginador.jspf` / `paginador-simple.jspf` | 10, 20 o 30 filas; muestra "Mostrando 1–10 de N". |
| Estados | `.etiqueta-estado` (`e-activa`, `e-anulada`, `e-en_revision`, `e-observada`, `e-tr-*`) | Texto corto. |
| Avisos | `.aviso-ok`, `.aviso-error`, `.aviso-aviso` | Éxito se cierra solo; error permanece. |
| Ficha | `.ficha-cabecera`, `.datos-lista` | Detalle de persona o trámite. |
| Barra de guardado | `.barra-guardar` | Formularios largos: botón siempre a la vista. |
| Historial | `.linea-tiempo` | Cambios de estado con autor y fecha. |
| Documento imprimible | `.constancia` + `doc-cabecera.jspf` / `doc-firmas.jspf` | Siempre claro, tamaño A4. |
| Carga | `data-skeleton`, `.btn.cargando` | Respuesta visible al usuario. |

Comportamientos disponibles sin escribir JavaScript: `data-confirmar`, `data-imprimir`, `data-copiar`,
`data-vista-previa`, `data-autosubmit`, `data-tema-toggle`.

## 8. Patrones de pantalla

| Tipo | Orden | Ejemplo |
|---|---|---|
| **Listado** | acciones → filtros → resumen → tabla → paginación | Estudiantes, Trámites |
| **Formulario** | secciones numeradas → campos en 1–3 columnas → acción principal y cancelar | Nuevo trámite |
| **Detalle** | cabecera con estado → datos → siguiente paso → historial al lado | Trámite, ficha del docente |
| **Planificación** | filtros → avance → bloques editables → barra de guardar | Sesiones |
| **Importación** | pasos → subir → vista previa con errores → confirmar | Estudiantes desde Excel |

## 9. Microinteracciones

- **Duraciones:** 150ms en hover y foco; 200–450ms en entradas. Curva `--su-ease` (`cubic-bezier(.2,.7,.2,1)`).
- Presionar un botón reduce a 0.97. Aparición de contenido: desvanecido con 10px de subida.
- Spinner en el botón al enviar y bloqueo del doble envío.
- Animar solo `transform` y `opacity`. Nada que mueva el diseño mientras se lee.
- Respetar siempre `prefers-reduced-motion`.

## 10. Usabilidad (10 heurísticas de Nielsen aplicadas)

| Heurística | Cómo se cumple aquí |
|---|---|
| Estado del sistema | Menú activo, spinner, avisos, porcentajes de avance. |
| Lenguaje del usuario | Términos del colegio: expediente, bimestre, libreta, apoderado. |
| Control y libertad | Cancelar, cerrar avisos, Esc, vista previa antes de cambios masivos. |
| Consistencia | Mismos componentes, posiciones y verbos. |
| Prevención de errores | Confirmación en borrados, validación en vivo, opciones inválidas deshabilitadas con motivo. |
| Reconocer antes que recordar | Etiquetas visibles, filtros que se conservan, nombres completos. |
| Eficiencia | Atajos `/` (buscar) y `[` (menú), acciones directas por fila. |
| Minimalismo | Sin información que no ayude a decidir. |
| Recuperación de errores | Mensaje que dice qué pasó y cómo resolverlo. |
| Ayuda | Texto breve junto al campo y pasos guiados en tareas complejas. |

## 11. Redacción

- Frases cortas, de tú, sin tecnicismos. Mayúscula solo inicial.
- Botón = verbo + objeto. Evita "Aceptar" u "OK".
- Error: causa y solución. Ejemplo: "La sección está llena (30/30). Elige otra o amplía el aforo".
- Confirmación destructiva: nombra lo que se borra.

## 12. Accesibilidad

- Contraste AA en ambos temas; foco siempre visible.
- Todo se puede usar con teclado; existe el enlace "Saltar al contenido".
- Cada campo con `<label>`; avisos con `role="status"` o `role="alert"`.
- Escapar siempre el texto de datos en las vistas (`<c:out>`).

## 13. Rendimiento

**Reglas para toda pantalla nueva**
- Paginar listados; nunca renderizar cientos de filas.
- Sin librerías nuevas si CSS o JavaScript propio lo resuelven.
- Imágenes con tamaño declarado y livianas (logo ≤ 1 MB).
- Evitar consultas repetidas por fila en el servidor.

**Pendientes de optimización (aún no implementados)**
- [ ] Caché del navegador y compresión para CSS, JS e imágenes.
- [ ] Unificar y minificar `suntur.css`: hoy tiene capas que se sobrescriben entre sí.
- [ ] Servir las fuentes localmente; los iconos llegan a verse como texto mientras cargan.
- [ ] Paginador también **encima** de las tablas.
- [ ] Navegación sin recargar toda la página, conservando Atrás y Adelante.

## 14. Notas técnicas del CSS

- `suntur.css` tiene tres capas en orden: base, tema "Guinda & Oro" y ajuste **minimalista**.
  **Gana la última**: los valores vigentes son los de la sección 3. Para cambiar un color, edita el bloque
  minimalista (o unifica las capas).
- El tema se aplica con `data-theme` y `data-bs-theme` en `<html>`, antes de pintar (`tema.js`).

## 15. Lista de verificación antes de entregar

- [ ] Usa tokens; se ve bien en claro **y** oscuro.
- [ ] Hay una sola acción principal.
- [ ] Funciona a 390px sin desplazamiento horizontal de la página.
- [ ] Tiene estados vacío, error, carga y éxito.
- [ ] Respeta permisos: oculta acciones que el rol no puede usar.
- [ ] Se navega con teclado y el foco se ve.
- [ ] Las listas se paginan y conservan los filtros.

## 16. Plantilla para pedir un diseño

```
Contexto: lee docs/DISENO.md.
Pantalla: <nombre y módulo>
Quién la usa: <rol> · Objetivo: <tarea principal>
Datos que muestra: <campos y volumen aproximado>
Acciones: <principal> / <secundarias>
Reglas de negocio: <validaciones y permisos>
Entrega: JSP con los componentes existentes, claro y oscuro, móvil y escritorio.
```
