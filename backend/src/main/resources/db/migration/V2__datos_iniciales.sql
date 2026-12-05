-- ============================================================
-- V2: DATOS DE DEMOSTRACION
-- Las fechas se calculan respecto de CURDATE() para que el
-- sistema siempre tenga medicamentos vencidos, por vencer y vigentes.
-- ============================================================

INSERT IGNORE INTO medicamentos (codigo, nombre, laboratorio, tipo, precio, stock, fecha_vencimiento)
VALUES
    ('MED-001', 'Paracetamol 500 mg', 'Laboratorios Bagó', 'Tableta', 0.80, 120, DATE_ADD(CURDATE(), INTERVAL 365 DAY)),
    ('MED-002', 'Ibuprofeno 400 mg', 'Genfar', 'Tableta', 1.20, 8, DATE_ADD(CURDATE(), INTERVAL 20 DAY)),
    ('MED-003', 'Amoxicilina 500 mg', 'Portugal', 'Cápsula', 2.50, 45, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
    ('MED-004', 'Loratadina 10 mg', 'Medifarma', 'Tableta', 0.90, 60, DATE_ADD(CURDATE(), INTERVAL 240 DAY)),
    ('MED-005', 'Jarabe para la tos', 'Farmindustria', 'Jarabe', 12.50, 10, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
    ('MED-006', 'Suero oral', 'Hersil', 'Sobre', 3.20, 80, DATE_ADD(CURDATE(), INTERVAL 300 DAY)),
    ('MED-007', 'Diclofenaco gel', 'Bayer', 'Gel', 15.90, 6, DATE_ADD(CURDATE(), INTERVAL 90 DAY)),
    ('MED-008', 'Omeprazol 20 mg', 'Sanofi', 'Cápsula', 1.10, 100, DATE_SUB(CURDATE(), INTERVAL 25 DAY)),
    ('MED-009', 'Alcohol medicinal 70%', 'Portugal', 'Solución', 7.50, 25, DATE_ADD(CURDATE(), INTERVAL 500 DAY)),
    ('MED-010', 'Vitamina C 500 mg', 'Mega We Care', 'Tableta', 1.50, 40, DATE_ADD(CURDATE(), INTERVAL 15 DAY));

-- Baja inicial de ejemplo: 5 unidades del jarabe vencido.
INSERT INTO medicamentos_vencidos
    (medicamento_id, cantidad, fecha_baja, motivo, responsable, observacion)
SELECT
    m.id,
    5,
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    'Producto vencido en estante',
    'Q.F. María López',
    'Se destruyó según protocolo interno de la botica'
FROM medicamentos m
WHERE m.codigo = 'MED-005';
