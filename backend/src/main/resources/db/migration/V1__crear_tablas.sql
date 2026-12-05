-- ============================================================
-- V1: CREACION DEL ESQUEMA DE LA BOTICA
-- Motor: MySQL
-- ============================================================

CREATE TABLE IF NOT EXISTS medicamentos (
    id                BIGINT NOT NULL AUTO_INCREMENT,
    codigo            VARCHAR(12) NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    laboratorio       VARCHAR(100) NOT NULL,
    tipo              VARCHAR(50) NOT NULL,
    precio            DOUBLE NOT NULL,
    stock             INT NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_medicamento_codigo UNIQUE (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS medicamentos_vencidos (
    id              BIGINT NOT NULL AUTO_INCREMENT,
    medicamento_id  BIGINT NOT NULL,
    cantidad        INT NOT NULL,
    fecha_baja      DATETIME NOT NULL,
    motivo          VARCHAR(150) NOT NULL,
    responsable     VARCHAR(120) NOT NULL,
    observacion     VARCHAR(250),
    PRIMARY KEY (id),
    CONSTRAINT fk_vencido_medicamento
        FOREIGN KEY (medicamento_id) REFERENCES medicamentos (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_medicamentos_fecha_vencimiento
    ON medicamentos (fecha_vencimiento);

CREATE INDEX idx_medicamentos_nombre
    ON medicamentos (nombre);

CREATE INDEX idx_vencidos_fecha_baja
    ON medicamentos_vencidos (fecha_baja);

CREATE INDEX idx_vencidos_medicamento
    ON medicamentos_vencidos (medicamento_id);
