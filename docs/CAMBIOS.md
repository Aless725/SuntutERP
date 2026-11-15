# Lista de cambios y mejoras

Resumen de lo incorporado desde la versión anterior de este repositorio, previo a la reestructuración de paquetes.

## 1. Matrículas (esta entrega)

| Mejora | Detalle |
|---|---|
| **Checklist de expediente** | Copia de DNI, Partida de nacimiento y Ficha única / Certificado de estudios. Con los tres la matrícula queda *Activa*; si falta alguno queda *En revisión*. |
| **Estados** | `ACTIVA`, `EN_REVISION`, `OBSERVADA`, `ANULADA`. Activar exige expediente completo; Observada exige indicar el motivo. |
| **Listado mejorado** | Filtros por estado y por "documentos pendientes", buscador (estudiante, DNI, apoderado, sección), documentos entregados por fila y apoderado con teléfono para reclamar los papeles faltantes. |
| **Constancia de matrícula imprimible** | Logo de la I.E. (`static/img/logo-ie.png`, con ícono por defecto), año lectivo, nivel, grado, sección y datos del apoderado. Solo para matrículas *Activas*. |
| **Cambio de sección (traslado interno)** | Solo entre secciones del mismo grado, validando el aforo (`SeccionAforoDTO`). Conserva notas, asistencia y pagos. |
| **Promoción / ratificación masiva** | Al abrir un nuevo año lectivo: vista previa y ejecución. Aprobado = promedio >= 11. Primaria 6° pasa a Secundaria 1°; Secundaria 5° egresa; desaprobados ratifican (opcional). Respeta letra de sección y aforo. |
| **Formulario de nueva matrícula** | Muestra el aforo de cada sección, filtro de estudiantes y selector de año lectivo. |
| **Estados vigentes** | Todo lo que no sea `ANULADA` cuenta como matriculado (aforo, notas, asistencia, pagos y reportes). |

**Base de datos:** `DatabaseInitializer` migra bases existentes al arrancar (columnas `doc_dni`, `doc_partida`, `doc_certificado`, `observacion`; estado ampliado; restricción `ck_matricula_estado_v2`). Es idempotente y las matrículas previas quedan con documentos completos.

## 2. Interfaz

- **Sidebar contraíble** a solo iconos, con etiqueta al pasar el cursor, recordado entre visitas (`localStorage`). En móvil sigue siendo un menú desplegable.
- Nuevos estilos: filtros por estado, chips de documentos, tarjetas de aforo, constancia y reglas de impresión (A4).

## 3. Estructura académica (Fase 1, ver `PLAN_MEJORA.md`)

Años lectivos, catálogo de grados, secciones con aforo, cursos y asignación de docentes (matriz sección × curso, carga máxima, horarios sin cruces). Módulo `ACADEMICO` y transacciones con `setAutoCommit(false)` en las operaciones compuestas.

## 4. Seguridad, docentes y fichas

- Roles y permisos por módulo (`Modulo`, `RolDAO`, pantallas en `/seguridad`), con alcance de secciones por docente.
- Gestión de docentes con perfil (`PerfilDocenteDAO`) y ficha central del estudiante.
- Página de error unificada y vistas compartidas (`head.jspf`, `subnav-academico.jspf`).

## 5. Calidad

- `SunturFacadeTest` (H2 en memoria): flujo de matrícula, notas y pagos, y el nuevo flujo de expediente, traslado y promoción masiva.

## 6. Reestructuración de paquetes

- `SunturFacade` (1.348 líneas) pasa a fachada delgada; la lógica vive en 15 servicios de `com.suntur.service`, uno por dominio.
- `model`, `dao`, `dto`, `service` y `controller` se agrupan en subpaquetes por dominio (`academico`, `matricula`, `estudiante`, `docente`, `seguridad`, `evaluacion`, `finanzas`, `reporte`).
- `NegocioException` pasa a `com.suntur.exception` y las validaciones compartidas a `com.suntur.util`.
- Sin cambios de comportamiento. Detalle en `docs/ARQUITECTURA.md`.

## 7. Tablero renovado

- Saludo y fecha, y cuatro indicadores: estudiantes activos, matrículas del año (activas / en revisión / observadas), vacantes disponibles y monto por cobrar.
- **Asistencia de hoy:** porcentaje y barra apilada de presentes, tardanzas y faltas, con leyenda y conteos.
- **Requiere atención:** expedientes incompletos, matrículas observadas, secciones sin vacantes, pagos por cobrar y asistencia sin registrar, cada uno con enlace a su módulo (según permisos).
- **Ocupación de aforo** y **promedio de notas por sección** como barras, con la línea del mínimo aprobatorio (11).
- Los docentes ven solo sus secciones. Diseño responsivo.

## 8. Docencia, programación y configuración

- **Calificaciones por tareas:** el docente elige sección, curso y bimestre; crea tareas (título, indicaciones, unidad, fecha de entrega, peso), califica a cada alumno (0 a 20, con comentario opcional) y **cierra las notas del bimestre**, que se registran en la boleta como promedio ponderado.
- **Solo sus cursos:** un docente únicamente ve y califica los cursos que tiene asignados en Estructura académica; el administrador ve todos.
- **Bimestres:** el año se divide en 4 periodos (se generan solos y se ajustan en Configuración). Un bimestre cerrado deja de admitir tareas y notas.
- **Unidades de aprendizaje y programación semanal** por curso: unidades por bimestre y sesiones (2 por semana) desde el inicio del año escolar; los docentes la consultan en lectura.
- **Libretas** de toda una sección, imprimibles (una por página), en Reportes.
- **Configuración** (módulo nuevo, solo administrador): parámetros generales (institución, nota mínima, jornada, minutos por hora pedagógica, carga máxima docente, sesiones por semana), bimestres y **claves de API**.
- **API de integración v1** (solo lectura, JSON, protegida con `X-API-Key`): estudiantes, matrículas, boletas, secciones, cursos, periodos y docentes.
- Base de datos: 7 tablas nuevas (`configuracion`, `periodo`, `unidad_aprendizaje`, `sesion_clase`, `tarea`, `tarea_nota`, `api_key`) que la aplicación crea sola al iniciar.

## Próximos pasos

Gráficos de tendencia (matrículas y asistencia por mes), exportación del tablero y recordatorios de tareas para los alumnos.
