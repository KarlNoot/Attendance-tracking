-- Diagnostico y generador de migracion para asistencias.estatus.
--
-- No modifica el esquema ni los datos. Inspecciona el tipo, valores ENUM,
-- nulabilidad, DEFAULT y restricciones CHECK. Si estatus es ENUM y no incluye
-- un valor convencional de presencia, genera como texto un ALTER TABLE para
-- agregar 'Presente' y 'Justificada' cuando falten, conservando el tipo ENUM, nulabilidad, DEFAULT,
-- charset/collation y comentario de columna. Revise el SQL generado antes de
-- ejecutarlo en una copia local respaldada; NUNCA se ejecuta automaticamente.
--
-- Si estatus es VARCHAR/CHAR sin CHECK, no se requiere ALTER: configure
-- asistencias.estatusEntrada con un valor de texto valido para el dominio de
-- la aplicacion. Si hay un CHECK que limita los valores, adapte esa restriccion
-- manualmente usando su definicion real.

USE `pitalla-itson`;

SELECT COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT,
       CHARACTER_MAXIMUM_LENGTH, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'asistencias'
  AND COLUMN_NAME IN ('estatus', 'motivo_justificacion');

SELECT tc.CONSTRAINT_NAME, cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
JOIN information_schema.CHECK_CONSTRAINTS cc
  ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA
 AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME
WHERE tc.TABLE_SCHEMA = DATABASE()
  AND tc.TABLE_NAME = 'asistencias'
  AND tc.CONSTRAINT_TYPE = 'CHECK';

-- Genera el ALTER para ENUM sin ejecutar la modificacion.
SELECT CASE
    WHEN LOWER(COLUMN_TYPE) LIKE 'enum(%'
     AND (LOWER(COLUMN_TYPE) NOT LIKE '%presente%'
          OR LOWER(COLUMN_TYPE) NOT LIKE '%justificada%')
    THEN CONCAT(
        'ALTER TABLE `asistencias` MODIFY COLUMN `estatus` ',
        LEFT(COLUMN_TYPE, CHAR_LENGTH(COLUMN_TYPE) - 1),
        CASE WHEN LOWER(COLUMN_TYPE) LIKE '%presente%' THEN ''
             ELSE ',''Presente''' END,
        CASE WHEN LOWER(COLUMN_TYPE) LIKE '%justificada%' THEN ''
             ELSE ',''Justificada''' END,
        ')',
        CASE WHEN CHARACTER_SET_NAME IS NOT NULL
            THEN CONCAT(' CHARACTER SET ', CHARACTER_SET_NAME) ELSE '' END,
        CASE WHEN COLLATION_NAME IS NOT NULL
            THEN CONCAT(' COLLATE ', COLLATION_NAME) ELSE '' END,
        CASE WHEN IS_NULLABLE = 'YES' THEN ' NULL' ELSE ' NOT NULL' END,
        CASE
            WHEN COLUMN_DEFAULT IS NOT NULL
                THEN CONCAT(' DEFAULT ', QUOTE(COLUMN_DEFAULT))
            WHEN IS_NULLABLE = 'YES' THEN ' DEFAULT NULL'
            ELSE ''
        END,
        CASE WHEN COLUMN_COMMENT IS NOT NULL AND COLUMN_COMMENT <> ''
            THEN CONCAT(' COMMENT ', QUOTE(COLUMN_COMMENT)) ELSE '' END,
        ';'
    )
    ELSE 'No se genero ALTER: revisar dominio VARCHAR/CHECK u otro tipo de columna.'
END AS sql_migracion_generado
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'asistencias'
  AND COLUMN_NAME = 'estatus';
