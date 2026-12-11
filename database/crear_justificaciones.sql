USE `pitalla-itson`;

CREATE TABLE IF NOT EXISTS justificaciones (
    id INT NOT NULL AUTO_INCREMENT,
    alumno_id INT NOT NULL,
    clase_id INT NOT NULL,
    fecha_falta DATE NOT NULL,
    motivo TEXT NOT NULL,
    estado ENUM('Pendiente', 'Aprobada', 'Rechazada')
        NOT NULL DEFAULT 'Pendiente',
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_justificaciones_alumno_clase_fecha (alumno_id, clase_id, fecha_falta),
    INDEX idx_justificaciones_alumno (alumno_id),
    INDEX idx_justificaciones_clase (clase_id),
    INDEX idx_justificaciones_estado (estado),
    INDEX idx_justificaciones_fecha (fecha_falta)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
