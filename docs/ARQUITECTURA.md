# Arquitectura de paquetes

Organización por capas y, dentro de cada capa, por **dominio**:

```
com.suntur
├─ config/        Configuración MVC, seguridad (AuthInterceptor), conexión y carga inicial de datos
├─ controller/    Capa web. Solo hablan con SunturFacade
│   ├─ academico/ estudiante/ matricula/ docente/ seguridad/ evaluacion/ finanzas/ reporte/
│   └─ (raíz)     DashboardController, GlobalControllerAdvice, PaginaErrorController
├─ facade/        SunturFacade: fachada delgada, sin reglas; delega en los servicios
├─ service/       Lógica de negocio: un servicio por dominio
│   └─ academico/ estudiante/ matricula/ docente/ seguridad/ evaluacion/ finanzas/ reporte/
├─ dao/           Acceso a datos JDBC
│   ├─ (raíz)     BaseDAO, CrudDAO, DaoException (infraestructura)
│   └─ academico/ estudiante/ matricula/ docente/ seguridad/ evaluacion/ finanzas/ reporte/
├─ dto/           Objetos de transferencia hacia las vistas (mismos dominios)
├─ model/         Entidades del dominio (mismos dominios)
├─ exception/     NegocioException (error de regla de negocio mostrado al usuario)
└─ util/          Validaciones compartidas (DNI, correo, teléfono)
```

Flujo: `controller` → `SunturFacade` → `service` → `dao` → base de datos.

## Dominios

| Dominio | Contenido |
|---|---|
| `academico` | Años lectivos, grados, secciones (aforo), cursos, asignación docente y horarios |
| `matricula` | Matrícula, expediente, estados, constancia, traslado y promoción masiva |
| `estudiante` | Registro, búsqueda con filtros y ficha central |
| `docente` | Perfil central del docente y sus secciones |
| `seguridad` | Usuarios, roles, permisos por módulo y autenticación |
| `evaluacion` | Notas, boleta y asistencia |
| `finanzas` | Actividades y pagos |
| `reporte` | Resúmenes y promedios del tablero |

## Convenciones

- **Nombres en español** en clases, métodos y variables, incluida la `ñ`: `AñoLectivo`, `añoActual()`, `listarAños()`.
- **Lo que NO lleva `ñ`** porque es un contrato externo: columnas y tablas SQL (`anio`, `anio_lectivo`), parámetros HTTP (`?anio=`),
  variables de ruta (`/academico/anios/{anio}`), claves de configuración (`suntur.anio`), atributos del modelo de las JSP (`${anio}`)
  y nombres de las vistas (`academico/anios.jsp`). Los controladores lo declaran explícito: `@RequestParam(name = "anio") int año`.
- Los archivos fuente deben guardarse en UTF-8 (el `pom.xml` ya lo fija).

## Cómo agregar una funcionalidad

1. Regla de negocio en el servicio de su dominio (o un servicio nuevo en `service/<dominio>/`).
2. Si los controladores la necesitan, exponerla en `SunturFacade` con una línea de delegación.
3. Las dependencias entre servicios van por constructor; un servicio no depende del facade ni de los controladores.

Un servicio solo depende de DAOs y de servicios más básicos (p. ej. `PromocionService` usa `MatriculaService` y `AñoLectivoService`), sin ciclos.

## Pendiente (opcional)

- Migrar los controladores para inyectar el servicio de su dominio directamente y reducir el facade.
