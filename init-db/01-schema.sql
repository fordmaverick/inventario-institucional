-- ==============================================================================
-- Creación de Tablas: Módulo de Inventario de Activos Tecnológicos
-- ==============================================================================

-- 1. Catálogo Maestro: Categorías
CREATE TABLE categorias (
                            id_categoria NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            nombre_categoria VARCHAR2(100) NOT NULL,
                            codigo_prefijo VARCHAR2(3) NOT NULL UNIQUE,
    -- Campos de Auditoría Gubernamental
                            creado_por VARCHAR2(50) DEFAULT 'SYSTEM',
                            fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            modificado_por VARCHAR2(50),
                            fecha_modificacion TIMESTAMP
);

-- Inserción de Datos Iniciales (Ejemplos solicitados)
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Laptop', 'LAP');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Monitor', 'MON');
INSERT INTO categorias (nombre_categoria, codigo_prefijo) VALUES ('Celular', 'CEL');

-- 2. Tabla Transaccional: Activos Tecnológicos
CREATE TABLE activos_tecnologicos (
                                      identificador_tecnico VARCHAR2(36) PRIMARY KEY, -- UUID
                                      folio_inventario VARCHAR2(20) NOT NULL UNIQUE,
                                      numero_serie VARCHAR2(100) NOT NULL UNIQUE,
                                      marca_modelo VARCHAR2(200) NOT NULL,
                                      estado VARCHAR2(30) NOT NULL,
                                      costo_adquisicion NUMBER(10, 2) NOT NULL,
                                      fecha_ingreso TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                      id_categoria NUMBER NOT NULL,

    -- Campos de Auditoría Gubernamental
                                      creado_por VARCHAR2(50) DEFAULT 'SYSTEM',
                                      fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      modificado_por VARCHAR2(50),
                                      fecha_modificacion TIMESTAMP,

    -- Llave Foránea (Integridad Referencial)
                                      CONSTRAINT fk_activo_categoria FOREIGN KEY (id_categoria)
                                          REFERENCES categorias(id_categoria),

    -- Restricciones de Negocio
                                      CONSTRAINT chk_costo_positivo CHECK (costo_adquisicion >= 0),
                                      CONSTRAINT chk_estado_valido CHECK (estado IN ('Disponible', 'Asignado', 'En Mantenimiento', 'Baja'))
);

COMMIT;