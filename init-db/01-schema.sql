-- ==============================================================================
-- SCRIPT DE INICIALIZACIÓN - BASE DE DATOS INVENTARIO INSTITUCIONAL (ORACLE)
-- ==============================================================================

-- 1. CREACIÓN DE LA TABLA DE USUARIOS (Con soporte para Spring Security)
CREATE TABLE usuarios (
                          id_usuario NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          username VARCHAR2(50) UNIQUE NOT NULL,
                          password_hash VARCHAR2(255) NOT NULL,
                          rol VARCHAR2(50) NOT NULL
);

-- 2. CREACIÓN DE LA TABLA DE CATEGORÍAS
CREATE TABLE categorias (
                            id_categoria NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            nombre_categoria VARCHAR2(100) NOT NULL,
                            codigo_prefijo VARCHAR2(10) NOT NULL UNIQUE,
                            creado_por VARCHAR2(50),
                            fecha_creacion TIMESTAMP DEFAULT SYSTIMESTAMP,
                            modificado_por VARCHAR2(50),
                            fecha_modificacion TIMESTAMP
);

-- 3. CREACIÓN DE LA TABLA DE ACTIVOS TECNOLÓGICOS (Con llaves foráneas y auditoría)
CREATE TABLE activos_tecnologicos (
                                      identificador_tecnico VARCHAR2(36) PRIMARY KEY, -- Usado para el UUID de Java
                                      id_categoria NUMBER NOT NULL,
                                      folio_inventario VARCHAR2(50) UNIQUE NOT NULL,
                                      marca_modelo VARCHAR2(150) NOT NULL,
                                      numero_serie VARCHAR2(100) UNIQUE NOT NULL,
                                      costo_adquisicion NUMBER(15,2),
                                      estado VARCHAR2(20) NOT NULL,
                                      fecha_ingreso TIMESTAMP DEFAULT SYSTIMESTAMP,
                                      creado_por VARCHAR2(50),
                                      fecha_creacion TIMESTAMP DEFAULT SYSTIMESTAMP,
                                      modificado_por VARCHAR2(50),
                                      fecha_modificacion TIMESTAMP,
                                      CONSTRAINT fk_activo_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
);

-- ==============================================================================
-- INSERCIÓN DE DATOS INICIALES (SEED DATA)
-- ==============================================================================

-- Usuario Administrador Institucional
-- Username: admin
-- Password: Admin123! (Hash BCrypt compatible con Spring Security)
INSERT INTO usuarios (username, password_hash, rol)
VALUES ('admin', '$2a$10$xeaN7ae8bOFCC6TfRl5Ny.15WBvpyg3p8pLjeq.L0wAdRpq6f4TKW', 'ADMIN');

-- Categorías por defecto para el IMSS
INSERT INTO categorias (nombre_categoria, codigo_prefijo, creado_por)
VALUES ('Equipos de Cómputo', 'COMP', 'admin');

INSERT INTO categorias (nombre_categoria, codigo_prefijo, creado_por)
VALUES ('Impresoras y Escáneres', 'IMP', 'admin');

INSERT INTO categorias (nombre_categoria, codigo_prefijo, creado_por)
VALUES ('Equipo Médico-Tecnológico', 'MED', 'admin');

INSERT INTO categorias (nombre_categoria, codigo_prefijo, creado_por)
VALUES ('Infraestructura de Red', 'RED', 'admin');

-- Activos Tecnológicos de Prueba (Con UUIDs generados)
INSERT INTO activos_tecnologicos (
    identificador_tecnico, id_categoria, folio_inventario, marca_modelo,
    numero_serie, costo_adquisicion, estado, creado_por
) VALUES (
             '550e8400-e29b-41d4-a716-446655440000', 1, 'COMP-00001', 'Dell Optiplex 7090',
             'SN-DELL-MX-001', 18500.50, 'ACTIVO', 'admin'
         );

INSERT INTO activos_tecnologicos (
    identificador_tecnico, id_categoria, folio_inventario, marca_modelo,
    numero_serie, costo_adquisicion, estado, creado_por
) VALUES (
             '550e8400-e29b-41d4-a716-446655440001', 2, 'IMP-00001', 'HP LaserJet Pro M404',
             'SN-HP-MX-882', 5200.00, 'ACTIVO', 'admin'
         );

-- Confirmar la transacción para que persista en el contenedor Docker
COMMIT;