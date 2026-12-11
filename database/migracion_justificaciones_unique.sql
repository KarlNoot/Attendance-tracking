-- Migracion opcional y separada para instalaciones donde justificaciones
-- ya existe. NO se ejecuta automaticamente desde la aplicacion.
--
-- 1) Respaldar la base.
-- 2) Ejecutar primero la consulta siguiente y confirmar que no devuelve filas.
-- 3) Resolver manualmente cualquier duplicado existente, sin borrar datos
--    historicos automaticamente.
-- 4) Solo entonces ejecutar el ALTER TABLE del final.

USE `pitalla-itson`;

SELECT alumno_id, clase_id, fecha_falta, COUNT(*) AS repeticiones
FROM justificaciones
GROUP BY alumno_id, clase_id, fecha_falta
HAVING COUNT(*) > 1;

-- Ejecutar solo si la consulta anterior devuelve cero filas y el indice no existe:
ALTER TABLE justificaciones
    ADD CONSTRAINT uk_justificaciones_alumno_clase_fecha
    UNIQUE (alumno_id, clase_id, fecha_falta);

-- Reversa manual, unicamente con autorizacion:
-- ALTER TABLE justificaciones DROP INDEX uk_justificaciones_alumno_clase_fecha;
