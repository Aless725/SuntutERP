-- ============================================================================
-- Suntur ERP - DATOS DE DEMOSTRACION (todos los modulos)
-- Compatible con MariaDB 10.4 (XAMPP) y MySQL 8.
--
-- QUE HACE
--   Carga datos de ejemplo para probar y mostrar TODOS los modulos del sistema:
--     * Seguridad ..... 4 roles (Secretaria, Direccion, Auxiliar, Tesoreria) con sus permisos y 12 usuarios
--     * Docentes ...... 8 docentes (uno por curso) con perfil, condicion laboral y secciones asignadas
--     * Estudiantes ... unos 200 estudiantes repartidos en las 21 secciones (DNI 72000001 en adelante)
--     * Matriculas .... del ano lectivo actual, con expediente y estados (activa, en revision, observada, anulada)
--     * Estructura .... bimestres, asignacion docente y horario semanal en 4 secciones (todos los cursos)
--     * Programacion .. unidades de aprendizaje (4 por curso) y sesiones de clase de las primeras 12 semanas
--     * Tareas ........ Unas 250 tareas (2 por bimestre y curso) con calificacion; los promedios alimentan las notas de los bimestres 1 a 3
--     * Notas ......... 8 cursos x bimestres 1 a 3 para todos los alumnos
--     * Asistencia ... ultimos dias habiles, con tardanzas, faltas y faltas justificadas
--     * Pagos ......... actividades (paseo, aniversario, robotica, APAFA, graduacion) pagadas y pendientes
--     * Tramites ...... 14 tramites en distintos estados, con su historial
--     * Institucion ... datos de ejemplo (codigo modular, UGEL, director...) en Configuracion
--
-- USUARIOS DE EJEMPLO (la contrasena de TODOS es:  Docente123)
--     secretaria@suntur.edu.pe   tesoreria@suntur.edu.pe   direccion@suntur.edu.pe   auxiliar@suntur.edu.pe
--     prof.matematica@suntur.edu.pe, prof.comunicacion@..., prof.ciencia@..., prof.personal@...,
--     prof.ingles@..., prof.arte@..., prof.edfisica@..., prof.religion@...   (todos @suntur.edu.pe)
--
-- COMO USARLO (phpMyAdmin)
--   1. Haz un respaldo: base suntur_db > Exportar.
--   2. Inicia la aplicacion al menos una vez (crea las tablas y los datos base).
--   3. Selecciona la base suntur_db > pestana Importar > elige este archivo (utf-8) > Continuar.
--
-- NOTAS
--   * No borra nada y se puede ejecutar de nuevo sin duplicar (usa INSERT IGNORE / NOT EXISTS).
--   * Usa el ano lectivo marcado como actual en la base.
--   * Para dejar el sistema limpio y listo para usar con datos reales: docs/sql/limpiar-datos.sql
-- ============================================================================

SET NAMES utf8mb4;

SET @anio := COALESCE((SELECT anio FROM anio_lectivo WHERE actual = TRUE LIMIT 1), YEAR(CURDATE()));
SET @clave := '$2a$10$9agDg.3enW7KoFdaNTMv7eZXuG3IE34xs9PINoM6nKux/7U/ZJAtm';   -- Docente123

START TRANSACTION;

-- ----------------------------------------------------------------------------
-- 1. Roles adicionales y permisos
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO rol (codigo, nombre, descripcion, total_secciones, sistema) VALUES
('SECRETARIA', 'Secretaria',            'Matriculas, estudiantes y tramites',                       TRUE,  FALSE),
('DIRECCION',  'Direccion',             'Consulta general y gestion de tramites',                   TRUE,  FALSE),
('AUXILIAR',   'Auxiliar de educacion', 'Asistencia de las secciones que tiene a cargo',            FALSE, FALSE),
('TESORERIA',  'Tesoreria',             'Pagos, actividades y reportes financieros',               TRUE,  FALSE);

INSERT IGNORE INTO rol_permiso (rol_codigo, modulo, nivel) VALUES
('SECRETARIA', 'TABLERO', 'LECTURA'), ('SECRETARIA', 'ESTUDIANTES', 'EDICION'), ('SECRETARIA', 'MATRICULAS', 'EDICION'),
('SECRETARIA', 'TRAMITES', 'EDICION'), ('SECRETARIA', 'PAGOS', 'LECTURA'), ('SECRETARIA', 'REPORTES', 'LECTURA'),
('DIRECCION', 'TABLERO', 'LECTURA'), ('DIRECCION', 'ESTUDIANTES', 'LECTURA'), ('DIRECCION', 'MATRICULAS', 'LECTURA'),
('DIRECCION', 'TRAMITES', 'EDICION'), ('DIRECCION', 'NOTAS', 'LECTURA'), ('DIRECCION', 'ASISTENCIAS', 'LECTURA'),
('DIRECCION', 'PAGOS', 'LECTURA'), ('DIRECCION', 'REPORTES', 'LECTURA'), ('DIRECCION', 'DOCENTES', 'LECTURA'),
('DIRECCION', 'ACADEMICO', 'LECTURA'),
('DIRECCION', 'PROGRAMACION', 'LECTURA'), ('DIRECCION', 'SESIONES', 'LECTURA'),
('DOCENTE', 'PROGRAMACION', 'EDICION'), ('DOCENTE', 'SESIONES', 'EDICION'),
('AUXILIAR', 'TABLERO', 'LECTURA'), ('AUXILIAR', 'ESTUDIANTES', 'LECTURA'), ('AUXILIAR', 'ASISTENCIAS', 'EDICION'),
('TESORERIA', 'TABLERO', 'LECTURA'), ('TESORERIA', 'ESTUDIANTES', 'LECTURA'), ('TESORERIA', 'PAGOS', 'EDICION'),
('TESORERIA', 'REPORTES', 'LECTURA');

