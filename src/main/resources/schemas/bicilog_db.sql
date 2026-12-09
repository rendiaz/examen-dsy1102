-- ==========================================
-- CREACIÓN DE LA BASE DE DATOS
-- ==========================================
CREATE DATABASE IF NOT EXISTS bicilog_db;
USE bicilog_db;

-- ==========================================
-- CREACIÓN DEL USUARIO Y PERMISOS
-- **IMPPORTANTE REVISAR QUE NO TENGA UN USUARIO CON EL MISMO EL MISMO NOMBRE**
-- ==========================================
CREATE USER IF NOT EXISTS 'bicilog_user'@'localhost' IDENTIFIED BY 'Bicilog2026!';
GRANT ALL PRIVILEGES ON bicilog_db.* TO 'bicilog_user'@'localhost';
FLUSH PRIVILEGES;

-- ==========================================
-- CREACIÓN DE TABLAS
-- ==========================================
CREATE TABLE remitente (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(10) UNIQUE NOT NULL, -- Formato ENT-0001
                           nombre VARCHAR(100) NOT NULL,
                           correo VARCHAR(100) NOT NULL
);

CREATE TABLE orden_envio (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             codigo VARCHAR(10) UNIQUE NOT NULL, -- Formato ENV-0001
                             tipo VARCHAR(20) NOT NULL,          -- 'DOCUMENTO' o 'PAQUETE'
                             descripcion VARCHAR(255) NOT NULL,
                             cantidad_envios INT NOT NULL,
                             estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                             id_remitente INT NOT NULL,

    -- Columnas EnvioDocumentos
                             kilometros INT NULL,
                             prioridad VARCHAR(20) NULL,

    -- Columnas EnvioPaquete
                             tamano VARCHAR(20) NULL,
                             proteccion VARCHAR(20) NULL,


                             FOREIGN KEY (id_remitente) REFERENCES remitente(id) ON DELETE CASCADE
);

-- ==========================================
-- DATOS FICTICIOS DE PRUEBA (Requisito EA3 y C8)
-- ==========================================
INSERT INTO remitente (codigo, nombre, correo) VALUES
                                                   ('ENT-0001', 'Renata Diaz', 'renata@bicilog.cl'),
                                                   ('ENT-0002', 'Bruno Villegas', 'bruno@bicilog.cl');

INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, id_remitente, kilometros, prioridad)
VALUES ('ENV-0001', 'DOCUMENTO', 'Contratos de confidencialidad', 2, 'Pendiente', 1, 10, 'urgente');

INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, id_remitente, tamano, proteccion)
VALUES ('ENV-0002', 'PAQUETE', 'Caja con repuestos de bicicleta', 3, 'Pendiente', 2, 'mediano', 'reforzada');