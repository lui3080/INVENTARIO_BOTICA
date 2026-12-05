-- ============================================================
-- BASE DE DATOS: SISTEMA DE BOTICA (INVENTARIO / VENCIDOS)
-- Motor: MySQL 8.x
-- ------------------------------------------------------------
-- Este script crea la base de datos, las tablas y carga datos
-- de demostración. Listo para ejecutar en MySQL Workbench,
-- phpMyAdmin o por consola.
-- ============================================================

DROP DATABASE IF EXISTS botica_db;
CREATE DATABASE botica_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE botica_db;

-- ------------------------------------------------------------
-- Tabla: medicamentos
-- Catálogo principal de medicamentos de la botica.
-- ------------------------------------------------------------
CREATE TABLE medicamentos (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    codigo            VARCHAR(12)  NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    laboratorio       VARCHAR(100) NOT NULL,
    tipo              VARCHAR(50)  NOT NULL,
    precio            DOUBLE       NOT NULL,
    stock             INT          NOT NULL,
    fecha_vencimiento DATE         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_medicamento_codigo UNIQUE (codigo),
    CONSTRAINT chk_medicamento_precio CHECK (precio > 0),
    CONSTRAINT chk_medicamento_stock  CHECK (stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: medicamentos_vencidos
-- Registro de bajas de medicamentos vencidos (descuento de stock).
-- ------------------------------------------------------------
CREATE TABLE medicamentos_vencidos (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    medicamento_id  BIGINT       NOT NULL,
    cantidad        INT          NOT NULL,
    fecha_baja      DATETIME     NOT NULL,
    motivo          VARCHAR(150) NOT NULL,
    responsable     VARCHAR(120) NOT NULL,
    observacion     VARCHAR(250) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_vencido_medicamento
        FOREIGN KEY (medicamento_id) REFERENCES medicamentos (id),
    CONSTRAINT chk_vencido_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Índices para búsquedas frecuentes
CREATE INDEX idx_medicamentos_fecha_vencimiento ON medicamentos (fecha_vencimiento);
CREATE INDEX idx_medicamentos_nombre            ON medicamentos (nombre);
CREATE INDEX idx_vencidos_fecha_baja            ON medicamentos_vencidos (fecha_baja);
CREATE INDEX idx_vencidos_medicamento           ON medicamentos_vencidos (medicamento_id);

-- ------------------------------------------------------------
-- Datos de demostración
-- Las fechas se calculan respecto de CURDATE() para que el
-- sistema siempre muestre medicamentos vencidos, por vencer y vigentes.
-- ------------------------------------------------------------
INSERT INTO medicamentos (codigo, nombre, laboratorio, tipo, precio, stock, fecha_vencimiento) VALUES
    ('MED-001', 'Paracetamol 500 mg',      'Laboratorios Bagó', 'Tableta',   0.80, 120, DATE_ADD(CURDATE(), INTERVAL 365 DAY)),
    ('MED-002', 'Ibuprofeno 400 mg',       'Genfar',            'Tableta',   1.20,   8, DATE_ADD(CURDATE(), INTERVAL 20 DAY)),
    ('MED-003', 'Amoxicilina 500 mg',      'Portugal',          'Cápsula',   2.50,  45, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
    ('MED-004', 'Loratadina 10 mg',        'Medifarma',         'Tableta',   0.90,  60, DATE_ADD(CURDATE(), INTERVAL 240 DAY)),
    ('MED-005', 'Jarabe para la tos',      'Farmindustria',     'Jarabe',   12.50,  10, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
    ('MED-006', 'Suero oral',              'Hersil',            'Sobre',     3.20,  80, DATE_ADD(CURDATE(), INTERVAL 300 DAY)),
    ('MED-007', 'Diclofenaco gel',         'Bayer',             'Gel',      15.90,   6, DATE_ADD(CURDATE(), INTERVAL 90 DAY)),
    ('MED-008', 'Omeprazol 20 mg',         'Sanofi',            'Cápsula',   1.10, 100, DATE_SUB(CURDATE(), INTERVAL 25 DAY)),
    ('MED-009', 'Alcohol medicinal 70%',   'Portugal',          'Solución',  7.50,  25, DATE_ADD(CURDATE(), INTERVAL 500 DAY)),
    ('MED-010', 'Vitamina C 500 mg',       'Mega We Care',      'Tableta',   1.50,  40, DATE_ADD(CURDATE(), INTERVAL 15 DAY));

-- Baja inicial de ejemplo: 5 unidades del jarabe vencido.
INSERT INTO medicamentos_vencidos (medicamento_id, cantidad, fecha_baja, motivo, responsable, observacion)
SELECT
    m.id,
    5,
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    'Producto vencido en estante',
    'Q.F. María López',
    'Se destruyó según protocolo interno de la botica'
FROM medicamentos m
WHERE m.codigo = 'MED-005';

-- ------------------------------------------------------------
-- Consulta rápida de verificación
-- ------------------------------------------------------------
-- SELECT * FROM medicamentos;
-- SELECT * FROM medicamentos_vencidos;