-- ----------------------------------------------------------------------------
-- 2. Usuarios: personal administrativo y 8 docentes (uno por curso)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO usuario (nombres, apellidos, correo, password, rol, activo) VALUES
('Ana',      'Quispe Ramos',     'secretaria@suntur.edu.pe',        @clave, 'SECRETARIA', TRUE),
('Luis',     'Ortiz Medina',     'direccion@suntur.edu.pe',         @clave, 'DIRECCION',  TRUE),
('Sandra',   'Chavez Torres',    'tesoreria@suntur.edu.pe',         @clave, 'TESORERIA',  TRUE),
('Victor',   'Gomez Perez',      'auxiliar@suntur.edu.pe',          @clave, 'AUXILIAR',   TRUE),
('Carlos',   'Mendoza Ruiz',     'prof.matematica@suntur.edu.pe',   @clave, 'DOCENTE',    TRUE),
('Rosa',     'Delgado Vega',     'prof.comunicacion@suntur.edu.pe', @clave, 'DOCENTE',    TRUE),
('Elena',    'Castillo Rojas',   'prof.ciencia@suntur.edu.pe',      @clave, 'DOCENTE',    TRUE),
('Jorge',    'Salazar Leon',     'prof.personal@suntur.edu.pe',     @clave, 'DOCENTE',    TRUE),
('Patricia', 'Nunez Cruz',       'prof.ingles@suntur.edu.pe',       @clave, 'DOCENTE',    TRUE),
('Miguel',   'Herrera Diaz',     'prof.arte@suntur.edu.pe',         @clave, 'DOCENTE',    TRUE),
('Raul',     'Campos Silva',     'prof.edfisica@suntur.edu.pe',     @clave, 'DOCENTE',    TRUE),
('Teresa',   'Vargas Flores',    'prof.religion@suntur.edu.pe',     @clave, 'DOCENTE',    TRUE);

SET @uid_sec := (SELECT id FROM usuario WHERE correo = 'secretaria@suntur.edu.pe');

-- Docente de cada curso (tabla temporal de apoyo; cidx = posicion del curso: 0 a 7)
CREATE TEMPORARY TABLE tmp_prof (curso_id INT PRIMARY KEY, usuario_id INT NOT NULL, cidx INT NOT NULL);
INSERT INTO tmp_prof (curso_id, usuario_id, cidx)
SELECT c.id, u.id, (SELECT COUNT(*) FROM curso c2 WHERE c2.id < c.id)
FROM curso c
JOIN (SELECT 'Matemática' AS curso, 'prof.matematica@suntur.edu.pe' AS correo
      UNION ALL SELECT 'Comunicación',        'prof.comunicacion@suntur.edu.pe'
      UNION ALL SELECT 'Ciencia y Tecnología', 'prof.ciencia@suntur.edu.pe'
      UNION ALL SELECT 'Personal Social',     'prof.personal@suntur.edu.pe'
      UNION ALL SELECT 'Inglés',              'prof.ingles@suntur.edu.pe'
      UNION ALL SELECT 'Arte y Cultura',      'prof.arte@suntur.edu.pe'
      UNION ALL SELECT 'Educación Física',    'prof.edfisica@suntur.edu.pe'
      UNION ALL SELECT 'Educación Religiosa', 'prof.religion@suntur.edu.pe') m ON m.curso = c.nombre
JOIN usuario u ON u.correo = m.correo;

-- Secciones de la demostracion de docencia (sidx = posicion: 0 a 3)
CREATE TEMPORARY TABLE tmp_sec (seccion_id INT PRIMARY KEY, sidx INT NOT NULL);
INSERT INTO tmp_sec (seccion_id, sidx)
SELECT s.id, x.sidx
FROM seccion s
JOIN (SELECT 'Primaria' AS nivel, 1 AS grado, 'A' AS nombre, 0 AS sidx
      UNION ALL SELECT 'Primaria', 1, 'B', 1
      UNION ALL SELECT 'Primaria', 2, 'A', 2
      UNION ALL SELECT 'Secundaria', 1, 'A', 3) x
  ON x.nivel = s.nivel AND x.grado = s.grado AND x.nombre = s.nombre;

