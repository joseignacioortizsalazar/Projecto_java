-- Datos de prueba de CrediYa (los mismos de data/*.txt).
-- Ejecutar DESPUÉS de crediya_db.sql y con las tablas vacías.
USE crediya_db;

INSERT INTO empleados (id, nombre, documento, rol, correo, salario) VALUES
  (1, 'Laura Gómez', '1020304050', 'ASESOR', 'laura.gomez@crediya.com', 3200000),
  (2, 'Carlos Pérez', '1098765432', 'ANALISTA', 'carlos.perez@crediya.com', 4100000),
  (3, 'Andrea Ruiz', '52123456', 'COBRADOR', 'andrea.ruiz@crediya.com', 2600000);

INSERT INTO clientes (id, nombre, documento, correo, telefono) VALUES
  (1, 'Juan Martínez', '1001234567', 'juan.martinez@gmail.com', '3001234567'),
  (2, 'María Rodríguez', '1007654321', 'maria.rod@hotmail.com', '3109876543'),
  (3, 'Pedro Sánchez', '80123456', 'pedro.sanchez@yahoo.com', '3205551234'),
  (4, 'Sofía Herrera', '1012345678', 'sofia.herrera@gmail.com', '3157778899'),
  (5, 'Diego Castro', '79876543', 'diego.castro@outlook.com', '3014445566');

INSERT INTO prestamos (id, cliente_id, empleado_id, monto, interes, cuotas, fecha_inicio, monto_total, valor_cuota, saldo_pendiente, estado) VALUES
  (1, 1, 1, 1000000.00, 2.00, 12, '2026-01-15', 1240000.00, 103333.33, 620000.02, 'PENDIENTE'),
  (2, 2, 2, 500000.00, 1.50, 6, '2025-03-01', 545000.00, 90833.33, 363333.34, 'PENDIENTE'),
  (3, 3, 1, 2000000.00, 1.80, 24, '2026-10-01', 2864000.00, 119333.33, 2625333.34, 'PENDIENTE'),
  (4, 4, 3, 300000.00, 2.00, 3, '2026-06-01', 318000.00, 106000.00, 0.00, 'PAGADO'),
  (5, 1, 2, 800000.00, 2.50, 10, '2026-11-20', 1000000.00, 100000.00, 1000000.00, 'PENDIENTE');

INSERT INTO pagos (id, prestamo_id, fecha_pago, monto) VALUES
  (1, 1, '2026-02-15', 103333.33),
  (2, 1, '2026-03-15', 103333.33),
  (3, 1, '2026-04-15', 103333.33),
  (4, 1, '2026-05-15', 103333.33),
  (5, 1, '2026-06-15', 103333.33),
  (6, 1, '2026-07-15', 103333.33),
  (7, 2, '2025-04-01', 90833.33),
  (8, 2, '2025-05-02', 90833.33),
  (9, 3, '2026-11-01', 119333.33),
  (10, 3, '2026-12-01', 119333.33),
  (11, 4, '2026-07-01', 106000.00),
  (12, 4, '2026-08-01', 106000.00),
  (13, 4, '2026-09-01', 106000.00);
