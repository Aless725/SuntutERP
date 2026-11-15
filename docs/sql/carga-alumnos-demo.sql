-- ============================================================================
-- Suntur ERP - Carga de alumnos de ejemplo (año lectivo 2026)
-- Compatible con MariaDB 10.4 (XAMPP) y MySQL 8.
--
-- QUÉ HACE
--   Agrega unos 200 estudiantes ficticios repartidos en las 21 secciones (8 a 12 por sección)
--   con su matrícula 2026, expediente, notas (bimestres 1 a 3), asistencia y pagos.
--   NO modifica ni borra los datos existentes.
--
-- CÓMO USARLO (phpMyAdmin)
--   1. Haz un respaldo: base suntur_db > Exportar.
--   2. Con la base suntur_db seleccionada: pestaña Importar > elige este archivo
--      (codificación utf-8) > Continuar.  También sirve pegarlo en la pestaña SQL.
--
-- DATOS GENERADOS
--   * DNI 72000001 a 72000252 (rango reservado; el script se puede ejecutar de nuevo sin duplicar).
--   * Estados de matrícula: ~82 % Activa, ~10 % En revisión, ~6 % Observada, ~2 % Anulada.
--   * Activa = expediente completo. En revisión / Observada = falta algún documento.
--   * Notas con algunos desaprobados, asistencia de lunes a viernes (5-oct a 13-nov y hoy)
--     y pagos de las actividades 1 (paseo, solo primaria), 2 (aniversario) y 3 (robótica, ~25 %).
--
-- PARA QUITARLO: ejecuta docs/sql/quitar-alumnos-demo.sql
-- ============================================================================

SET NAMES utf8mb4;
USE suntur_db;

START TRANSACTION;

-- ----------------------------------------------------------------------------
-- 1. Estudiantes (idx = posición global: 12 plazas por sección, se usan 8 a 12)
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
    -- Edad según el grado: Primaria 1° = 6 años ... Secundaria 1° = 12 años
    MAKEDATE(2026 - IF(t.nivel = 'Primaria', 5 + t.grado, 11 + t.grado), 1 + MOD(t.idx * 37, 360)),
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
-- 2. Matrículas 2026 con expediente (una por estudiante; no duplica si ya existe)
-- ----------------------------------------------------------------------------
INSERT INTO matricula (estudiante_id, seccion_id, anio, fecha, estado, doc_dni, doc_partida, doc_certificado, observacion)
SELECT y.id,
       FLOOR((y.idx - 1) / 12) + 1,
       2026,
       DATE_ADD('2026-01-12', INTERVAL MOD(y.idx * 13, 50) DAY),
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
WHERE NOT EXISTS (SELECT 1 FROM matricula m WHERE m.estudiante_id = y.id AND m.anio = 2026);

-- ----------------------------------------------------------------------------
-- 3. Notas: 8 cursos x bimestres 1 a 3 (las matrículas anuladas no tienen notas)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO nota (matricula_id, curso_id, bimestre, valor)
SELECT t.mid, t.cid, t.b, LEAST(20, GREATEST(6, t.base + FLOOR(RAND() * 7) - 3))
FROM (
    SELECT m.id AS mid, c.id AS cid, b.n AS b, 9 + MOD(m.id * 7, 10) AS base
    FROM matricula m
    JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
    CROSS JOIN curso c
    CROSS JOIN (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3) b
    WHERE m.anio = 2026 AND m.estado <> 'ANULADA'
) t;

-- ----------------------------------------------------------------------------
-- 4. Asistencia: días hábiles del 5-oct al 13-nov de 2026 y la fecha de hoy
-- ----------------------------------------------------------------------------
CREATE TEMPORARY TABLE tmp_fechas (d DATE PRIMARY KEY);

INSERT INTO tmp_fechas
SELECT f.d
FROM (
    SELECT DATE_ADD('2026-10-05', INTERVAL (a.n + b.n * 10) DAY) AS d
    FROM (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
          UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
    CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4) b
) f
WHERE f.d <= '2026-11-13' AND WEEKDAY(f.d) < 5;

INSERT IGNORE INTO tmp_fechas VALUES (CURDATE());

INSERT IGNORE INTO asistencia (matricula_id, fecha, estado)
SELECT t.mid, t.d, CASE WHEN t.r < 0.86 THEN 'P' WHEN t.r < 0.94 THEN 'T' ELSE 'F' END
FROM (
    SELECT m.id AS mid, f.d, RAND() AS r
    FROM matricula m
    JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
    CROSS JOIN tmp_fechas f
    WHERE m.anio = 2026 AND m.estado <> 'ANULADA'
) t;

DROP TEMPORARY TABLE tmp_fechas;

-- ----------------------------------------------------------------------------
-- 5. Pagos: actividad 1 (solo Primaria), 2 (todos) y 3 (~25 %); ~60 % ya pagados
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO pago (matricula_id, actividad_id, monto, fecha_pago, estado)
SELECT t.mid, t.aid, t.monto,
       IF(t.pagado, DATE_ADD('2026-10-15', INTERVAL MOD(t.mid * 3, 28) DAY), NULL),
       IF(t.pagado, 'PAGADO', 'PENDIENTE')
FROM (
    SELECT m.id AS mid, a.id AS aid, a.monto, (MOD(m.id * 7 + a.id * 13, 100) < 60) AS pagado
    FROM matricula m
    JOIN estudiante e ON e.id = m.estudiante_id AND e.dni BETWEEN '72000001' AND '72999999'
    JOIN seccion s ON s.id = m.seccion_id
    JOIN actividad a ON (a.id = 2) OR (a.id = 3 AND MOD(m.id, 4) = 0) OR (a.id = 1 AND s.nivel = 'Primaria')
    WHERE m.anio = 2026 AND m.estado <> 'ANULADA'
) t;

COMMIT;

-- ----------------------------------------------------------------------------
-- Resumen de lo cargado
-- ----------------------------------------------------------------------------
SELECT 'Estudiantes' AS tabla, COUNT(*) AS filas FROM estudiante
UNION ALL SELECT 'Matrículas 2026', COUNT(*) FROM matricula WHERE anio = 2026
UNION ALL SELECT 'Notas', COUNT(*) FROM nota
UNION ALL SELECT 'Asistencias', COUNT(*) FROM asistencia
UNION ALL SELECT 'Pagos', COUNT(*) FROM pago;

SELECT estado, COUNT(*) AS matriculas FROM matricula WHERE anio = 2026 GROUP BY estado;