-- Perfil de los docentes
INSERT IGNORE INTO perfil_docente (usuario_id, dni, telefono, especialidad, fecha_ingreso, direccion, condicion, titulo)
SELECT u.id, p.dni, p.telefono, p.especialidad, p.ingreso, p.direccion, p.condicion, p.titulo
FROM usuario u
JOIN (SELECT 'prof.matematica@suntur.edu.pe' AS correo, '40111001' AS dni, '987100001' AS telefono, 'Matemática' AS especialidad,
             '2015-03-01' AS ingreso, 'Av. Los Olivos 120, La Molina' AS direccion, 'NOMBRADO' AS condicion,
             'Licenciado en Educación Matemática' AS titulo
      UNION ALL SELECT 'prof.comunicacion@suntur.edu.pe', '40111002', '987100002', 'Comunicación', '2012-03-01',
             'Jr. Las Flores 45, Ate', 'NOMBRADO', 'Licenciada en Educación - Lengua y Literatura'
      UNION ALL SELECT 'prof.ciencia@suntur.edu.pe', '40111003', '987100003', 'Ciencia y Tecnología', '2018-03-01',
             'Calle Los Pinos 88, Surco', 'CONTRATADO', 'Licenciada en Biología'
      UNION ALL SELECT 'prof.personal@suntur.edu.pe', '40111004', '987100004', 'Personal Social', '2016-03-01',
             'Av. La Paz 310, San Borja', 'NOMBRADO', 'Licenciado en Historia y Geografía'
      UNION ALL SELECT 'prof.ingles@suntur.edu.pe', '40111005', '987100005', 'Inglés', '2019-03-01',
             'Jr. Libertad 77, Santa Anita', 'CONTRATADO', 'Licenciada en Idiomas - Inglés'
      UNION ALL SELECT 'prof.arte@suntur.edu.pe', '40111006', '987100006', 'Arte y Cultura', '2020-03-01',
             'Av. Primavera 560, Surco', 'CONTRATADO', 'Licenciado en Educación Artística'
      UNION ALL SELECT 'prof.edfisica@suntur.edu.pe', '40111007', '987100007', 'Educación Física', '2014-03-01',
             'Calle Real 23, La Victoria', 'NOMBRADO', 'Licenciado en Educación Física'
      UNION ALL SELECT 'prof.religion@suntur.edu.pe', '40111008', '987100008', 'Educación Religiosa', '2017-03-01',
             'Av. Santa Rosa 150, San Luis', 'CONTRATADO', 'Licenciada en Ciencias Religiosas') p
  ON p.correo = u.correo;

-- Secciones que ve cada docente (rol sin alcance total) y las del auxiliar
INSERT IGNORE INTO docente_seccion (usuario_id, seccion_id)
SELECT p.usuario_id, s.seccion_id FROM tmp_prof p CROSS JOIN tmp_sec s;

INSERT IGNORE INTO docente_seccion (usuario_id, seccion_id)
SELECT u.id, s.seccion_id FROM usuario u CROSS JOIN tmp_sec s
WHERE u.correo = 'auxiliar@suntur.edu.pe' AND s.sidx IN (0, 1);

-- ----------------------------------------------------------------------------
-- 3. Bimestres del ano (1 a 3 cerrados, 4 abierto)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO periodo (anio, numero, nombre, fecha_inicio, fecha_fin, estado) VALUES
(@anio, 1, 'I Bimestre',   CONCAT(@anio, '-03-01'), CONCAT(@anio, '-05-15'), 'CERRADO'),
(@anio, 2, 'II Bimestre',  CONCAT(@anio, '-05-18'), CONCAT(@anio, '-07-31'), 'CERRADO'),
(@anio, 3, 'III Bimestre', CONCAT(@anio, '-08-03'), CONCAT(@anio, '-10-09'), 'CERRADO'),
(@anio, 4, 'IV Bimestre',  CONCAT(@anio, '-10-12'), CONCAT(@anio, '-12-19'), 'ABIERTO');

-- ----------------------------------------------------------------------------
-- 4. Estudiantes (idx = posicion global: 12 plazas por seccion, se usan 8 a 12)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO estudiante (dni, nombres, apellidos, fecha_nacimiento, direccion, apoderado, telefono_apoderado, estado)
SELECT
    CAST(72000000 + t.idx AS CHAR),
    ELT(1 + MOD(t.idx * 7, 30), 'Camila','Mateo','Valentina','Santiago','Sofía','Sebastián','Isabella','Matías',
        'Luciana','Gabriel','Mía','Diego','Fernanda','Adrián','Daniela','Joaquín','Renata','Álvaro','Antonella',
        'Thiago','Alejandra','Bruno','Valeria','Nicolás','Ximena','Lucas','Andrea','Emilio','Natalia','Franco'),
    CONCAT(
        ELT(1 + MOD(t.idx * 11 + FLOOR(t.idx / 30) * 7, 30), 'Quispe','Huamán','Flores','Ramos','Torres','Mendoza',
            'Castillo','Rojas','Vargas','León','Salazar','Paredes','Chávez','Ortiz','Medina','Cruz','Rodríguez',
            'García','Gómez','Díaz','Pérez','Sánchez','Ramírez','Cárdenas','Silva','Vega','Campos','Núñez',
            'Delgado','Herrera'),
        ' ',
        ELT(1 + MOD(t.idx * 13 + FLOOR(t.idx / 30) * 3 + 5, 30), 'Quispe','Huamán','Flores','Ramos','Torres','Mendoza',
            'Castillo','Rojas','Vargas','León','Salazar','Paredes','Chávez','Ortiz','Medina','Cruz','Rodríguez',
            'García','Gómez','Díaz','Pérez','Sánchez','Ramírez','Cárdenas','Silva','Vega','Campos','Núñez',
            'Delgado','Herrera')),
    -- Edad segun el grado: Primaria 1° = 6 anos ... Secundaria 1° = 12 anos
    MAKEDATE(@anio - IF(t.nivel = 'Primaria', 5 + t.grado, 11 + t.grado), 1 + MOD(t.idx * 37, 360)),
    CONCAT('Mz. ', CHAR(65 + MOD(t.idx, 10)), ' Lt. ', 1 + MOD(t.idx * 3, 40), ', ',
        ELT(1 + MOD(t.idx * 5, 8), 'La Molina','Ate','Santiago de Surco','San Borja','Santa Anita','Cieneguilla',
            'La Victoria','San Luis'), ', Lima'),
    CONCAT(
        ELT(1 + MOD(t.idx * 3, 20), 'María','José','Rosa','Luis','Carmen','Juan','Ana','Carlos','Elena','Jorge',
            'Patricia','Miguel','Lucía','Pedro','Sandra','Víctor','Gladys','Raúl','Teresa','Manuel'),
        ' ',
        ELT(1 + MOD(t.idx * 11 + FLOOR(t.idx / 30) * 7, 30), 'Quispe','Huamán','Flores','Ramos','Torres','Mendoza',
            'Castillo','Rojas','Vargas','León','Salazar','Paredes','Chávez','Ortiz','Medina','Cruz','Rodríguez',
            'García','Gómez','Díaz','Pérez','Sánchez','Ramírez','Cárdenas','Silva','Vega','Campos','Núñez',
            'Delgado','Herrera')),
    CONCAT('9', LPAD(MOD(t.idx * 7919, 100000000), 8, '0')),
    'ACTIVO'
