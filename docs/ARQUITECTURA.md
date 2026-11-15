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

| Dominio | Contenido | Servicios |
|---|---|---|
| `academico` | Años lectivos, grados, secciones (aforo), cursos, asignación docente y horarios | `AnioLectivoService`, `GradoService`, `SeccionService`, `CursoService`, `AsignacionService`, `HorarioService` |
| `matricula` | Matrícula, expediente, estados, constancia, traslado y promoción masiva | `MatriculaService`, `PromocionService` |
| `estudiante` | Registro, búsqueda con filtros y ficha central | `EstudianteService` |
| `docente` | Perfil central del docente y sus secciones | `DocenteService` |
| `seguridad` | Usuarios, roles, permisos por módulo y autenticación | `SeguridadService` |
| `evaluacion` | Notas, boleta y asistencia | `NotaService`, `AsistenciaService` |
| `finanzas` | Actividades y pagos | `PagoService` |
| `reporte` | Resúmenes y promedios del tablero | `ReporteService` |

## Cómo agregar una funcionalidad

1. Regla de negocio en el servicio de su dominio (o un servicio nuevo en `service/<dominio>/`).
2. Si los controladores la necesitan, exponerla en `SunturFacade` con una línea de delegación.
3. Las dependencias entre servicios van por constructor. Un servicio no depende del facade ni de los controladores.

Un servicio solo depende de DAOs y de servicios más básicos (p. ej. `PromocionService` usa `MatriculaService` y `AnioLectivoService`), sin ciclos.

## Pendiente (opcional)

- Migrar los controladores para inyectar el servicio de su dominio directamente y reducir el facade.
