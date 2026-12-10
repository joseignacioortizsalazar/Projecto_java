-- =====================================================================
--  CrediYa S.A.S. - Esquema de base de datos (MySQL 8+)
--  Script idempotente: puede ejecutarse varias veces sin perder datos.
--  La aplicación lo ejecuta automáticamente al iniciar (db.crear_esquema=true).
--
--  Cambios respecto al script base:
--   * documento UNIQUE y campos obligatorios (NOT NULL)
--   * salario DECIMAL(12,2)
--   * prestamos: + monto_total, valor_cuota, saldo_pendiente
--   * interes = tasa MENSUAL en porcentaje (ej. 2.50 = 2,5 % mensual)
--   * CHECK de estado, montos y cuotas; índices por llaves foráneas
--   * ON DELETE RESTRICT para no perder historial
-- =====================================================================

CREATE DATABASE IF NOT EXISTS crediya_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE crediya_db;

CREATE TABLE IF NOT EXISTS empleados (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  nombre    VARCHAR(80)   NOT NULL,
  documento VARCHAR(30)   NOT NULL UNIQUE,
  rol       VARCHAR(30)   NOT NULL,
  correo    VARCHAR(80)   NOT NULL,
  salario   DECIMAL(12,2) NOT NULL,
  CONSTRAINT chk_empleado_salario CHECK (salario > 0)
);

CREATE TABLE IF NOT EXISTS clientes (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  nombre    VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  correo    VARCHAR(80) NOT NULL,
  telefono  VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS prestamos (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id      INT           NOT NULL,
  empleado_id     INT           NOT NULL,
  monto           DECIMAL(12,2) NOT NULL,
  interes         DECIMAL(5,2)  NOT NULL,
  cuotas          INT           NOT NULL,
  fecha_inicio    DATE          NOT NULL,
  monto_total     DECIMAL(14,2) NOT NULL,
  valor_cuota     DECIMAL(14,2) NOT NULL,
  saldo_pendiente DECIMAL(14,2) NOT NULL,
  estado          VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
  CONSTRAINT fk_prestamo_cliente  FOREIGN KEY (cliente_id)  REFERENCES clientes(id)  ON DELETE RESTRICT,
  CONSTRAINT fk_prestamo_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id) ON DELETE RESTRICT,
  CONSTRAINT chk_prestamo_estado CHECK (estado IN ('PENDIENTE', 'PAGADO')),
  CONSTRAINT chk_prestamo_monto  CHECK (monto > 0),
  CONSTRAINT chk_prestamo_cuotas CHECK (cuotas BETWEEN 1 AND 360),
  CONSTRAINT chk_prestamo_saldo  CHECK (saldo_pendiente >= 0)
);

CREATE TABLE IF NOT EXISTS pagos (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  prestamo_id INT           NOT NULL,
  fecha_pago  DATE          NOT NULL,
  monto       DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_pago_prestamo FOREIGN KEY (prestamo_id) REFERENCES prestamos(id) ON DELETE RESTRICT,
  CONSTRAINT chk_pago_monto CHECK (monto > 0)
);