FROM (
    SELECT s.nivel, s.grado, (s.id - 1) * 12 + k.n AS idx
    FROM seccion s
    JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
          UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11
          UNION ALL SELECT 12) k
      ON k.n <= 8 + MOD(s.id * 3, 5)
) t;

-- ----------------------------------------------------------------------------
-- 5. Matriculas del ano con expediente (una por estudiante; no duplica si ya existe)
-- ----------------------------------------------------------------------------
INSERT INTO matricula (estudiante_id, seccion_id, anio, fecha, estado, doc_dni, doc_partida, doc_certificado, observacion)
SELECT y.id,
       FLOOR((y.idx - 1) / 12) + 1,
       @anio,
       DATE_ADD(MAKEDATE(@anio, 12), INTERVAL MOD(y.idx * 13, 50) DAY),
       y.est,
       IF(y.est = 'OBSERVADA' AND MOD(y.idx, 5) = 0, 0, 1),
       CASE y.est WHEN 'EN_REVISION' THEN MOD(y.idx, 2)
                  WHEN 'OBSERVADA'   THEN IF(MOD(y.idx, 3) = 0, 0, 1)
                  ELSE 1 END,
       IF(y.est IN ('EN_REVISION', 'OBSERVADA'), 0, 1),
       CASE y.est
            WHEN 'EN_REVISION' THEN 'El apoderado se comprometió a entregar los documentos faltantes'
            WHEN 'OBSERVADA'   THEN ELT(1 + MOD(y.idx, 4), 'Falta sello en el certificado de estudios',
                 'Certificado de estudios ilegible; presentar copia', 'Partida de nacimiento con enmendaduras',
                 'Pendiente confirmar datos del apoderado')
            WHEN 'ANULADA'     THEN 'Retiro del estudiante a solicitud del apoderado'
            ELSE NULL END
FROM (
    SELECT e.id, CAST(e.dni AS UNSIGNED) - 72000000 AS idx,
           CASE WHEN MOD((CAST(e.dni AS UNSIGNED) - 72000000) * 17, 100) < 82 THEN 'ACTIVA'
                WHEN MOD((CAST(e.dni AS UNSIGNED) - 72000000) * 17, 100) < 92 THEN 'EN_REVISION'
                WHEN MOD((CAST(e.dni AS UNSIGNED) - 72000000) * 17, 100) < 98 THEN 'OBSERVADA'
                ELSE 'ANULADA' END AS est
    FROM estudiante e
    WHERE e.dni BETWEEN '72000001' AND '72999999'
) y
WHERE NOT EXISTS (SELECT 1 FROM matricula m WHERE m.estudiante_id = y.id AND m.anio = @anio);

-- ----------------------------------------------------------------------------
-- 6. Notas: 8 cursos x bimestres 1 a 3 (las matriculas anuladas no tienen notas)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO nota (matricula_id, curso_id, bimestre, valor)
SELECT m.id, c.id, b.n, LEAST(20, GREATEST(6, 9 + MOD(m.id * 7, 10) + MOD(m.id * 5 + c.id * 3 + b.n * 7, 7) - 3))
FROM matricula m
JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
CROSS JOIN curso c
CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3) b
WHERE m.anio = @anio AND m.estado <> 'ANULADA';

-- ----------------------------------------------------------------------------
-- 7. Asistencia: dias habiles de las ultimas semanas (hasta hoy)
-- ----------------------------------------------------------------------------
CREATE TEMPORARY TABLE tmp_fechas (d DATE PRIMARY KEY);
INSERT INTO tmp_fechas
SELECT f.d
FROM (
    SELECT DATE_SUB(CURDATE(), INTERVAL (a.n + b.n * 10) DAY) AS d
    FROM (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
          UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3) b
) f
WHERE WEEKDAY(f.d) < 5 AND f.d >= CONCAT(@anio, '-03-01');

