-- Verificacion de solo lectura del esquema de asistencia.
-- Ejecute este script en el entorno local o de pruebas, nunca contra
-- produccion sin autorizacion. No modifica datos.

USE `pitalla-itson`;

SELECT VERSION() AS version_mysql;

SHOW CREATE TABLE asistencias;
SHOW CREATE TABLE alumnos_clases;
SHOW CREATE TABLE clases;

SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE,
       COLUMN_DEFAULT, EXTRA
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('asistencias', 'alumnos_clases', 'clases')
ORDER BY TABLE_NAME, ORDINAL_POSITION;

SELECT INDEX_NAME, NON_UNIQUE, SEQ_IN_INDEX, COLUMN_NAME
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'asistencias'
ORDER BY INDEX_NAME, SEQ_IN_INDEX;

-- Debe devolver cero filas antes de crear una restriccion UNIQUE.
SELECT clase_id, alumno_id, fecha, COUNT(*) AS repeticiones
FROM asistencias
GROUP BY clase_id, alumno_id, fecha
HAVING COUNT(*) > 1;

-- Restricciones CHECK (si el servidor MySQL las soporta).
SELECT tc.CONSTRAINT_NAME, tc.CONSTRAINT_TYPE, cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
LEFT JOIN information_schema.CHECK_CONSTRAINTS cc
  ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA
 AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME
WHERE tc.TABLE_SCHEMA = DATABASE()
  AND tc.TABLE_NAME = 'asistencias'
  AND tc.CONSTRAINT_TYPE = 'CHECK';
