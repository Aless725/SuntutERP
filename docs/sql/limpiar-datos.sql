-- ============================================================================
-- Suntur ERP - LIMPIAR TODO: deja la base como recien instalada, solo con el usuario administrador
-- Compatible con MariaDB 10.4 (XAMPP) y MySQL 8.
--
-- ADVERTENCIA: BORRA TODOS LOS DATOS de forma permanente y NO pide confirmacion.
-- Haz un respaldo antes (base suntur_db > Exportar).
--
-- QUE BORRA
--   Estudiantes, matriculas, notas, tareas, asistencia, pagos y actividades, tramites,
--   asignaciones docentes y horarios, unidades y sesiones, docentes y todos los usuarios que no sean
--   administradores, roles propios, bimestres, parametros de Configuracion (vuelven a sus valores por
--   defecto), datos de la institucion, logo y claves de API. Reinicia los contadores en 1.
--
-- QUE SE QUEDA
--   * Tus usuarios administradores (con su contrasena).
--   * Los roles ADMIN y DOCENTE con sus permisos.
--   * La estructura base para que el sistema funcione: grados, secciones (con su aforo), cursos,
--     el ano lectivo y el catalogo de tramites.
--
-- COMO USARLO (phpMyAdmin)
--   1. CIERRA la aplicacion (si esta abierta, apagala).
--   2. Selecciona la base suntur_db > pestana Importar > elige este archivo (utf-8) > Continuar.
--   3. Vuelve a iniciar la aplicacion. En application.properties debe estar  suntur.seed-demo=false
--      (valor por defecto); con true la aplicacion volveria a cargar estudiantes de ejemplo.
--   Al final se muestra un resumen: todo debe estar en 0 salvo el usuario administrador.
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

START TRANSACTION;

DELETE FROM tarea_nota;
DELETE FROM tarea;
DELETE FROM sesion_clase;
DELETE FROM unidad_aprendizaje;
DELETE FROM asignacion_horario;
DELETE FROM asignacion_docente;
DELETE FROM pago;
DELETE FROM actividad;
DELETE FROM asistencia;
DELETE FROM nota;
DELETE FROM tramite_historial;
DELETE FROM tramite;
DELETE FROM matricula;
DELETE FROM estudiante;

DELETE FROM docente_seccion WHERE usuario_id IN (SELECT id FROM usuario WHERE rol <> 'ADMIN');
DELETE FROM perfil_docente  WHERE usuario_id IN (SELECT id FROM usuario WHERE rol <> 'ADMIN');
DELETE FROM usuario         WHERE rol <> 'ADMIN';

DELETE FROM rol_permiso WHERE rol_codigo NOT IN ('ADMIN', 'DOCENTE');
DELETE FROM rol         WHERE codigo     NOT IN ('ADMIN', 'DOCENTE');

DELETE FROM periodo;
DELETE FROM configuracion;
DELETE FROM api_key;
DELETE FROM institucion_archivo;

COMMIT;

SET FOREIGN_KEY_CHECKS = 1;

-- Contadores: los nuevos registros empiezan en 1
ALTER TABLE tarea              AUTO_INCREMENT = 1;
ALTER TABLE sesion_clase       AUTO_INCREMENT = 1;
ALTER TABLE unidad_aprendizaje AUTO_INCREMENT = 1;
ALTER TABLE asignacion_horario AUTO_INCREMENT = 1;
ALTER TABLE asignacion_docente AUTO_INCREMENT = 1;
ALTER TABLE pago               AUTO_INCREMENT = 1;
ALTER TABLE actividad          AUTO_INCREMENT = 1;
ALTER TABLE asistencia         AUTO_INCREMENT = 1;
ALTER TABLE nota               AUTO_INCREMENT = 1;
ALTER TABLE tramite_historial  AUTO_INCREMENT = 1;
ALTER TABLE tramite            AUTO_INCREMENT = 1;
ALTER TABLE matricula          AUTO_INCREMENT = 1;
ALTER TABLE estudiante         AUTO_INCREMENT = 1;
ALTER TABLE usuario            AUTO_INCREMENT = 1;
ALTER TABLE api_key            AUTO_INCREMENT = 1;

-- ----------------------------------------------------------------------------
-- Resultado: debe quedar todo en 0, salvo el administrador y la estructura base
-- ----------------------------------------------------------------------------
SELECT 'Estudiantes' AS tabla, COUNT(*) AS filas FROM estudiante
UNION ALL SELECT 'Matrículas', COUNT(*) FROM matricula
UNION ALL SELECT 'Notas', COUNT(*) FROM nota
UNION ALL SELECT 'Asistencias', COUNT(*) FROM asistencia
UNION ALL SELECT 'Pagos', COUNT(*) FROM pago
UNION ALL SELECT 'Trámites', COUNT(*) FROM tramite
UNION ALL SELECT 'Asignaciones docentes', COUNT(*) FROM asignacion_docente
UNION ALL SELECT 'Usuarios (solo administradores)', COUNT(*) FROM usuario
UNION ALL SELECT 'Roles (ADMIN y DOCENTE)', COUNT(*) FROM rol
UNION ALL SELECT 'Secciones (estructura base)', COUNT(*) FROM seccion
UNION ALL SELECT 'Cursos (estructura base)', COUNT(*) FROM curso;

SELECT correo, rol FROM usuario;
