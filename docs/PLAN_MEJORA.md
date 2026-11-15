# Plan de mejora de Suntur ERP — 3 fases

## Visión general

| Fase | Objetivo | Estado |
|---|---|---|
| **1. Estructura académica (Admin)** | Años lectivos, grados, secciones con aforo, cursos y asignación de docentes con validaciones | Implementada (este paquete) |
| **2. Operación docente** | El docente trabaja solo con lo que se le asignó: notas y asistencia por curso asignado, horario personal, solicitudes y comunicados docente ↔ administración | Propuesta |
| **3. Gestión y analítica** | Reportes por año/sección, cobranza y morosidad, auditoría de cambios, cierre de año con pase de grado | Propuesta |

---

## Fase 1 — Diseño técnico

### Modelo de datos (nuevo, idempotente en `schema.sql`)

| Tabla | Propósito | Reglas clave |
|---|---|---|
| `anio_lectivo` | Año escolar con fechas y estado | PK `anio`; `actual` único (se cambia en transacción); `estado` ABIERTO/CERRADO |
| `grado` | Catálogo de grados por nivel | UNIQUE(nivel, numero) |
| `seccion_config` | Aforo (vacantes) por sección | `vacantes` 1–60; sin fila = 30 por defecto |
| `asignacion_docente` | Docente × curso × sección × año | UNIQUE(anio, seccion, curso); `horas_semanales` 1–20 |
| `asignacion_horario` | Franjas semanales de una asignación | día 1–5, `hora_fin > hora_inicio` |

`seccion` no se modifica: el aforo vive en `seccion_config`, así que no hace falta `ALTER TABLE` en bases existentes.

### Clases

- **Modelos / DTO**: `AnioLectivo`, `Grado`, `SeccionAforoDTO`, `AsignacionDTO`, `BloqueHorarioDTO`, `CargaDocenteDTO`.
- **DAO**: `AnioLectivoDAO`, `GradoDAO`, `AsignacionDAO`; ampliados `SeccionDAO` (aforo, creación en lote), `CursoDAO` (unicidad, uso) y `UsuarioDAO` (docentes asignables).
- **`BaseDAO`**: nuevo `enTransaccion(...)` con `setAutoCommit(false)`, `commit` y `rollback` ante cualquier error, más `consultarEn / ejecutarEn / insertarEn` que usan la conexión de la transacción.
- **`SunturFacade`**: toda la lógica y validación. Los controladores no conocen los DAO.
- **Controladores**: `AcademicoController` (años, grados, secciones, cursos) y `AsignacionController` (matriz y horarios).
- **Seguridad**: nuevo módulo `ACADEMICO` (Estructura académica) en `Modulo`; se asigna por rol en Seguridad. ADMIN siempre lo tiene.

### Rutas

| Ruta | Función |
|---|---|
| `/academico/anios` | Crear año, marcar actual, cerrar/reabrir, eliminar |
| `/academico/grados` | Catálogo de grados |
| `/academico/secciones` | Aforo y ocupación por año; nueva/editar; **generar A, B, C…** |
| `/academico/cursos` | CRUD de cursos |
| `/academico/asignaciones` | **Matriz** Sección × Curso → Docente + horas; carga por docente; copiar de otro año |
| `/academico/asignaciones/{id}/horario` | Franjas de la asignación y semana completa del docente |

### Lógica de negocio (Facade)

1. **Aforo**: `matricular` rechaza si la sección está llena o si el año está cerrado. Reducir el aforo por debajo de los matriculados se bloquea.
2. **Integridad**: no se eliminan grados con secciones, secciones con matrículas/asignaciones, cursos con notas/asignaciones, ni el año actual.
3. **Carga máxima**: suma de `horas_semanales` por docente en el año ≤ `suntur.carga-maxima-horas` (30 por defecto, configurable en `application.properties`).
4. **Cruces de horario**: al agregar una franja se rechaza si el **docente** ya tiene clase a esa hora (en cualquier sección) o si la **sección** ya tiene otro curso. Al cambiar de docente en la matriz se revalidan las franjas existentes.
5. **Horas del curso**: las franjas de una asignación no pueden superar sus horas pedagógicas (45 min c/u). Jornada válida 07:00–17:00, lunes a viernes.
6. **Acceso a sección**: al asignar un docente, se le da acceso a esa sección (`docente_seccion`) para que vea notas y asistencia; así no hay que repetirlo en Seguridad.

### Control transaccional (`setAutoCommit(false)`)

| Operación | DAO | Por qué es compuesta |
|---|---|---|
| Guardar la matriz | `AsignacionDAO.aplicarMatriz` | Crea/actualiza/elimina muchas asignaciones + da acceso a secciones |
| Copiar año | `AsignacionDAO.copiarAnio` | Asignaciones + sus franjas + accesos |
| Marcar año actual | `AnioLectivoDAO.marcarActual` | Desmarca el anterior y marca el nuevo |
| Crear sección | `SeccionDAO.crearConVacantes` | Sección + aforo |
| Generar A, B, C… | `SeccionDAO.crearVarias` | Todas o ninguna |
| Editar sección | `SeccionDAO.actualizarConVacantes` | Datos + aforo |

Las validaciones corren **antes** en el Facade sobre el estado resultante; la transacción garantiza que, si algo falla al escribir, no queda nada a medias.

### Limitaciones conocidas de la Fase 1

- Las notas y asistencias aún no se restringen por **curso asignado** (hoy se limita por sección): se resuelve en la Fase 2.
- Quitar un docente de una celda no le retira el acceso a la sección (puede tenerlo desde Seguridad); solo se agrega.
- La validación de cruces se hace antes de escribir; dos administradores guardando a la vez podrían, en teoría, producir un cruce.
- Sin horario por bloques de recreo ni feriados.

---

## Fase 2 — Operación docente (propuesta)

1. **Notas y asistencia por curso asignado**: el docente solo ve los cursos de `asignacion_docente`; asistencia por sección (tutor) o por curso.
2. **Mi horario**: vista semanal personal basada en `asignacion_horario`.
3. **Mejoras en matrículas y pagos**: filtros por sección y estado, totales y búsqueda; pagos acotados a la sección del usuario.
4. **Comunicación docente ↔ administración**: solicitudes (cambio de nota, justificación de falta) con estado y comunicados por sección.
5. **Asistencia mejorada**: observaciones por alumno, alertas por faltas y resumen por sección.

## Fase 3 — Gestión y analítica (propuesta)

1. **Cierre de año y pase de grado**: matrícula masiva al siguiente grado respetando aforo.
2. **Reportes administrativos**: ocupación por sección, carga docente, rendimiento por curso, morosidad.
3. **Auditoría**: registro de quién cambió roles, notas y asignaciones.
4. **Importación**: carga masiva de estudiantes y docentes desde Excel/CSV.