INSERT IGNORE INTO asistencia (matricula_id, fecha, estado, observacion)
SELECT m.id, f.d,
       CASE WHEN MOD(m.id * 31 + DAYOFYEAR(f.d) * 17, 100) < 85 THEN 'P'
            WHEN MOD(m.id * 31 + DAYOFYEAR(f.d) * 17, 100) < 92 THEN 'T'
            WHEN MOD(m.id * 31 + DAYOFYEAR(f.d) * 17, 100) < 97 THEN 'F'
            ELSE 'J' END,
       CASE WHEN MOD(m.id * 31 + DAYOFYEAR(f.d) * 17, 100) >= 97
            THEN ELT(1 + MOD(m.id, 3), 'Cita médica', 'Enfermedad (certificado médico)', 'Viaje familiar') END
FROM matricula m
JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
CROSS JOIN tmp_fechas f
WHERE m.anio = @anio AND m.estado <> 'ANULADA';

DROP TEMPORARY TABLE tmp_fechas;

-- ----------------------------------------------------------------------------
-- 8. Actividades y pagos
-- ----------------------------------------------------------------------------
INSERT INTO actividad (nombre, descripcion, monto, fecha)
SELECT x.nombre, x.descripcion, x.monto, x.fecha
FROM (SELECT 'Paseo escolar' AS nombre, 'Visita cultural del año' AS descripcion, 35.00 AS monto, CONCAT(@anio, '-09-12') AS fecha
      UNION ALL SELECT 'Aniversario institucional', 'Cuota de actividades por aniversario', 20.00, CONCAT(@anio, '-08-15')
      UNION ALL SELECT 'Taller de robótica', 'Taller complementario semestral', 60.00, CONCAT(@anio, '-04-20')
      UNION ALL SELECT 'Cuota APAFA', 'Aporte anual de la asociación de padres de familia', 30.00, CONCAT(@anio, '-03-31')
      UNION ALL SELECT 'Excursión científica', 'Visita al museo de ciencias (secundaria)', 45.00, CONCAT(@anio, '-10-03')
      UNION ALL SELECT 'Uniforme deportivo', 'Buzo y polo de Educación Física', 80.00, CONCAT(@anio, '-03-10')
      UNION ALL SELECT 'Ceremonia de promoción', 'Ceremonia y recuerdos de fin de nivel', 120.00, CONCAT(@anio, '-12-15')) x
WHERE NOT EXISTS (SELECT 1 FROM actividad a WHERE a.nombre = x.nombre);

-- Paseo (solo primaria), aniversario y APAFA (todos), robotica (~25 %), excursion (secundaria),
-- ceremonia (6° de primaria y 5° de secundaria); alrededor del 60 % ya pagado
INSERT IGNORE INTO pago (matricula_id, actividad_id, monto, fecha_pago, estado)
SELECT t.mid, t.aid, t.monto,
       IF(t.pagado, DATE_ADD(CONCAT(@anio, '-10-15'), INTERVAL MOD(t.mid * 3, 28) DAY), NULL),
       IF(t.pagado, 'PAGADO', 'PENDIENTE')
FROM (
    SELECT m.id AS mid, a.id AS aid, a.monto, (MOD(m.id * 7 + a.id * 13, 100) < 60) AS pagado
    FROM matricula m
    JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
    JOIN seccion s ON s.id = m.seccion_id
    JOIN actividad a ON (a.nombre IN ('Aniversario institucional', 'Cuota APAFA'))
                     OR (a.nombre = 'Taller de robótica' AND MOD(m.id, 4) = 0)
                     OR (a.nombre = 'Paseo escolar' AND s.nivel = 'Primaria')
                     OR (a.nombre = 'Excursión científica' AND s.nivel = 'Secundaria')
                     OR (a.nombre = 'Ceremonia de promoción' AND ((s.nivel = 'Primaria' AND s.grado = 6)
                                                                  OR (s.nivel = 'Secundaria' AND s.grado = 5)))
    WHERE m.anio = @anio AND m.estado <> 'ANULADA'
) t;

-- ----------------------------------------------------------------------------
-- 9. Asignacion docente y horario semanal (4 secciones x 8 cursos, 2 horas cada uno)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO asignacion_docente (anio, usuario_id, seccion_id, curso_id, horas_semanales)
SELECT @anio, p.usuario_id, s.seccion_id, p.curso_id, 2
FROM tmp_prof p CROSS JOIN tmp_sec s;

-- Un bloque de 90 minutos por curso: sin cruces dentro de la seccion ni para cada docente
INSERT INTO asignacion_horario (asignacion_id, dia, hora_inicio, hora_fin)
SELECT ad.id, MOD(p.cidx + s.sidx, 5) + 1,
       IF(p.cidx < 5, '08:00:00', '10:00:00'), IF(p.cidx < 5, '09:30:00', '11:30:00')
FROM asignacion_docente ad
JOIN tmp_prof p ON p.usuario_id = ad.usuario_id AND p.curso_id = ad.curso_id
JOIN tmp_sec s ON s.seccion_id = ad.seccion_id
WHERE ad.anio = @anio
  AND NOT EXISTS (SELECT 1 FROM asignacion_horario h WHERE h.asignacion_id = ad.id);

