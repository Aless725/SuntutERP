# Suntur ERP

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
6. [Arquitectura](#arquitectura)
7. [Pruebas](#pruebas)
8. [Solución de problemas](#solución-de-problemas)
9. [Documentación y hoja de ruta](#documentación-y-hoja-de-ruta)

---

## Funcionalidades

| Módulo | Qué permite |
|---|---|
| **Tablero** | Indicadores del año, asistencia de hoy con porcentaje, lista de **pendientes** (expedientes, observadas, secciones llenas, pagos), ocupación de aforo y promedio de notas por sección. |
| **Matrículas** | Registro con **checklist de expediente**, estados, **constancia imprimible**, **cambio de sección** y **promoción masiva** de año. |
| **Estudiantes** | Búsqueda con filtros, ficha central (matrículas, asistencia y pagos), alta, edición y baja. |
| **Calificaciones** | Notas de 0 a 20 por sección, curso y bimestre, con boleta imprimible. |
| **Asistencias** | Presente, tardanza o falta por sección y fecha. |
| **Pagos y actividades** | Actividades con monto, cobros generados por sección y registro de pagos. |
| **Reportes** | Resumen, rendimiento por sección y exportación a CSV. |
| **Estructura académica** | Años lectivos, grados, secciones con aforo, cursos y asignación de docentes con control de carga y de cruces de horario. |
| **Docentes** | Directorio y ficha con DNI, especialidad y secciones asignadas. |
| **Seguridad** | Usuarios, roles y permisos por módulo, con alcance por sección. |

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

### Usuarios de ejemplo

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@suntur.edu.pe` | `Admin123` |
| Docente | `docente@suntur.edu.pe` | `Docente123` |

> Antes de usarlo con datos reales: cambia estas contraseñas y pon `suntur.seed-demo=false`.
> Los datos de ejemplo (8 estudiantes con notas, asistencia y pagos) se cargan solo si la base está vacía.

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

**Registrar notas y asistencia**
*Calificaciones* y *Asistencias*: elige sección, curso o fecha, completa y guarda. Los docentes solo ven sus secciones.

---

## Roles y permisos

Cada rol define un nivel por módulo (*Sin acceso*, *Lectura* o *Edición*) y si ve **todas las secciones** o solo las asignadas. Se administra en *Seguridad → Roles y permisos* y aplica de inmediato.

| Rol | Alcance |
|---|---|
| **ADMIN** | Todos los módulos con edición y todas las secciones. |
| **DOCENTE** | Tablero y estudiantes en lectura; notas y asistencia con edición, solo en sus secciones. |

Protecciones: nadie puede desactivarse ni quitarse su propio rol, y siempre queda al menos un administrador activo.

---

## Configuración

Archivo `src/main/resources/application.properties` (o variables de entorno donde se indica):

| Propiedad | Por defecto | Descripción |
|---|---|---|
| `server.port` | `8080` | Puerto de la aplicación. |
| `suntur.db.url` / `.user` / `.password` | MySQL local, `root`, vacío | Conexión (variables `SUNTUR_DB_URL`, `SUNTUR_DB_USER`, `SUNTUR_DB_PASSWORD`). |
| `suntur.seed-demo` | `true` | Carga datos de ejemplo si la base está vacía. Poner `false` en producción. |
| `suntur.anio` | vacío | Fija el año académico. Vacío usa el año marcado como actual. |
| `suntur.carga-maxima-horas` | `30` | Horas semanales máximas por docente. |

Para personalizar la **constancia** con el logo de la institución, copia la imagen en `src/main/resources/static/img/logo-ie.png`.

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

**Pendiente:** protección CSRF, bloqueo por intentos fallidos de acceso, notas literales de primaria (AD/A/B/C), envío de boletas a los apoderados y despliegue como WAR en un Tomcat externo.
