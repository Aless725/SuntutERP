# Arquitectura de paquetes

```
com.suntur
├─ config/       Configuración MVC, seguridad (AuthInterceptor), conexión y carga inicial de datos
├─ controller/   Capa web (rutas y vistas). Solo hablan con SunturFacade
├─ facade/       SunturFacade: fachada delgada, sin reglas; delega en los servicios
├─ service/      Lógica de negocio, un servicio por dominio
├─ dao/          Acceso a datos JDBC (BaseDAO + un DAO por tabla/agregado)
├─ dto/          Objetos de transferencia hacia las vistas
├─ model/        Entidades del dominio
├─ exception/    NegocioException (error de regla de negocio mostrado al usuario)
└─ util/         Validaciones compartidas (DNI, correo, teléfono)
```

Flujo: `controller` → `SunturFacade` → `service` → `dao` → base de datos.

## Servicios

| Servicio | Responsabilidad |
|---|---|
| `AnioLectivoService` | Año vigente, apertura/cierre, `exigirAnioAbierto` |
| `SeguridadService` | Autenticación, usuarios, roles, permisos y alcance de secciones |
| `EstudianteService` | Registro, búsqueda con filtros, ficha central |
| `MatriculaService` | Matrícula, expediente, estados, constancia y traslado de sección |
| `PromocionService` | Promoción y ratificación masiva entre años lectivos |
| `NotaService` | Calificaciones y boleta |
| `AsistenciaService` | Registro de asistencia |
| `PagoService` | Actividades y cobros |
| `ReporteService` | Resúmenes y promedios |
| `DocenteService` | Perfil central del docente |
| `GradoService`, `SeccionService`, `CursoService` | Catálogos de la estructura académica (aforo incluido) |
| `AsignacionService` | Matriz de asignación docente, carga máxima y cruces |
| `HorarioService` | Franjas horarias de cada asignación |

## Cómo agregar una funcionalidad

1. Regla de negocio en el servicio de su dominio (o uno nuevo en `service/`).
2. Si los controladores la necesitan, exponerla en `SunturFacade` con una línea de delegación.
3. Dependencias entre servicios por constructor; los servicios no dependen del facade ni de los controladores.

Un servicio solo depende de DAOs y de otros servicios más básicos (p. ej. `PromocionService` usa `MatriculaService` y `AnioLectivoService`), sin ciclos.

## Pendiente (opcional)

- Agrupar `dto/` y `dao/` en subpaquetes por dominio.
- Migrar los controladores para inyectar el servicio de su dominio directamente y reducir el facade.