-- ----------------------------------------------------------------------------
-- 10. Unidades de aprendizaje (una por bimestre y curso)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO unidad_aprendizaje (anio, curso_id, numero, titulo, descripcion, bimestre)
SELECT @anio, c.id, x.numero, x.titulo, x.descripcion, x.numero
FROM curso c
JOIN (
    SELECT 'Matemática' AS curso, 1 AS numero, 'Números y operaciones con naturales' AS titulo, 'Sistema de numeración, adición y sustracción' AS descripcion
    UNION ALL SELECT 'Matemática', 2, 'Fracciones y decimales', 'Representación y operaciones básicas'
    UNION ALL SELECT 'Matemática', 3, 'Geometría y medida', 'Figuras, perímetro, área y volumen'
    UNION ALL SELECT 'Matemática', 4, 'Estadística y probabilidad', 'Tablas, gráficos y situaciones de azar'
    UNION ALL SELECT 'Comunicación', 1, 'Comprensión de textos narrativos', 'Cuentos, fábulas y leyendas'
    UNION ALL SELECT 'Comunicación', 2, 'Producción de textos descriptivos', 'Descripción de personas, lugares y objetos'
    UNION ALL SELECT 'Comunicación', 3, 'Textos instructivos y noticias', 'Recetas, instrucciones y la noticia'
    UNION ALL SELECT 'Comunicación', 4, 'Poesía y expresión oral', 'Declamación, rimas y exposiciones'
    UNION ALL SELECT 'Ciencia y Tecnología', 1, 'Los seres vivos y su entorno', 'Plantas, animales y ecosistemas'
    UNION ALL SELECT 'Ciencia y Tecnología', 2, 'Materia y energía', 'Estados de la materia y fuentes de energía'
    UNION ALL SELECT 'Ciencia y Tecnología', 3, 'El cuerpo humano y la salud', 'Sistemas del cuerpo y hábitos saludables'
    UNION ALL SELECT 'Ciencia y Tecnología', 4, 'Tierra y universo', 'El sistema solar y los fenómenos naturales'
    UNION ALL SELECT 'Personal Social', 1, 'Identidad y convivencia', 'Derechos, deberes y normas del aula'
    UNION ALL SELECT 'Personal Social', 2, 'Culturas prehispánicas del Perú', 'Caral, Chavín, Nazca e Incas'
    UNION ALL SELECT 'Personal Social', 3, 'Geografía y regiones del Perú', 'Costa, sierra y selva'
    UNION ALL SELECT 'Personal Social', 4, 'Ciudadanía y participación', 'Organización de la comunidad'
    UNION ALL SELECT 'Inglés', 1, 'Greetings and family', 'Saludos, presentaciones y la familia'
    UNION ALL SELECT 'Inglés', 2, 'My school and daily routine', 'Objetos del aula y rutina diaria'
    UNION ALL SELECT 'Inglés', 3, 'Food and places', 'Comida, lugares de la ciudad'
    UNION ALL SELECT 'Inglés', 4, 'Hobbies and the weather', 'Pasatiempos y el clima'
    UNION ALL SELECT 'Arte y Cultura', 1, 'Expresión con el color', 'Colores primarios, secundarios y mezclas'
    UNION ALL SELECT 'Arte y Cultura', 2, 'Música y ritmo', 'Ritmos del Perú e instrumentos'
    UNION ALL SELECT 'Arte y Cultura', 3, 'Arte del Perú virreinal', 'Pintura y arquitectura colonial'
    UNION ALL SELECT 'Arte y Cultura', 4, 'Teatro y danza', 'Expresión corporal y dramatización'
    UNION ALL SELECT 'Educación Física', 1, 'Habilidades motrices básicas', 'Correr, saltar, lanzar y atrapar'
    UNION ALL SELECT 'Educación Física', 2, 'Juegos cooperativos', 'Trabajo en equipo y reglas de juego'
    UNION ALL SELECT 'Educación Física', 3, 'Atletismo y resistencia', 'Carreras y capacidad aeróbica'
    UNION ALL SELECT 'Educación Física', 4, 'Higiene y vida saludable', 'Alimentación, descanso y postura'
    UNION ALL SELECT 'Educación Religiosa', 1, 'Dios nos ama', 'La creación y el cuidado de la vida'
    UNION ALL SELECT 'Educación Religiosa', 2, 'Valores del Evangelio', 'Amor, perdón y solidaridad'
    UNION ALL SELECT 'Educación Religiosa', 3, 'La vida de Jesús', 'Nacimiento, enseñanzas y milagros'
    UNION ALL SELECT 'Educación Religiosa', 4, 'Comunidad y servicio', 'La Iglesia y el servicio al prójimo'
) x ON x.curso = c.nombre;

-- ----------------------------------------------------------------------------
-- 11. Sesiones de clase: 12 semanas x 2 sesiones por curso
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO sesion_clase (anio, curso_id, semana, numero, titulo, unidad_id)
SELECT @anio, c.id, w.n, k.n, CONCAT(u.titulo, ' - sesión ', (w.n - 1) * 2 + k.n), u.id
FROM curso c
CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
            UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11
            UNION ALL SELECT 12) w
