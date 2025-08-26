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
import java.util.Date;
import java.util.List;

public class Factura {
    private int idFactura;
    private cliente cliente;
    private List<DetalleFactura> productos;
    private Date fecha;
    private double total;

    public Factura() {
        productos = new ArrayList<>();
        fecha = new Date();
    }

    public Factura(int idFactura, cliente cliente) {
        this.idFactura = idFactura;
        this.cliente = cliente;
        this.productos = new ArrayList<>();
        this.fecha = new Date();
        this.total = 0.0;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public cliente getCliente() {
        return cliente;
    }

    public void setCliente(cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetalleFactura> getProductos() {
        return productos;
    }

    public void setProductos(List<DetalleFactura> productos) {
        this.productos = productos;
    }

    public Date getFecha() {
        return fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void agregarProducto(DetalleFactura detalle) {
        productos.add(detalle);
        calcularTotal();
    }

    public void calcularTotal() {
        total = productos.stream().mapToDouble(DetalleFactura::getSubtotal).sum();
    }

    public void exportarAFisico() {
        System.out.println("Factura exportada: Total $" + total);
    }
}
