-- Mejora opcional: impide duplicados de asistencia por clase, alumno y fecha.
--
-- ADVERTENCIA:
--   * No ejecutar en produccion sin respaldo y autorizacion.
--   * Ejecutar primero database/verificar_esquema_asistencias.sql.
--   * La consulta de duplicados debe devolver cero filas.
--   * Esta aplicacion nunca ejecuta este script automaticamente.
--
-- Si la tabla ya tiene una restriccion equivalente, no la duplique.

ALTER TABLE asistencias
    ADD CONSTRAINT uk_asistencias_clase_alumno_fecha
    UNIQUE (clase_id, alumno_id, fecha);

-- Reversa manual, solo si fuera necesario:
-- ALTER TABLE asistencias DROP INDEX uk_asistencias_clase_alumno_fecha;
