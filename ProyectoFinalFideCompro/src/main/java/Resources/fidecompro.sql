/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  Allan
 * Created: 22 ago 2025
 */

CREATE DATABASE fidecompro;
USE fidecompro;

CREATE TABLE usuarios (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100),
    correo VARCHAR(100) UNIQUE,
    contrasena VARCHAR(100)
);

-- Insertar usuario por defecto
INSERT INTO usuarios (nombre, correo, contrasena) VALUES ('Andres', 'andres', '123');

CREATE TABLE clientes (
    idCliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100),
    cedula VARCHAR(20),
    direccion VARCHAR(150),
    telefono VARCHAR(20)
);

CREATE TABLE productos (
    idProducto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100),
    tipo VARCHAR(50),
    precio DOUBLE,
    cantidadInventario INT
);

CREATE TABLE facturas (
    idFactura INT AUTO_INCREMENT PRIMARY KEY,
    idCliente INT,
    fecha DATE,
    total DOUBLE,
    FOREIGN KEY (idCliente) REFERENCES clientes(idCliente)
);

CREATE TABLE detalle_factura (
    idDetalle INT AUTO_INCREMENT PRIMARY KEY,
    idFactura INT,
    idProducto INT,
    cantidad INT,
    subtotal DOUBLE,
    FOREIGN KEY (idFactura) REFERENCES facturas(idFactura),
    FOREIGN KEY (idProducto) REFERENCES productos(idProducto)
);