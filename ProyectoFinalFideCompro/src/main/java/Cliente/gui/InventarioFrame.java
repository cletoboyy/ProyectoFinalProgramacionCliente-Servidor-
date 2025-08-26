/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Cliente.gui;

/**
 *
 * @author Allan
 */

import Cliente.ClienteSocket;
import Modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import java.awt.*;

public class InventarioFrame extends JFrame {
    private JTable tablaInventario;
    private DefaultTableModel modeloTabla;
    private JButton btnActualizarStock, btnAgregarStock, btnGenerarReporte, btnVolver;
    private ClienteSocket clienteSocket;

    public InventarioFrame(ClienteSocket clienteSocket) {
        this.clienteSocket = clienteSocket;

        setTitle("Gestión de Inventario");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Producto", "Tipo", "Precio", "Stock Actual", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        tablaInventario = new JTable(modeloTabla);
        tablaInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventario.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tablaInventario);

        btnActualizarStock = new JButton("Actualizar Stock");
        btnAgregarStock = new JButton("Agregar Stock");
        btnGenerarReporte = new JButton("Generar Reporte");
        btnVolver = new JButton("Volver al Menú");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnActualizarStock);
        panelBotones.add(btnAgregarStock);
        panelBotones.add(btnGenerarReporte);
        panelBotones.add(btnVolver);

        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarInventario();
        configurarEventos();
        
        // Hacer el frame visible
        setVisible(true);
    }

    private void configurarEventos() {
        btnActualizarStock.addActionListener(e -> actualizarStock());
        btnAgregarStock.addActionListener(e -> agregarStock());
        btnGenerarReporte.addActionListener(e -> generarReporte());
        
        btnVolver.addActionListener(e -> {
            this.dispose(); // Cerrar este frame
        });
    }

    private void cargarInventario() {
        try {
            clienteSocket.enviarMensaje("LISTAR_PRODUCTOS");
            String datos = clienteSocket.recibirMensaje();
            modeloTabla.setRowCount(0);
            
            if(datos != null && !datos.startsWith("ERROR") && !datos.isEmpty()){
                String[] filas = datos.split("\n");
                for(String fila : filas){
                    if(!fila.trim().isEmpty()){
                        String[] columnas = fila.split(";");
                        if(columnas.length >= 5){
                            try {
                                int id = Integer.parseInt(columnas[0].trim());
                                String nombre = columnas[1].trim();
                                String tipo = columnas[2].trim();
                                double precio = Double.parseDouble(columnas[3].trim());
                                int stock = Integer.parseInt(columnas[4].trim());
                                
                                String estado = obtenerEstadoStock(stock);
                                
                                modeloTabla.addRow(new Object[]{id, nombre, tipo, precio, stock, estado});
                            } catch (NumberFormatException e) {
                                System.err.println("Error al parsear datos de producto: " + fila);
                            }
                        }
                    }
                }
                System.out.println("Inventario cargado: " + modeloTabla.getRowCount() + " productos");
            } else {
                System.out.println("No hay productos registrados o error en la respuesta: " + datos);
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this, "Error al cargar inventario: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private String obtenerEstadoStock(int stock) {
        if(stock <= 0) return "SIN STOCK";
        if(stock <= 5) return "STOCK BAJO";
        if(stock <= 20) return "STOCK MEDIO";
        return "STOCK ALTO";
    }

    private void actualizarStock() {
        int fila = tablaInventario.getSelectedRow();
        if(fila == -1){
            JOptionPane.showMessageDialog(this, "Seleccione un producto para actualizar");
            return;
        }

        String idProducto = modeloTabla.getValueAt(fila, 0).toString();
        String nombreProducto = modeloTabla.getValueAt(fila, 1).toString();
        int stockActual = (Integer) modeloTabla.getValueAt(fila, 4);

        String nuevoStockStr = JOptionPane.showInputDialog(this, 
            "Nuevo stock para " + nombreProducto + " (actual: " + stockActual + "):");
        
        if(nuevoStockStr != null && !nuevoStockStr.trim().isEmpty()){
            try {
                int nuevoStock = Integer.parseInt(nuevoStockStr);
                if(nuevoStock < 0){
                    JOptionPane.showMessageDialog(this, "El stock no puede ser negativo");
                    return;
                }

                // Enviar comando al servidor para actualizar el stock
                String mensaje = "ACTUALIZAR_STOCK;" + idProducto + ";" + nuevoStock;
                try {
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    
                    if("OK".equalsIgnoreCase(respuesta)){
                        // Actualizar la tabla localmente
                        modeloTabla.setValueAt(nuevoStock, fila, 4);
                        modeloTabla.setValueAt(obtenerEstadoStock(nuevoStock), fila, 5);
                        JOptionPane.showMessageDialog(this, "Stock actualizado correctamente");
                    } else {
                        JOptionPane.showMessageDialog(this, "Error al actualizar stock: " + respuesta);
                    }
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
                }
                
            } catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "Stock inválido");
            }
        }
    }

    private void agregarStock() {
        int fila = tablaInventario.getSelectedRow();
        if(fila == -1){
            JOptionPane.showMessageDialog(this, "Seleccione un producto para agregar stock");
            return;
        }

        String idProducto = modeloTabla.getValueAt(fila, 0).toString();
        String nombreProducto = modeloTabla.getValueAt(fila, 1).toString();
        int stockActual = (Integer) modeloTabla.getValueAt(fila, 4);

        String cantidadStr = JOptionPane.showInputDialog(this, 
            "Cantidad a agregar para " + nombreProducto + " (stock actual: " + stockActual + "):");
        
        if(cantidadStr != null && !cantidadStr.trim().isEmpty()){
            try {
                int cantidad = Integer.parseInt(cantidadStr);
                if(cantidad <= 0){
                    JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0");
                    return;
                }

                int nuevoStock = stockActual + cantidad;
                
                // Enviar comando al servidor para actualizar el stock
                String mensaje = "ACTUALIZAR_STOCK;" + idProducto + ";" + nuevoStock;
                try {
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    
                    if("OK".equalsIgnoreCase(respuesta)){
                        // Actualizar la tabla localmente
                        modeloTabla.setValueAt(nuevoStock, fila, 4);
                        modeloTabla.setValueAt(obtenerEstadoStock(nuevoStock), fila, 5);
                        JOptionPane.showMessageDialog(this, "Stock agregado correctamente");
                    } else {
                        JOptionPane.showMessageDialog(this, "Error al agregar stock: " + respuesta);
                    }
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
                }
                
            } catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
            }
        }
    }

    private void generarReporte() {
        StringBuilder reporte = new StringBuilder();
        reporte.append("REPORTE DE INVENTARIO\n");
        reporte.append("=====================\n\n");
        
        int totalProductos = modeloTabla.getRowCount();
        int sinStock = 0;
        int stockBajo = 0;
        int stockMedio = 0;
        int stockAlto = 0;
        double valorTotal = 0.0;

        for(int i = 0; i < totalProductos; i++){
            int stock = (Integer) modeloTabla.getValueAt(i, 4);
            double precio = (Double) modeloTabla.getValueAt(i, 3);
            String estado = (String) modeloTabla.getValueAt(i, 5);
            
            valorTotal += stock * precio;
            
            switch(estado){
                case "SIN STOCK": sinStock++; break;
                case "STOCK BAJO": stockBajo++; break;
                case "STOCK MEDIO": stockMedio++; break;
                case "STOCK ALTO": stockAlto++; break;
            }
        }

        reporte.append("Total de productos: ").append(totalProductos).append("\n");
        reporte.append("Sin stock: ").append(sinStock).append("\n");
        reporte.append("Stock bajo (≤5): ").append(stockBajo).append("\n");
        reporte.append("Stock medio (6-20): ").append(stockMedio).append("\n");
        reporte.append("Stock alto (>20): ").append(stockAlto).append("\n");
        reporte.append("Valor total del inventario: $").append(String.format("%.2f", valorTotal)).append("\n\n");
        
        reporte.append("PRODUCTOS SIN STOCK:\n");
        reporte.append("--------------------\n");
        for(int i = 0; i < totalProductos; i++){
            String estado = (String) modeloTabla.getValueAt(i, 5);
            if("SIN STOCK".equals(estado)){
                String nombre = (String) modeloTabla.getValueAt(i, 1);
                reporte.append("- ").append(nombre).append("\n");
            }
        }

        JTextArea textArea = new JTextArea(reporte.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 500));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Reporte de Inventario", JOptionPane.INFORMATION_MESSAGE);
    }
}
