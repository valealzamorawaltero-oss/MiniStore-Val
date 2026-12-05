-- MiniStore database. Safe to run again after an interrupted or completed setup.
CREATE DATABASE IF NOT EXISTS ministore
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE ministore;

CREATE TABLE IF NOT EXISTS roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    correo VARCHAR(100),
    id_rol INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
);

CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    precio_venta DECIMAL(10,2) NOT NULL,
    precio_costo DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    stock_minimo INT DEFAULT 5,
    id_categoria INT,
    imagen_path VARCHAR(300),
    activo BOOLEAN DEFAULT TRUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
);

-- Migrate databases created before products had a code column.
SET @codigo_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'productos'
      AND column_name = 'codigo'
);
SET @migration_sql = IF(
    @codigo_column_exists = 0,
    'ALTER TABLE productos ADD COLUMN codigo VARCHAR(20) NULL AFTER id_producto',
    'SELECT 1'
);
PREPARE migration_statement FROM @migration_sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

-- Existing rows receive stable codes based on their primary key.
UPDATE productos
SET codigo = CONCAT('P', LPAD(id_producto, 3, '0'))
WHERE codigo IS NULL OR codigo = '';
ALTER TABLE productos MODIFY codigo VARCHAR(20) NOT NULL;

SET @codigo_index_exists = (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'productos'
      AND index_name = 'uk_productos_codigo'
);
SET @migration_sql = IF(
    @codigo_index_exists = 0,
    'ALTER TABLE productos ADD UNIQUE KEY uk_productos_codigo (codigo)',
    'SELECT 1'
);
PREPARE migration_statement FROM @migration_sql;
EXECUTE migration_statement;
DEALLOCATE PREPARE migration_statement;

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    documento VARCHAR(20) UNIQUE,
    direccion VARCHAR(200),
    telefono VARCHAR(20),
    correo VARCHAR(100),
    activo BOOLEAN DEFAULT TRUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ventas (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    numero_venta VARCHAR(20) NOT NULL UNIQUE,
    id_cliente INT,
    id_usuario INT NOT NULL,
    fecha_venta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) NOT NULL,
    impuesto DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) DEFAULT 'COMPLETADA',
    observacion VARCHAR(300),
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_venta) REFERENCES ventas(id_venta),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- Seed data uses natural keys and NOT EXISTS so rerunning this script
-- doesn't duplicate users, categories, products, or customers.
INSERT INTO roles (nombre, descripcion)
SELECT 'ADMINISTRADOR', 'Acceso total al sistema'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre = 'ADMINISTRADOR');

INSERT INTO roles (nombre, descripcion)
SELECT 'VENDEDOR', 'Acceso a ventas y consultas'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre = 'VENDEDOR');

-- Demo accounts for local development; both use the SHA-256 hash of admin123.
INSERT INTO usuarios (nombre, username, password, correo, id_rol)
SELECT 'Administrador', 'admin',
       '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
       'admin@ministore.com', r.id_rol
FROM roles r
WHERE r.nombre = 'ADMINISTRADOR'
  AND NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'admin');

INSERT INTO usuarios (nombre, username, password, correo, id_rol)
SELECT 'Vendedor Demo', 'vendedor',
       '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
       'vendedor@ministore.com', r.id_rol
FROM roles r
WHERE r.nombre = 'VENDEDOR'
  AND NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'vendedor');

INSERT INTO categorias (nombre, descripcion)
SELECT 'Bebidas', 'Gaseosas, jugos, agua y bebidas en general'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Bebidas');
INSERT INTO categorias (nombre, descripcion)
SELECT 'Snacks', 'Pasabocas, dulces y mecato'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Snacks');
INSERT INTO categorias (nombre, descripcion)
SELECT 'Lácteos', 'Leche, queso, yogurt y derivados'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Lácteos');
INSERT INTO categorias (nombre, descripcion)
SELECT 'Aseo', 'Productos de limpieza y aseo personal'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Aseo');
INSERT INTO categorias (nombre, descripcion)
SELECT 'Granos', 'Arroz, frijoles, lentejas y similares'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Granos');

INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P001', 'Coca-Cola 350ml', 'Gaseosa Coca-Cola lata 350ml',
       3500.00, 2500.00, 50, 10, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Bebidas' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P001');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P002', 'Agua Cristal 600ml', 'Agua purificada botella 600ml',
       2000.00, 1200.00, 100, 20, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Bebidas' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P002');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P003', 'Papas Margarita 30g', 'Papas fritas empaque individual',
       2500.00, 1800.00, 60, 15, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Snacks' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P003');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P004', 'Chocoramo', 'Ponqué de chocolate Ramo',
       1500.00, 1000.00, 40, 10, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Snacks' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P004');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P005', 'Leche Colanta 1L', 'Leche entera Colanta bolsa 1 litro',
       3200.00, 2600.00, 30, 10, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Lácteos' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P005');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P006', 'Arroz Diana 500g', 'Arroz blanco Diana 500 gramos',
       3800.00, 3000.00, 25, 8, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Granos' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P006');
INSERT INTO productos
    (codigo, nombre, descripcion, precio_venta, precio_costo, stock, stock_minimo, id_categoria)
SELECT 'P007', 'Jabón Protex 120g', 'Jabón antibacterial Protex',
       4500.00, 3200.00, 20, 5, c.id_categoria
FROM categorias c
WHERE c.nombre = 'Aseo' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'P007');

INSERT INTO clientes (nombre, documento, direccion, telefono, correo)
SELECT 'Cliente General', '0000000', 'Sin dirección', 'Sin teléfono', NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE documento = '0000000');
INSERT INTO clientes (nombre, documento, direccion, telefono, correo)
SELECT 'María García', '12345678', 'Calle 10 # 5-20', '3001234567', 'maria@email.com'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE documento = '12345678');
INSERT INTO clientes (nombre, documento, direccion, telefono, correo)
SELECT 'Carlos López', '87654321', 'Carrera 5 # 12-30', '3109876543', 'carlos@email.com'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE documento = '87654321');

CREATE OR REPLACE VIEW v_productos_stock AS
SELECT p.id_producto, p.codigo, p.nombre, p.precio_venta, p.stock, p.stock_minimo,
       c.nombre AS categoria,
       CASE WHEN p.stock <= p.stock_minimo THEN 'BAJO' ELSE 'OK' END AS estado_stock
FROM productos p
LEFT JOIN categorias c ON p.id_categoria = c.id_categoria
WHERE p.activo = TRUE;

CREATE OR REPLACE VIEW v_ventas_detalle AS
SELECT v.id_venta, v.numero_venta, v.fecha_venta,
       COALESCE(cl.nombre, 'Cliente General') AS cliente,
       u.nombre AS vendedor,
       v.total, v.estado
FROM ventas v
LEFT JOIN clientes cl ON v.id_cliente = cl.id_cliente
JOIN usuarios u ON v.id_usuario = u.id_usuario;
