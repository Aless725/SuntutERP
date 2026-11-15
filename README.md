# Suntur ERP

Sistema de gestión académica y administrativa para la **I.E. San José Marello N° 1220** (La Molina, Lima).
Curso: Desarrollo Web Integrado – UTP. Entrega: *Diseño e Implementación* (Frontend, Backend y Persistencia de Bases de Datos).

## Módulos incluidos

| Módulo | Qué permite | Quién |
|---|---|---|
| Acceso | Inicio de sesión, registro de docentes, cierre de sesión | Todos |
| Tablero | Indicadores, asistencia del día, promedio por sección | Todos (montos de cobranza solo ADMIN) |
| Estudiantes | Listar, buscar, registrar, editar y dar de baja | Consulta: todos · Cambios: ADMIN |
| Matrículas | Matricular por año y sección, anular | ADMIN |
| Calificaciones | Notas 0-20 por sección, curso y bimestre | Todos |
| Asistencias | Presente / Tardanza / Falta por sección y fecha | Todos |
| Actividades y pagos | Crear actividades, generar cobros por sección, registrar pagos | ADMIN |
| Reportes | Resumen, rendimiento, boleta de notas imprimible, exportar CSV | Todos (pagos solo ADMIN) |

## Tecnologías

Java 21 · Spring Boot (Spring MVC) · JSP + JSTL · JDBC con patrón DAO · MySQL 8 (H2 opcional para pruebas) · Bootstrap 5 (incluido localmente) + CSS propio (design system Flow 1.0: Titillium Web e iconos Material Symbols desde Google Fonts) · BCrypt para contraseñas.

## Cómo ejecutarlo

### Opción A: con MySQL (configuración principal)
1. Tener MySQL en `localhost:3306` con usuario `root` y contraseña vacía (o cambiar los datos en `src/main/resources/application.properties`, o con las variables de entorno `SUNTUR_DB_URL`, `SUNTUR_DB_USER`, `SUNTUR_DB_PASSWORD`).
2. No hace falta crear nada: al iniciar se crea la base `suntur_db`, las tablas (`src/main/resources/db/schema.sql`) y los datos base.
3. Ejecutar:
   ```
   mvnw spring-boot:run
   ```
   (en Windows `mvnw.cmd spring-boot:run`). Abrir http://localhost:8080

### Opción B: sin instalar MySQL (H2 en memoria)
```
mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
Los datos se pierden al detener la aplicación.

### Pruebas
```
mvnw test
```
Ejecuta una prueba de integración de la fachada sobre H2 (matrícula, notas, boleta, asistencia y pagos).

## Usuarios de ejemplo

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@suntur.edu.pe | Admin123 |
| DOCENTE | docente@suntur.edu.pe | Docente123 |

Cambia estas contraseñas y pon `suntur.seed-demo=false` antes de usar el sistema con datos reales.
Los datos de ejemplo (8 estudiantes, notas, asistencia y pagos) se cargan solo si la base está vacía.

## Estructura

```
src/main/java/com/suntur
├── SunturApplication.java      Arranque
├── config/                     Conexion (JDBC), WebConfig, AuthInterceptor, DatabaseInitializer
├── controller/                 C del MVC: reciben la petición y eligen la vista
├── facade/                     SunturFacade: reglas de negocio y validaciones (patrón Facade)
├── dao/                        Acceso a datos con JDBC (patrón DAO)
├── model/                      Entidades (una por tabla)
└── dto/                        Objetos de transferencia para pantallas y reportes (patrón DTO)
src/main/webapp/WEB-INF/views   V del MVC: páginas JSP
src/main/resources/static       CSS (Bootstrap + suntur.css) y JS; fuentes/iconos en fragments/head.jspf
src/main/resources/db           schema.sql
```

## Paleta (colores planos, sin degradados)

Flow 1.0 (colores planos, sin degradados): fondo `#FFFFFF`, superficie `#F9F9F8`, borde `#E5E5E5`, texto `#191919`, acento morado `#7C3AED` (hover `#6D28D9`, suave `#F3E8FF`). Definidos como variables `--su-*` en `static/css/suntur.css`.

## Alcance y mejoras pendientes

Es un desarrollo básico funcional. Queda fuera por ahora: protección CSRF, bloqueo por intentos fallidos de acceso, administración de usuarios desde la interfaz, notas literales de primaria (AD/A/B/C), envío de boletas a padres y despliegue como WAR en un Tomcat externo.

## Seguridad, roles y alcance por sección

- **Seguridad › Usuarios**: crear y editar cuentas, asignar rol, activar o desactivar y asignar secciones.
- **Seguridad › Roles y permisos**: crear roles con un nivel por módulo (*Sin acceso*, *Lectura*, *Edición*) y elegir si el rol ve **todas las secciones** o solo las asignadas.
- Los roles `ADMIN` (todo, todas las secciones) y `DOCENTE` (solo sus secciones) vienen preconfigurados.
- Los permisos se leen de la base en cada petición: un cambio aplica de inmediato.
- Protecciones: nadie puede desactivarse ni quitarse su propio rol, y siempre debe quedar un administrador activo.

**Actualizar una base de datos existente** (creada antes de Flow 1.0 y Seguridad): para crear roles propios, quita la restricción fija de roles:
```
-- MySQL 8.0.16+
ALTER TABLE usuario DROP CHECK ck_usuario_rol;
-- H2
ALTER TABLE usuario DROP CONSTRAINT ck_usuario_rol;
```
Al reiniciar, la aplicación crea las tablas `rol`, `rol_permiso` y `docente_seccion`, y carga los roles base si están vacías.

**Limitaciones conocidas**: el filtro por *curso* muestra alumnos con notas registradas en ese curso durante el año. Los pagos no se limitan por sección.

## Ficha central de estudiantes y docentes

- `/estudiantes/{id}`: ficha con datos, historial de matrículas (con boleta), asistencia del año y pagos (si el rol tiene PAGOS). El filtro de estado permite ver inactivos y reactivarlos.
- `/docentes`: directorio del personal; la ficha edita DNI, teléfono, especialidad, fecha de ingreso, dirección y secciones asignadas. Requiere el módulo DOCENTES (el rol ADMIN siempre lo tiene).
- Tabla nueva `perfil_docente` (además de `rol`, `rol_permiso`, `docente_seccion`). Los roles existentes no tienen DOCENTES: asígnelo desde Seguridad > Roles.

## Estructura académica (Fase 1)

Módulo **Estructura académica** (Administración): años lectivos, grados, secciones con aforo, cursos y matriz de asignación de docentes con validación de carga máxima y cruces de horario. Detalle técnico en `docs/PLAN_MEJORA.md`.

- Tablas nuevas (se crean solas al iniciar): `anio_lectivo`, `grado`, `seccion_config`, `asignacion_docente`, `asignacion_horario`. Al primer arranque se siembran los grados y el año lectivo actual.
- Carga máxima semanal por docente: `suntur.carga-maxima-horas` (30 por defecto).
- Los roles existentes no tienen el módulo; asígnelo en Seguridad > Roles (ADMIN siempre lo tiene).
- Si `suntur.anio` está definido, ese valor manda sobre el año marcado como actual.
