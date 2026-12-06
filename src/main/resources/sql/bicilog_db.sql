
CREATE DATABASE IF NOT EXISTS bicilog_db;
USE bicilog_db;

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
    
    -- columnas EnvioDocumentos queda NULL si es Paquete
    kilometros INT NULL,
    prioridad VARCHAR(20) NULL,
    
    -- columnas EnvioPaquete quedan NULL si es Documento
    tamano VARCHAR(20) NULL,
    proteccion VARCHAR(20) NULL,
    
    -- llave foránea 1 a N
    FOREIGN KEY (id_remitente) REFERENCES remitente(id) ON DELETE CASCADE
);

-- DATOS FICTICIOSSSSSSSSS (requisito C8)
-- insertamos remitente
INSERT INTO remitente (codigo, nombre, correo) VALUES 
('ENT-0001', 'Renata Diaz', 'renata@bicilog.cl'),
('ENT-0002', 'Bruno Villegas', 'bruno@bicilog.cl');

-- insertamos envío de documentos y paquete
INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, id_remitente, kilometros, prioridad) 
VALUES ('ENV-0001', 'DOCUMENTO', 'Contratos de confidencialidad', 2, 'Pendiente', 1, 10, 'urgente');


INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, id_remitente, tamano, proteccion) 
VALUES ('ENV-0002', 'PAQUETE', 'Caja con repuestos de bicicleta', 3, 'Pendiente', 2, 'mediano', 'reforzada');