-- ============================================================================
-- Suntur ERP - Quita los alumnos cargados por carga-alumnos-demo.sql
-- Borra solo los estudiantes con DNI 72000001 a 72999999 y todo lo que dependa de ellos
-- (pagos, asistencias, notas y matrículas). No toca el resto de la base.
-- Haz un respaldo antes de ejecutarlo.
-- ============================================================================

SET NAMES utf8mb4;
USE suntur_db;

START TRANSACTION;

DELETE FROM pago WHERE matricula_id IN (
    SELECT m.id FROM matricula m JOIN estudiante e ON e.id = m.estudiante_id
    WHERE e.dni BETWEEN '72000001' AND '72999999');

DELETE FROM asistencia WHERE matricula_id IN (
    SELECT m.id FROM matricula m JOIN estudiante e ON e.id = m.estudiante_id
    WHERE e.dni BETWEEN '72000001' AND '72999999');

DELETE FROM nota WHERE matricula_id IN (
    SELECT m.id FROM matricula m JOIN estudiante e ON e.id = m.estudiante_id
    WHERE e.dni BETWEEN '72000001' AND '72999999');

DELETE FROM matricula WHERE estudiante_id IN (
    SELECT e.id FROM estudiante e WHERE e.dni BETWEEN '72000001' AND '72999999');

DELETE FROM estudiante WHERE dni BETWEEN '72000001' AND '72999999';

COMMIT;

SELECT COUNT(*) AS estudiantes_restantes FROM estudiante;