CROSS JOIN (SELECT 1 n UNION ALL SELECT 2) k
JOIN unidad_aprendizaje u ON u.anio = @anio AND u.curso_id = c.id AND u.numero = IF(w.n <= 9, 1, 2);

-- ----------------------------------------------------------------------------
-- 12. Tareas (2 por bimestre y curso en cada seccion), con notas en los bimestres 1 a 3
-- ----------------------------------------------------------------------------
INSERT INTO tarea (anio, seccion_id, curso_id, bimestre, unidad_id, titulo, descripcion, fecha_entrega, peso, creado_por)
SELECT @anio, ad.seccion_id, ad.curso_id, b.n, u.id,
       CONCAT(ELT(t.n, 'Práctica calificada', 'Trabajo aplicativo'), ' del bimestre ', b.n, ' (', c.nombre, ')'),
       'Actividad de ejemplo creada con los datos de demostración.',
       DATE_ADD(p.fecha_inicio, INTERVAL 14 * t.n DAY), ELT(t.n, 2, 3), ad.usuario_id
FROM asignacion_docente ad
JOIN tmp_prof pr ON pr.usuario_id = ad.usuario_id AND pr.curso_id = ad.curso_id
JOIN tmp_sec sc ON sc.seccion_id = ad.seccion_id
JOIN curso c ON c.id = ad.curso_id
CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4) b
CROSS JOIN (SELECT 1 n UNION ALL SELECT 2) t
JOIN periodo p ON p.anio = @anio AND p.numero = b.n
LEFT JOIN unidad_aprendizaje u ON u.anio = @anio AND u.curso_id = ad.curso_id AND u.numero = b.n
WHERE ad.anio = @anio
  AND NOT EXISTS (SELECT 1 FROM tarea x WHERE x.anio = @anio AND x.seccion_id = ad.seccion_id AND x.curso_id = ad.curso_id
                  AND x.bimestre = b.n AND x.peso = ELT(t.n, 2, 3));

INSERT IGNORE INTO tarea_nota (tarea_id, matricula_id, valor, comentario)
SELECT t.id, m.id,
       LEAST(20, GREATEST(6, 9 + MOD(m.id * 7, 10) + MOD(t.id * 3 + m.id, 5) - 2)),
       IF(MOD(m.id + t.id, 11) = 0, 'Buen trabajo, sigue así', NULL)
FROM tarea t
JOIN matricula m ON m.seccion_id = t.seccion_id AND m.anio = t.anio AND m.estado <> 'ANULADA'
WHERE t.anio = @anio AND t.bimestre <= 3 AND t.creado_por IN (SELECT usuario_id FROM tmp_prof);

-- Cierre de notas: el promedio ponderado de las tareas pasa a la nota oficial del bimestre
INSERT INTO nota (matricula_id, curso_id, bimestre, valor)
SELECT tn.matricula_id, t.curso_id, t.bimestre, ROUND(SUM(tn.valor * t.peso) / SUM(t.peso))
FROM tarea_nota tn
JOIN tarea t ON t.id = tn.tarea_id
WHERE t.anio = @anio AND t.bimestre <= 3 AND t.creado_por IN (SELECT usuario_id FROM tmp_prof)
GROUP BY tn.matricula_id, t.curso_id, t.bimestre
ON DUPLICATE KEY UPDATE valor = VALUES(valor);

-- ----------------------------------------------------------------------------
-- 13. Tramites (14) con su historial
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO tramite (codigo, tipo, estudiante_id, solicitante, detalle, estado, costo, pagado, fecha_pago,
                            fecha_solicitud, fecha_limite, fecha_entrega, creado_por)
SELECT CONCAT('TR-', @anio, '-', LPAD(x.n, 4, '0')), x.tipo,
       e.id, e.apoderado,
       x.detalle, x.estado, tt.costo, x.pagado,
       IF(x.pagado, DATE_SUB(CURDATE(), INTERVAL GREATEST(x.atras - 1, 0) DAY), NULL),
       DATE_SUB(NOW(), INTERVAL x.atras DAY),
       DATE_ADD(CURDATE(), INTERVAL tt.dias_atencion - x.atras DAY),
       IF(x.estado = 'ENTREGADO', DATE_SUB(NOW(), INTERVAL GREATEST(x.atras - 2, 0) DAY), NULL),
       @uid_sec
FROM (
    SELECT 1 AS n, 'CONSTANCIA_ESTUDIOS' AS tipo, NULL AS detalle, 'ENTREGADO' AS estado, 1 AS pagado, 12 AS atras
    UNION ALL SELECT 2,  'CONSTANCIA_ESTUDIOS', NULL, 'ENTREGADO', 1, 9
    UNION ALL SELECT 3,  'CERTIFICADO', 'Postulación a otra institución', 'LISTO', 0, 4
    UNION ALL SELECT 4,  'CERTIFICADO', NULL, 'EN_PROCESO', 0, 2
    UNION ALL SELECT 5,  'CONDUCTA', 'A', 'ENTREGADO', 1, 7
    UNION ALL SELECT 6,  'CONDUCTA', 'B', 'LISTO', 1, 3
    UNION ALL SELECT 7,  'TERCIO', NULL, 'EN_PROCESO', 0, 6
    UNION ALL SELECT 8,  'TERCIO', NULL, 'RECHAZADO', 0, 10
    UNION ALL SELECT 9,  'TRASLADO', 'I.E. Santa Rosa de Lima', 'ENTREGADO', 0, 15
    UNION ALL SELECT 10, 'TRASLADO', 'Colegio Nacional Túpac Amaru', 'SOLICITADO', 0, 1
    UNION ALL SELECT 11, 'MATRICULA', 'Ratificación para el siguiente año', 'SOLICITADO', 0, 0
    UNION ALL SELECT 12, 'MATRICULA', 'Matrícula en el grado siguiente', 'EN_PROCESO', 0, 3
    UNION ALL SELECT 13, 'CONSTANCIA_ESTUDIOS', NULL, 'SOLICITADO', 0, 5
    UNION ALL SELECT 14, 'CONSTANCIA_ESTUDIOS', NULL, 'LISTO', 1, 1
) x
JOIN tramite_tipo tt ON tt.codigo = x.tipo
JOIN estudiante e ON e.dni = CAST(72000000 + (x.n - 1) * 12 + 3 AS CHAR);   -- el 3.er estudiante de las secciones 1 a 14

