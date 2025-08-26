/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author Allan
 */


public class Producto {
    private int idProducto;
    private String nombre;
    private String tipo;
    private double precio;
    private int cantidadInventario;

    // Constructor sin id (para agregar)
    public Producto(String nombre, String tipo, double precio, int cantidadInventario) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
        this.cantidadInventario = cantidadInventario;
    }

    // Constructor con id (para editar)
    public Producto(int idProducto, String nombre, String tipo, double precio, int cantidadInventario) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
        this.cantidadInventario = cantidadInventario;
    }

    // Getters
    public int getIdProducto() { return idProducto; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public double getPrecio() { return precio; }
    public int getCantidadInventario() { return cantidadInventario; }

    // Setters
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setCantidadInventario(int cantidadInventario) { this.cantidadInventario = cantidadInventario; }
}

