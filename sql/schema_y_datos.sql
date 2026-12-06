-- ============================================================================
-- Esquema DDL y datos iniciales - Sistema Comercial Abigail (PostgreSQL 16)
-- Basado estrictamente en el Modelo Físico (9 tablas)
-- ============================================================================

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario       SERIAL PRIMARY KEY,
    nombre_completo  VARCHAR(100) NOT NULL,
    rol              VARCHAR(30)  NOT NULL,
    username         VARCHAR(50)  NOT NULL UNIQUE,
    password         VARCHAR(255) NOT NULL,
    estado           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS proveedor (
    ruc_proveedor CHAR(11)     PRIMARY KEY,
    razon_social  VARCHAR(120) NOT NULL,
    telefono      VARCHAR(15)  NOT NULL,
    procedencia   VARCHAR(60)  NOT NULL,
    estado        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS producto (
    codigo_producto VARCHAR(15)    PRIMARY KEY,
    ruc_proveedor   CHAR(11)       NOT NULL REFERENCES proveedor(ruc_proveedor),
    nombre          VARCHAR(120)   NOT NULL,
    categoria       VARCHAR(50)    NOT NULL,
    costo_base      DECIMAL(10, 2) NOT NULL,
    precio_menor    DECIMAL(10, 2) NOT NULL,
    precio_mayor    DECIMAL(10, 2) NOT NULL,
    imagen_url      VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS inventario (
    codigo_inventario    SERIAL PRIMARY KEY,
    codigo_producto      VARCHAR(15) NOT NULL UNIQUE REFERENCES producto(codigo_producto),
    id_usuario           INTEGER     NOT NULL REFERENCES usuario(id_usuario),
    cantidad_actual      INTEGER     NOT NULL,
    stock_minimo         INTEGER     NOT NULL DEFAULT 30,
    ubicacion_almacen    VARCHAR(60) NOT NULL,
    fecha_actualizacion  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motivo_ultimo_ajuste VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS cliente (
    documento_identidad VARCHAR(11)  PRIMARY KEY,
    nombres_completos   VARCHAR(120) NOT NULL,
    tipo_cliente        VARCHAR(20)  NOT NULL,
    telefono            VARCHAR(15)  NOT NULL,
    procedencia         VARCHAR(60)  NOT NULL
);

CREATE TABLE IF NOT EXISTS reporte_caja (
    codigo_reporte    SERIAL PRIMARY KEY,
    id_usuario        INTEGER        NOT NULL REFERENCES usuario(id_usuario),
    fecha_reporte     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ingresos_efectivo DECIMAL(10, 2) NOT NULL,
    ingresos_yape     DECIMAL(10, 2) NOT NULL,
    total_general     DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS venta (
    codigo_venta        SERIAL PRIMARY KEY,
    documento_identidad VARCHAR(11)    REFERENCES cliente(documento_identidad),
    id_usuario          INTEGER        NOT NULL REFERENCES usuario(id_usuario),
    codigo_reporte      INTEGER        REFERENCES reporte_caja(codigo_reporte),
    fecha_hora          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_venta          VARCHAR(20)    NOT NULL,
    monto_total         DECIMAL(10, 2) NOT NULL,
    metodo_pago         VARCHAR(20)    NOT NULL,
    estado_venta        VARCHAR(20)    NOT NULL
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    codigo_detalle       SERIAL PRIMARY KEY,
    codigo_venta         INTEGER        NOT NULL REFERENCES venta(codigo_venta) ON DELETE CASCADE,
    codigo_producto      VARCHAR(15)    NOT NULL REFERENCES producto(codigo_producto),
    cantidad_vendida     INTEGER        NOT NULL,
    tipo_tarifa_aplicada VARCHAR(20)    NOT NULL,
    precio_aplicado      DECIMAL(10, 2) NOT NULL,
    subtotal             DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS comprobante_pago (
    numero_comprobante VARCHAR(20)    PRIMARY KEY,
    codigo_venta       INTEGER        NOT NULL UNIQUE REFERENCES venta(codigo_venta),
    tipo_documento     VARCHAR(20)    NOT NULL,
    fecha_emision      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    monto_pagado       DECIMAL(10, 2) NOT NULL,
    formato_impresion  VARCHAR(20)    NOT NULL DEFAULT '80MM',
    estado             VARCHAR(20)    NOT NULL
);

-- ============================================================================
-- Datos semilla de prueba (contrasenas en BCrypt se inicializan desde DataInitializer si faltan)
-- ============================================================================
INSERT INTO proveedor (ruc_proveedor, razon_social, telefono, procedencia, estado) VALUES
('20601234561', 'Importaciones Juguetes Lima S.A.C.', '987654321', 'Lima - Mesa Redonda', TRUE),
('20549876543', 'Distribuidora Navidad Peru E.I.R.L.', '945112233', 'Lima - Cercado', TRUE)
ON CONFLICT (ruc_proveedor) DO NOTHING;

INSERT INTO producto (codigo_producto, ruc_proveedor, nombre, categoria, costo_base, precio_menor, precio_mayor, imagen_url) VALUES
('JUG-001', '20601234561', 'Muñeca Interactiva Navidad', 'Muñecas', 20.00, 32.00, 25.00, '/img/muneca.jpg'),
('JUG-002', '20601234561', 'Carrito Control Remoto 4x4', 'Vehículos', 36.00, 55.00, 45.00, '/img/carrito.jpg'),
('JUG-003', '20549876543', 'Set Cocina Infantil Deluxe', 'Juegos de Rol', 40.00, 62.00, 50.00, '/img/cocina.jpg')
ON CONFLICT (codigo_producto) DO NOTHING;

INSERT INTO cliente (documento_identidad, nombres_completos, tipo_cliente, telefono, procedencia) VALUES
('45123456', 'María Elena Huamán Quispe', 'MAYORISTA', '968123456', 'Huancabamba'),
('72987654', 'Carlos Alberto Navarro Pintado', 'MAYORISTA', '974556677', 'Chulucanas'),
('00000000', 'Cliente General Mostrador', 'MINORISTA', '000000000', 'Piura')
ON CONFLICT (documento_identidad) DO NOTHING;
