-- ==============================================================================
-- Creación de Tablas: Módulo de Inventario de Activos Tecnológicos
-- ==============================================================================

-- 0. Limpieza: Eliminar objetos existentes para asegurar una instalación limpia
BEGIN
EXECUTE IMMEDIATE 'DROP TABLE activos_tecnologicos CASCADE CONSTRAINTS';
EXECUTE IMMEDIATE 'DROP TABLE categorias CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- 1. Catálogo Maestro: Categorías
CREATE TABLE categorias (
                            id_categoria NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            nombre_categoria VARCHAR2(100) NOT NULL,
                            codigo_prefijo VARCHAR2(3) NOT NULL UNIQUE,
                            creado_por VARCHAR2(50) DEFAULT 'SYSTEM',
                            fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Inserción de Categorías
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Equipo de Cómputo', 'CMP');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Telecomunicaciones', 'TEL');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Impresión', 'IMP');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Dispositivos Móviles', 'MOV');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Servidores', 'SRV');

-- 2. Tabla Transaccional: Activos Tecnológicos
CREATE TABLE activos_tecnologicos (
                                      identificador_tecnico VARCHAR2(36) PRIMARY KEY, -- UUID Formato Java
                                      folio_inventario VARCHAR2(20) NOT NULL UNIQUE,
                                      numero_serie VARCHAR2(100) NOT NULL UNIQUE,
                                      marca_modelo VARCHAR2(200) NOT NULL,
                                      estado VARCHAR2(30) NOT NULL,
                                      costo_adquisicion NUMBER(15, 2) NOT NULL,
                                      fecha_ingreso TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                      id_categoria NUMBER NOT NULL,
                                      creado_por VARCHAR2(50) DEFAULT 'SYSTEM',
                                      fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      CONSTRAINT fk_activo_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria),
                                      CONSTRAINT chk_costo_positivo CHECK (costo_adquisicion >= 0),
                                      CONSTRAINT chk_estado_valido CHECK (estado IN ('Disponible', 'Asignado', 'En Mantenimiento', 'Baja'))
);

-- 3. Inserción de 10 Datos de Prueba (Simulando UUIDs de Java)
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440001', 'CMP-2026-001', 'SN-DELL-998877', 'Dell Latitude 5440', 'Disponible', 18500.00, CURRENT_TIMESTAMP, 1, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440002', 'CMP-2026-002', 'SN-HP-112233', 'HP ProBook 450 G10', 'Asignado', 16200.50, CURRENT_TIMESTAMP, 1, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440003', 'TEL-2026-001', 'SN-CISCO-887766', 'Switch Catalyst 24P', 'En Mantenimiento', 45000.00, CURRENT_TIMESTAMP, 2, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440004', 'IMP-2026-001', 'SN-CANON-554433', 'Canon ImageRunner', 'Disponible', 12000.00, CURRENT_TIMESTAMP, 3, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440005', 'MOV-2026-001', 'SN-APPLE-123456', 'iPhone 15 Pro', 'Asignado', 22000.00, CURRENT_TIMESTAMP, 4, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440006', 'SRV-2026-001', 'SN-IBM-999000', 'Servidor Blade PowerEdge', 'Disponible', 150000.00, CURRENT_TIMESTAMP, 5, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440007', 'CMP-2026-003', 'SN-LENOVO-445566', 'Lenovo ThinkPad X1', 'Baja', 28000.00, CURRENT_TIMESTAMP, 1, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440008', 'TEL-2026-002', 'SN-AVAYA-778899', 'Teléfono IP 9608', 'Disponible', 3500.00, CURRENT_TIMESTAMP, 2, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440009', 'IMP-2026-002', 'SN-EPSON-009988', 'Epson EcoTank L5290', 'En Mantenimiento', 6500.00, CURRENT_TIMESTAMP, 3, 'SYSTEM', CURRENT_TIMESTAMP);
INSERT INTO activos_tecnologicos VALUES ('550e8400-e29b-41d4-a716-446655440010', 'MOV-2026-002', 'SN-SAMS-112244', 'Samsung Galaxy Tab S9', 'Asignado', 14000.00, CURRENT_TIMESTAMP, 4, 'SYSTEM', CURRENT_TIMESTAMP);

COMMIT;