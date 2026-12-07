# Suntur

Plataforma de gestión académica y administrativa para la **I.E. San José Marello N° 1220** (La Molina, Lima).
Centraliza matrículas, estudiantes, docentes, calificaciones, asistencia, pagos y reportes en una sola aplicación web.

![Java 21](https://img.shields.io/badge/Java-21-orange) ![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-green) ![MySQL 8](https://img.shields.io/badge/MySQL-8-blue)

---

## Contenido

1. [Funcionalidades](#funcionalidades)
2. [Inicio rápido](#inicio-rápido)
3. [Guía de uso](#guía-de-uso)
4. [Roles y permisos](#roles-y-permisos)
5. [Configuración](#configuración)
6. [API de integración](#api-de-integración)
7. [Arquitectura](#arquitectura)
8. [Pruebas](#pruebas)
9. [Solución de problemas](#solución-de-problemas)
10. [Documentación y hoja de ruta](#documentación-y-hoja-de-ruta)

---

## Funcionalidades

| Módulo | Qué permite |
|---|---|
| **Inicio** | Tablero según el rol. **Gestión:** accesos directos, indicadores del año, pendientes, asistencia de hoy, trámites por atender, bimestre vigente, aforo y promedio por sección. **Docentes:** sus clases, tareas por calificar, asistencia por registrar, cursos asignados y rendimiento de sus secciones. |
| **Matrículas** | Registro con **checklist de expediente**, estados, **constancia imprimible**, **cambio de sección** y **promoción masiva** de año. |
| **Estudiantes** | Búsqueda con filtros, ficha central (matrículas, asistencia y pagos), alta, edición y baja. **Importación masiva desde una plantilla de Excel** (con vista previa y validación) y exportación a Excel. |
| **Calificaciones** | El docente elige su curso y sección, crea **tareas** por bimestre, califica a sus alumnos y cierra las notas del bimestre, que alimentan la boleta. Solo ve los cursos que tiene asignados. |
| **Programación y Sesiones** | Unidades de aprendizaje y planificación semanal de sesiones por curso, con filtros (curso, bimestre, unidad, texto, semanas pendientes). El docente solo ve sus cursos. |
| **Asistencias** | Presente, tardanza, falta o **falta justificada** (con motivo) por sección y fecha; **reporte por rango de fechas** con porcentaje por alumno, alertas de riesgo y exportación a Excel. |
| **Trámites** | Bandeja central de solicitudes: matrícula y ratificación, traslado, certificado oficial de estudios, constancia de estudios, de conducta y de tercio superior. Flujo con historial, costo, plazo y **documento imprimible** con el logo de la institución. |
| **Pagos y actividades** | Actividades con monto, cobros generados por sección y registro de pagos. |
| **Reportes** | Resumen, rendimiento por sección, libretas y **exportación a Excel** (reporte institucional de varias hojas, matrículas, pagos, notas por sección). |
| **Estructura académica** | Años lectivos, grados, secciones con aforo, cursos y asignación de docentes con control de carga y de cruces de horario. Incluye **unidades de aprendizaje** y **programación semanal** de cada curso. |
| **Docentes** | Directorio con carga semanal y **ficha completa**: datos, condición laboral, cursos asignados, horas frente al máximo y horario semanal. Exportación a Excel. |
| **Seguridad** | Usuarios y roles con permisos por módulo y alcance por sección; plantillas de permisos, duplicar y eliminar roles. |
| **Configuración** | Organizada en secciones: **Institución** (datos, código modular, UGEL, director y **logo**), Parámetros, Bimestres, **Trámites** (costos y plazos), **Datos** (importar/exportar) y API. |

### Matrículas en detalle

- **Expediente:** control de Copia de DNI, Partida de nacimiento y Ficha única / Certificado de estudios. Secretaría ve de un vistazo qué falta y a qué apoderado reclamarlo (con su teléfono).
- **Estados:** `Activa`, `En revisión`, `Observada` y `Anulada`. Con los tres documentos la matrícula queda Activa; si falta alguno queda En revisión.
- **Constancia de matrícula:** documento imprimible (A4) con logo de la institución, año lectivo, nivel, grado, sección y datos del apoderado.
- **Cambio de sección:** traslado interno dentro del mismo grado, validando el aforo de la sección destino. El alumno conserva sus notas, asistencia y pagos.
- **Promoción masiva:** al abrir un nuevo año lectivo, pasa de grado a los aprobados (promedio 11 o más) y ratifica a los desaprobados. Primaria 6° pasa a Secundaria 1° y Secundaria 5° egresa. Muestra una vista previa antes de ejecutar.

### Interfaz

Menú lateral que se contrae a solo iconos (se recuerda tu elección), diseño responsivo para móvil y tablet, filtros y búsqueda en los listados, e impresión optimizada para boletas y constancias.

---

## Inicio rápido

**Requisitos:** Java 21 y, si no usas el modo de prueba, MySQL 8 (o MariaDB, p. ej. el que trae XAMPP). Maven ya viene incluido (`mvnw`).

```bash
git clone https://github.com/Aless725/SuntutERP.git
cd SuntutERP
```

### Opción A: probar en 1 minuto (sin instalar base de datos)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2      # Windows: mvnw.cmd ...
```

Abre **http://localhost:8080**. Los datos viven en memoria y se pierden al detener la aplicación.

### Opción B: con MySQL (uso normal)

1. Inicia MySQL (en XAMPP basta con el módulo **MySQL**; Apache no hace falta).
2. Ejecuta:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Abre **http://localhost:8080**.

No hay que crear nada a mano: al arrancar se crean la base `suntur_db`, las tablas y los datos base. Las bases creadas con versiones anteriores se **actualizan solas** (columnas y estados nuevos de matrícula).

Por defecto se conecta a `localhost:3306` con usuario `root` y sin contraseña. Para otro servidor, usa las variables de entorno `SUNTUR_DB_URL`, `SUNTUR_DB_USER` y `SUNTUR_DB_PASSWORD`.

### Opción C: con la base de datos completa (`suntur_db.sql`)

El archivo [`docs/sql/suntur_db.sql`](docs/sql/suntur_db.sql) trae las 29 tablas con datos de demostración. Impórtalo en una base **vacía** (si ya tienes una `suntur_db`, respáldala y elimínala antes).

**Con phpMyAdmin (XAMPP):** enciende **Apache** y **MySQL**, crea la base `suntur_db` con cotejamiento `utf8mb4_general_ci`, entra en ella y usa la pestaña **Importar** con el archivo.

**Desde la consola** (en XAMPP, `mysql` está en `C:\xampp\mysql\bin`; usa CMD o Git Bash, no PowerShell):

```bash
mysql -u root -e "CREATE DATABASE suntur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci"
mysql -u root --default-character-set=utf8mb4 suntur_db < docs/sql/suntur_db.sql
```

Después ejecuta `./mvnw spring-boot:run` y abre **http://localhost:8080**.

| Usuario (`@suntur.edu.pe`) | Contraseña |
|---|---|
| `admin` | `Admin123` |
| `secretaria`, `direccion`, `tesoreria`, `auxiliar` | `Docente123` |
| `prof.matematica` y los demás docentes (`prof.*`) | `Docente123` |

La cuenta `prof.edfisica` tiene otra contraseña; el administrador puede restablecerla. El volcado no incluye las restricciones `CHECK` de [`schema.sql`](src/main/resources/db/schema.sql).

Diagramas de las tablas principales: [modelo entidad relación](docs/modelo-entidad-relacion.png) y [diseño físico](docs/diseno-fisico.png).

### Usuarios de ejemplo (opciones A y B)

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@suntur.edu.pe` | `Admin123` |
| Docente | `docente@suntur.edu.pe` | `Docente123` |

> El usuario Docente existe solo con datos de ejemplo (perfil `h2` o `suntur.seed-demo=true`). Con la instalación por defecto la base arranca limpia, solo con el administrador: **cambia su contraseña** antes de usarlo con datos reales.
>
> **Scripts SQL** (carpeta `docs/sql/`): `datos-demo.sql` carga datos de ejemplo de todos los módulos (estudiantes, docentes, roles, trámites, tareas, pagos...) y `limpiar-datos.sql` deja el sistema listo para una implementación real. Las instrucciones están al inicio de cada archivo.

---

## Guía de uso

**Matricular a un alumno**
1. *Estudiantes → Nuevo* para registrarlo (si aún no existe).
2. *Matrículas → Nueva matrícula*: elige año, estudiante y sección (se ve el aforo de cada una).
3. Marca los documentos entregados. La matrícula queda *Activa* o *En revisión*.

**Completar un expediente pendiente**
En *Matrículas*, filtra por **Documentos pendientes**, abre el icono de expediente de la fila, marca lo recibido y guarda.

**Emitir la constancia**
En el listado, pulsa el icono de impresora de una matrícula Activa y luego **Imprimir constancia**.

**Cambiar de sección a un alumno**
Icono de intercambio en la fila, elige la sección destino (solo del mismo grado y con vacantes) y confirma.

**Abrir un nuevo año y promover alumnos**
1. *Estructura académica → Años lectivos*: crea el nuevo año.
2. *Matrículas → Promoción masiva*: elige origen y destino, revisa la vista previa y pulsa **Ejecutar promoción**.

**Calificar por tareas (docente)**
1. *Calificaciones*: elige tu sección y curso (solo aparecen los que tienes asignados) y el bimestre.
2. **Nueva tarea**: título, indicaciones, unidad, fecha de entrega y peso. Por ejemplo: "Realizar una infografía del arte del Perú en la época virreinal".
3. **Calificar**: pon la nota de 0 a 20 a cada alumno (y un comentario si quieres) y guarda.
4. Repite con las demás tareas. El *Cuadro del bimestre* muestra el promedio ponderado de cada alumno.
5. **Cerrar notas del bimestre**: registra el promedio en la boleta. Si cambias una nota, vuelve a cerrar.

La administración imprime las **libretas** de toda una sección en *Reportes → Libretas por sección*.

**Registrar asistencia**
*Asistencias*: elige sección y fecha, marca presente, tardanza o falta y guarda.

**Programar un curso (administración)**
*Estructura académica → Cursos → Programación*: define las unidades de aprendizaje y escribe el tema de cada sesión (2 por semana) desde el inicio del año escolar. Los docentes la consultan en modo lectura desde Calificaciones.

**Ajustar el sistema (administración)**
*Configuración*: parámetros generales, fechas de los 4 bimestres (y cerrarlos al terminar el periodo) y claves de API.

---

## Roles y permisos

Cada rol define un nivel por módulo (*Sin acceso*, *Lectura* o *Edición*) y si ve **todas las secciones** o solo las asignadas. Se administra en *Seguridad → Roles y permisos* y aplica de inmediato.

| Rol | Alcance |
|---|---|
| **ADMIN** | Todos los módulos con edición y todas las secciones. |
| **DOCENTE** | Tablero y estudiantes en lectura; calificaciones y asistencia con edición, solo en sus secciones y **únicamente en los cursos que tiene asignados**. |

Protecciones: nadie puede desactivarse ni quitarse su propio rol, y siempre queda al menos un administrador activo.

---

## Configuración

Archivo `src/main/resources/application.properties` (o variables de entorno donde se indica):

| Propiedad | Por defecto | Descripción |
|---|---|---|
| `server.port` | `8080` | Puerto de la aplicación. |
| `suntur.db.url` / `.user` / `.password` | MySQL local, `root`, vacío | Conexión (variables `SUNTUR_DB_URL`, `SUNTUR_DB_USER`, `SUNTUR_DB_PASSWORD`). |
| `suntur.seed-demo` | `false` | Si es `true`, carga unos pocos datos de ejemplo cuando la base está vacía (el perfil `h2` lo activa). Para una demostración completa usa `docs/sql/datos-demo.sql`. |
| `suntur.anio` | vacío | Fija el año académico. Vacío usa el año marcado como actual. |
| `suntur.carga-maxima-horas` | `30` | Valor inicial de la carga máxima semanal por docente (después se cambia en Configuración). |

Los demás parámetros (nombre de la institución, nota mínima, jornada, minutos por hora pedagógica, sesiones por semana) se cambian desde **Configuración** en la aplicación, sin tocar archivos.

Para personalizar la **constancia** con el logo de la institución, copia la imagen en `src/main/resources/static/img/logo-ie.png`.

---

## API de integración

Otros sistemas pueden **consultar** los datos de Suntur por HTTP (solo lectura, JSON). Cada sistema usa su propia clave, creada en *Configuración → API e integraciones* y enviada en el encabezado `X-API-Key`.

```bash
curl -H "X-API-Key: sk_tu_clave" "http://localhost:8080/api/v1/matriculas?anio=2026&estado=ACTIVA"
```

| Recurso | Descripción |
|---|---|
| `GET /api/v1/estado` | Estado del servicio |
| `GET /api/v1/estudiantes?texto=` · `/estudiantes/{dni}` | Buscar estudiantes · un estudiante por DNI |
| `GET /api/v1/matriculas?anio=&estado=` · `/matriculas/{id}/boleta` | Matrículas del año · boleta de notas |
| `GET /api/v1/secciones?anio=` · `/cursos` · `/periodos?anio=` · `/docentes` | Estructura académica y docentes |

Sin clave o con una clave inválida responde `401`; los métodos distintos de GET responden `405`. Las claves se guardan cifradas (hash SHA-256) y se pueden desactivar o eliminar en cualquier momento. Esta versión permite que otros sistemas consulten Suntur; no envía datos a servicios externos (por ejemplo, SIAGIE).

---

## Arquitectura

Java 21 · Spring Boot (Spring MVC) · JSP + JSTL · JDBC con patrón DAO · MySQL 8 / H2 · Bootstrap 5 y CSS propio · BCrypt.

Organización por capas y por dominio (`academico`, `matricula`, `estudiante`, `docente`, `seguridad`, `evaluacion`, `finanzas`, `reporte`):

```
controller → SunturFacade → service → dao → base de datos
```

```
src/main/java/com/suntur
├── config/        Conexión, seguridad, WebConfig y carga inicial
├── controller/    Rutas y vistas (por dominio)
├── facade/        SunturFacade: punto de entrada único, sin reglas
├── service/       Lógica de negocio (un servicio por dominio)
├── dao/           Acceso a datos JDBC
├── dto/ model/    Objetos de transferencia y entidades
├── exception/     NegocioException
└── util/          Validaciones compartidas
src/main/webapp/WEB-INF/views   Páginas JSP
src/main/resources              schema.sql, estáticos (CSS y JS)
```

Detalle y guía para extender el sistema en [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md).

---

## Pruebas

```bash
./mvnw test
```

Pruebas de integración de la fachada sobre H2: matrícula, notas, boleta, asistencia, pagos, expediente, traslado de sección y promoción masiva.

---

## Solución de problemas

| Problema | Solución |
|---|---|
| *Port 8080 was already in use* | Cierra el proceso que usa el puerto o arranca con `--server.port=8089`. |
| No conecta a MySQL | Verifica que MySQL esté iniciado y los datos de conexión. Para probar sin MySQL usa el perfil `h2`. |
| MySQL de XAMPP no inicia por *InnoDB … log sequence number is in the future* | Los archivos de datos están dañados. Arranca con `innodb_force_recovery=1` en `my.ini`, exporta lo necesario y vuelve a la configuración normal. |
| No aparecen los menús de un módulo | El rol no tiene ese módulo: asígnalo en *Seguridad → Roles y permisos*. |
| Base creada con una versión muy antigua no deja crear roles propios | Quita la restricción fija: `ALTER TABLE usuario DROP CHECK ck_usuario_rol;` (MySQL 8.0.16+). |

---

## Documentación y hoja de ruta

- [`docs/CAMBIOS.md`](docs/CAMBIOS.md): lista de cambios y mejoras.
- [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md): estructura de paquetes y convenciones.
- [`docs/PLAN_MEJORA.md`](docs/PLAN_MEJORA.md): plan por fases.
- [`docs/DISENO.md`](docs/DISENO.md): guía de diseño de la interfaz.

**Pendiente:** protección CSRF, bloqueo por intentos fallidos de acceso, notas literales de primaria (AD/A/B/C), envío de boletas a los apoderados y despliegue como WAR en un Tomcat externo.
