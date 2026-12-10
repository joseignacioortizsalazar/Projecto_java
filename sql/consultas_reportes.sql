-- Consultas SQL equivalentes a los reportes de la aplicación (para verificar en Workbench).
USE crediya_db;

-- Préstamos activos
SELECT p.id, c.nombre AS cliente, p.monto, p.saldo_pendiente, p.fecha_inicio
FROM prestamos p JOIN clientes c ON c.id = p.cliente_id
WHERE p.estado = 'PENDIENTE';

-- Préstamos vencidos (pendientes y con la última cuota ya cumplida)
SELECT p.id, c.nombre AS cliente, p.saldo_pendiente,
       DATE_ADD(p.fecha_inicio, INTERVAL p.cuotas MONTH) AS fecha_vencimiento
FROM prestamos p JOIN clientes c ON c.id = p.cliente_id
WHERE p.estado = 'PENDIENTE' AND CURDATE() > DATE_ADD(p.fecha_inicio, INTERVAL p.cuotas MONTH);

-- Clientes morosos: lo pagado es menor que las cuotas ya exigibles
SELECT c.id, c.nombre, c.telefono, COUNT(*) AS prestamos_en_mora, SUM(p.saldo_pendiente) AS saldo_total
FROM prestamos p JOIN clientes c ON c.id = p.cliente_id
WHERE p.estado = 'PENDIENTE'
  AND (p.monto_total - p.saldo_pendiente) <
      LEAST(p.monto_total, p.valor_cuota * LEAST(p.cuotas, TIMESTAMPDIFF(MONTH, p.fecha_inicio, CURDATE())))
GROUP BY c.id, c.nombre, c.telefono;

-- Recaudo por mes
SELECT DATE_FORMAT(fecha_pago, '%Y-%m') AS mes, SUM(monto) AS recaudado
FROM pagos GROUP BY mes ORDER BY mes;
