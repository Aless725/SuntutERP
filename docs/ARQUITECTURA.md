# Arquitectura de paquetes

Organización por capas y, dentro de cada capa, por **dominio**:

```
com.suntur
├─ config/        Configuración MVC, seguridad (AuthInterceptor), conexión y carga inicial de datos
├─ controller/    Capa web (rutas y vistas)
│   ├─ academico/ estudiante/ matricula/ docente/ seguridad/ evaluacion/ finanzas/ reporte/ configuracion/
│   ├─ api/       ApiV1Controller: API REST de solo lectura (/api/v1), protegida con claves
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

Flujo: `controller` → (`SunturFacade` →) `service` → `dao` → base de datos.

Los módulos más antiguos usan `SunturFacade` como punto de entrada. Los nuevos (tareas, programación, configuración y API) inyectan directamente el servicio de su dominio; es la dirección recomendada para lo que se agregue de ahora en adelante.

## Dominios

| Dominio | Contenido |
|---|---|
| `academico` | Años lectivos, **bimestres**, grados, secciones (aforo), cursos, **unidades y programación semanal**, asignación docente y horarios | `AñoLectivoService`, `PeriodoService`, `GradoService`, `SeccionService`, `CursoService`, `ProgramacionService`, `AsignacionService`, `HorarioService` |
| `matricula` | Matrícula, expediente, estados, constancia, traslado y promoción masiva |
| `estudiante` | Registro, búsqueda con filtros y ficha central |
| `docente` | Perfil central del docente y sus secciones |
| `seguridad` | Usuarios, roles, permisos por módulo y autenticación |
| `evaluacion` | Tareas, calificación por bimestre, notas, boleta y asistencia | `TareaService`, `NotaService`, `AsistenciaService` |
| `finanzas` | Actividades y pagos |
| `reporte` | Resúmenes y promedios del tablero |
| `configuracion` | Parámetros del sistema y claves de la API de integración | `ConfiguracionService`, `ApiKeyService` |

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

- Migrar los controladores antiguos para inyectar el servicio de su dominio directamente y reducir el facade.