INSERT INTO tramite_historial (tramite_id, estado, comentario, usuario_id, fecha)
SELECT t.id, s.estado, s.comentario, @uid_sec, DATE_ADD(t.fecha_solicitud, INTERVAL s.paso HOUR)
FROM tramite t
JOIN (SELECT 1 AS paso, 'SOLICITADO' AS estado, 'Trámite registrado.' AS comentario
      UNION ALL SELECT 2, 'EN_PROCESO', 'Se inició la atención.'
      UNION ALL SELECT 3, 'LISTO', 'Documento listo para entregar.'
      UNION ALL SELECT 4, 'ENTREGADO', 'Documento entregado.') s
  ON s.paso <= FIELD(t.estado, 'SOLICITADO', 'EN_PROCESO', 'LISTO', 'ENTREGADO')
WHERE t.creado_por = @uid_sec AND t.estado <> 'RECHAZADO'
  AND NOT EXISTS (SELECT 1 FROM tramite_historial h WHERE h.tramite_id = t.id);

INSERT INTO tramite_historial (tramite_id, estado, comentario, usuario_id, fecha)
SELECT t.id, s.estado, s.comentario, @uid_sec, DATE_ADD(t.fecha_solicitud, INTERVAL s.paso HOUR)
FROM tramite t
JOIN (SELECT 1 AS paso, 'SOLICITADO' AS estado, 'Trámite registrado.' AS comentario
      UNION ALL SELECT 2, 'EN_PROCESO', 'Se inició la atención.'
      UNION ALL SELECT 3, 'RECHAZADO', 'El estudiante no pertenece al tercio superior de su grado.') s
WHERE t.creado_por = @uid_sec AND t.estado = 'RECHAZADO'
  AND NOT EXISTS (SELECT 1 FROM tramite_historial h WHERE h.tramite_id = t.id);

-- ----------------------------------------------------------------------------
-- 14. Datos de ejemplo de la institucion (Configuracion > Institucion)
--     INSERT IGNORE: no pisa lo que ya hayas escrito.
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO configuracion (clave, valor) VALUES
('ie.codigo_modular', '0654321'),
('ie.nivel',          'Educación Básica Regular - Primaria y Secundaria'),
('ie.ugel',           'UGEL 06 - Ate'),
('ie.resolucion',     'R.D. N° 1220-1985-ED'),
('ie.direccion',      'Av. Los Educadores 1220, La Molina'),
('ie.ciudad',         'Lima'),
('ie.telefono',       '(01) 555-1220'),
('ie.correo',         'informes@suntur.edu.pe'),
('ie.director',       'Mg. Ricardo Alva Benavides'),
('ie.lema',           'Formando personas con valores');

COMMIT;

DROP TEMPORARY TABLE tmp_sec;
DROP TEMPORARY TABLE tmp_prof;

-- ----------------------------------------------------------------------------
-- Resumen de lo cargado
-- ----------------------------------------------------------------------------
SELECT 'Usuarios' AS tabla, COUNT(*) AS filas FROM usuario
UNION ALL SELECT 'Estudiantes', COUNT(*) FROM estudiante
UNION ALL SELECT 'Matrículas del año', COUNT(*) FROM matricula WHERE anio = @anio
UNION ALL SELECT 'Notas', COUNT(*) FROM nota
UNION ALL SELECT 'Asistencias', COUNT(*) FROM asistencia
UNION ALL SELECT 'Actividades', COUNT(*) FROM actividad
UNION ALL SELECT 'Pagos', COUNT(*) FROM pago
UNION ALL SELECT 'Asignaciones docentes', COUNT(*) FROM asignacion_docente
UNION ALL SELECT 'Franjas de horario', COUNT(*) FROM asignacion_horario
UNION ALL SELECT 'Unidades de aprendizaje', COUNT(*) FROM unidad_aprendizaje
UNION ALL SELECT 'Sesiones de clase', COUNT(*) FROM sesion_clase
UNION ALL SELECT 'Tareas', COUNT(*) FROM tarea
UNION ALL SELECT 'Notas de tareas', COUNT(*) FROM tarea_nota
UNION ALL SELECT 'Trámites', COUNT(*) FROM tramite;

SELECT estado, COUNT(*) AS matriculas FROM matricula WHERE anio = @anio GROUP BY estado;
