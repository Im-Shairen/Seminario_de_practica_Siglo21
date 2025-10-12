-- Base de datos: sistema_contable
-- Autor: Santiago de Martin
-- Descripción: Modelo contable básico con gestión de usuarios y movimientos

CREATE DATABASE IF NOT EXISTS sistema_contable;
USE sistema_contable;

-- TABLA: Roles

CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

INSERT INTO roles (nombre) VALUES
('Contador'),
('Administrador');

-- TABLA: Tipo de cuenta

CREATE TABLE tipo_cuenta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

INSERT INTO tipo_cuenta (nombre) VALUES
('Activo'),
('Pasivo'),
('Patrimonio'),
('Ingreso'),
('Gasto');

-- TABLA: Usuarios

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rol INT NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    FOREIGN KEY (rol) REFERENCES roles(id)
);

-- TABLA: Cuentas

CREATE TABLE cuentas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo INT NOT NULL,
    FOREIGN KEY (tipo) REFERENCES tipo_cuenta(id)
);

-- TABLA: Asientos

CREATE TABLE asientos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha DATE NOT NULL,
    descripcion VARCHAR(200),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

-- TABLA: Movimientos

CREATE TABLE movimientos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_asiento INT NOT NULL,
    id_cuenta INT NOT NULL,
    debe DECIMAL(10,2) DEFAULT 0.00,
    haber DECIMAL(10,2) DEFAULT 0.00,
    FOREIGN KEY (id_asiento) REFERENCES asientos(id),
    FOREIGN KEY (id_cuenta) REFERENCES cuentas(id)
);

-- DATOS DE EJEMPLO

-- Usuarios de ejemplo
INSERT INTO usuarios (rol, nombres, apellido, contrasena, email)
VALUES
(1, 'María', 'Gómez', '12345', 'maria@empresa.com'),
(2, 'Carlos', 'Pérez', 'admin', 'carlos@empresa.com');

-- Cuentas contables de ejemplo
INSERT INTO cuentas (nombre, tipo) VALUES
('Caja', 1),
('Banco Nación', 1),
('Proveedores', 2),
('Capital Social', 3),
('Ventas', 4),
('Sueldos', 5);

-- Asiento de ejemplo
INSERT INTO asientos (id_usuario, fecha, descripcion)
VALUES (1, '2025-10-10', 'Compra de materiales');

-- Movimientos de ejemplo
INSERT INTO movimientos (id_asiento, id_cuenta, debe, haber)
VALUES
(1, 3, 5000.00, 0.00),  -- Proveedores (Pasivo)
(1, 1, 0.00, 5000.00);  -- Caja (Activo)

-- Ver tablas
SELECT * FROM roles;
SELECT * FROM tipo_cuenta;
SELECT * FROM usuarios;
SELECT * FROM cuentas;
SELECT * FROM asientos;
SELECT * FROM movimientos;

-- Listar todos los usuarios con su rol
SELECT u.id, u.nombres, u.apellido, r.nombre AS rol, u.email
FROM usuarios u
JOIN roles r ON u.rol = r.id;

-- Lista de cuentas y su tipo
SELECT c.id, c.nombre AS cuenta, t.nombre AS tipo_cuenta
FROM cuentas c
JOIN tipo_cuenta t ON c.tipo = t.id
ORDER BY t.id;

-- Listar tipo: activos
SELECT c.id, c.nombre
FROM cuentas c
JOIN tipo_cuenta t ON c.tipo = t.id
WHERE t.nombre = 'Activo';

-- Listar tipo: pasivos
SELECT c.id, c.nombre
FROM cuentas c
JOIN tipo_cuenta t ON c.tipo = t.id
WHERE t.nombre = 'Pasivo';

-- Listar los asientos y su creador
SELECT a.id, a.fecha, a.descripcion, CONCAT(u.nombres, ' ', u.apellido) AS creado_por
FROM asientos a
JOIN usuarios u ON a.id_usuario = u.id
ORDER BY a.fecha DESC;

-- Ver todos los movimientos y sus detalles
SELECT 
    m.id AS id_movimiento,
    a.descripcion AS asiento,
    c.nombre AS cuenta,
    t.nombre AS tipo_cuenta,
    m.debe,
    m.haber,
    a.fecha
FROM movimientos m
JOIN asientos a ON m.id_asiento = a.id
JOIN cuentas c ON m.id_cuenta = c.id
JOIN tipo_cuenta t ON c.tipo = t.id
ORDER BY a.fecha DESC;

-- Consultar debitos y creditos por cuenta
SELECT 
    c.nombre AS cuenta,
    SUM(m.debe) AS total_debe,
    SUM(m.haber) AS total_haber
FROM movimientos m
JOIN cuentas c ON m.id_cuenta = c.id
GROUP BY c.nombre
ORDER BY c.nombre;

-- Balance general
SELECT 
    t.nombre AS tipo_cuenta,
    SUM(m.debe - m.haber) AS saldo
FROM movimientos m
JOIN cuentas c ON m.id_cuenta = c.id
JOIN tipo_cuenta t ON c.tipo = t.id
WHERE t.nombre IN ('Activo', 'Pasivo', 'Patrimonio')
GROUP BY t.nombre;

-- Total del debe y haber
SELECT 
    SUM(debe) AS total_debe,
    SUM(haber) AS total_haber
FROM movimientos;
