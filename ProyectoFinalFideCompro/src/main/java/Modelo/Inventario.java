/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author Allan
 */

import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private List<Producto> productos;

    public Inventario() {
        productos = new ArrayList<>();
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }

    public void listarProductos() {
        productos.forEach(p -> System.out.println(p.getNombre() + " - Cantidad: " + p.getCantidadInventario()));
    }

    public Producto buscarProducto(int idProducto) {
        return productos.stream()
                .filter(p -> p.getIdProducto() == idProducto)
                .findFirst()
                .orElse(null);
    }

    public void actualizarCantidad(int idProducto, int cantidad) {
        Producto p = buscarProducto(idProducto);
        if (p != null) {
            p.setCantidadInventario(cantidad);
        }
    }
}
