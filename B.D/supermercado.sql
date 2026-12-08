-- Base de datos del supermercado (MySQL / MariaDB)
DROP DATABASE IF EXISTS supermercado;
CREATE DATABASE supermercado CHARACTER SET utf8mb4;
USE supermercado;
SET SQL_SAFE_UPDATES = 0;

CREATE TABLE producto (
  cod_barras VARCHAR(13) NOT NULL,
  nombre VARCHAR(60) NOT NULL,
  categoria VARCHAR(40) NOT NULL,
  cantidad INT NOT NULL DEFAULT 0,
  peso DOUBLE NOT NULL,
  descuento DOUBLE NOT NULL DEFAULT 0,
  precio DOUBLE NOT NULL,
  PRIMARY KEY (cod_barras),
  CONSTRAINT chk_producto_cantidad CHECK (cantidad >= 0),
  CONSTRAINT chk_producto_descuento CHECK (descuento >= 0 AND descuento <= 100),
  CONSTRAINT chk_producto_precio CHECK (precio >= 0)
);

CREATE TABLE cliente (
  id INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(60) NOT NULL,
  edad INT NOT NULL,
  fecha_acceso DATE NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT chk_cliente_edad CHECK (edad > 0)
);

CREATE TABLE compra (
  id INT NOT NULL AUTO_INCREMENT,
  id_cliente INT NOT NULL,
  numero_caja INT NOT NULL,
  empleado VARCHAR(60) NOT NULL,
  fecha DATE NOT NULL,
  precio DOUBLE NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT fk_compra_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE contiene (
  id INT NOT NULL AUTO_INCREMENT,
  cod_barras VARCHAR(13) NOT NULL,
  id_compra INT NOT NULL,
  cantidad INT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_contiene UNIQUE (cod_barras, id_compra),
  CONSTRAINT fk_contiene_producto FOREIGN KEY (cod_barras) REFERENCES producto (cod_barras) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_contiene_compra FOREIGN KEY (id_compra) REFERENCES compra (id) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_contiene_cantidad CHECK (cantidad > 0)
);

INSERT INTO producto VALUES
('8410000000011','Leche entera 1L','Lácteos',120,1.03,0,0.95),
('8410000000028','Yogur natural pack 4','Lácteos',80,0.5,10,1.40),
('8410000000035','Pan de molde','Panadería',60,0.45,0,1.75),
('8410000000042','Aceite de oliva 1L','Despensa',40,0.92,15,8.99),
('8410000000059','Arroz redondo 1kg','Despensa',90,1,0,1.30),
('8410000000066','Manzana golden 1kg','Frutería',70,1,5,2.10),
('8410000000073','Plátano de Canarias 1kg','Frutería',65,1,0,2.45),
('8410000000080','Pechuga de pollo 500g','Carnicería',35,0.5,0,4.60),
('8410000000097','Detergente líquido 2L','Limpieza',25,2.1,20,6.50),
('8410000000103','Agua mineral 1,5L','Bebidas',200,1.5,0,0.45);

INSERT INTO cliente (nombre, edad, fecha_acceso) VALUES
('Ana López', 34, '2026-12-01'),
('Carlos Ruiz', 52, '2026-12-03'),
('María Gómez', 27, '2026-12-05'),
('Javier Torres', 41, '2026-11-20');

INSERT INTO compra (id_cliente, numero_caja, empleado, fecha, precio) VALUES
(1, 1, 'Lucía', '2026-12-01', 0),
(2, 2, 'Pedro', '2026-12-03', 0),
(1, 3, 'Lucía', '2026-12-05', 0),
(3, 1, 'Pedro', '2026-12-05', 0);

INSERT INTO contiene (cod_barras, id_compra, cantidad) VALUES
('8410000000011', 1, 2),
('8410000000035', 1, 1),
('8410000000059', 1, 1),
('8410000000042', 2, 2),
('8410000000097', 2, 1),
('8410000000066', 3, 1),
('8410000000073', 3, 1),
('8410000000103', 3, 3),
('8410000000080', 4, 1),
('8410000000028', 4, 2);

UPDATE compra SET precio = (
  SELECT ROUND(SUM(p.precio * (1 - p.descuento / 100) * co.cantidad), 2)
  FROM contiene co JOIN producto p ON p.cod_barras = co.cod_barras
  WHERE co.id_compra = compra.id
);
