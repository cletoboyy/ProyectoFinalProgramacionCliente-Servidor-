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
import Modelo.cliente;
import Modelo.Producto;
import Modelo.Factura;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import java.awt.*;
import java.util.*;

public class FacturasFrame extends JFrame {
    private JTable tablaFacturas;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar;
    private ClienteSocket clienteSocket;

    public FacturasFrame(ClienteSocket clienteSocket) {
        this.clienteSocket = clienteSocket;

        setTitle("Gestión de Facturas");
        setSize(700,400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(new Object[]{"ID","ID Cliente","Cliente","Fecha","Total"},0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        tablaFacturas = new JTable(modeloTabla);
        tablaFacturas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaFacturas.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tablaFacturas);

        btnAgregar = new JButton("Agregar Factura");
        JButton btnVerDetalles = new JButton("Ver Detalles");
        JButton btnEditar = new JButton("Editar Factura");
        JButton btnEliminar = new JButton("Eliminar Factura");
        JButton btnVolver = new JButton("Volver al Menú");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnAgregar);
        panelBotones.add(btnVerDetalles);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVolver);

        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarFacturas();
        
        // Hacer el frame visible
        setVisible(true);

        btnAgregar.addActionListener(e -> {
            crearFacturaCompleta();
        });

        btnVerDetalles.addActionListener(e -> {
            int fila = tablaFacturas.getSelectedRow();
            if(fila == -1){
                JOptionPane.showMessageDialog(this,"Seleccione una factura para ver detalles");
                return;
            }
            String idFactura = modeloTabla.getValueAt(fila,0).toString();
            try{
                System.out.println("Solicitando detalles para factura ID: " + idFactura);
                clienteSocket.enviarMensaje("OBTENER_DETALLES_FACTURA;" + idFactura);
                String detalles = clienteSocket.recibirMensaje();
                System.out.println("Respuesta recibida: [" + detalles + "]");
                
                if(detalles != null && !detalles.startsWith("ERROR") && !detalles.trim().isEmpty()){
                    mostrarDetallesFactura(detalles, idFactura);
                } else {
                    // Si no hay detalles, mostrar mensaje informativo
                    if(detalles != null && detalles.startsWith("ERROR;No se encontraron detalles")){
                        JOptionPane.showMessageDialog(this, 
                            "Esta factura no tiene productos asociados.\n" +
                            "Es una factura de solo encabezado sin detalles.", 
                            "Sin Detalles", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,"Error al obtener detalles de la factura: " + detalles);
                    }
                }
            }catch(Exception ex){
                System.err.println("Error al obtener detalles: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,"Error de comunicación: "+ex.getMessage());
            }
        });

        btnEditar.addActionListener(e -> {
            int fila = tablaFacturas.getSelectedRow();
            if(fila == -1){
                JOptionPane.showMessageDialog(this,"Seleccione una factura para editar");
                return;
            }
            String idFactura = modeloTabla.getValueAt(fila,0).toString();
            editarFactura(idFactura);
        });

        btnEliminar.addActionListener(e -> {
            int fila = tablaFacturas.getSelectedRow();
            if(fila == -1){
                JOptionPane.showMessageDialog(this,"Seleccione una factura para eliminar");
                return;
            }
            String idFactura = modeloTabla.getValueAt(fila,0).toString();
            String nombreCliente = modeloTabla.getValueAt(fila,2).toString();
            
            int confirmacion = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro que desea eliminar la factura #" + idFactura + " del cliente " + nombreCliente + "?\n" +
                "Esta acción no se puede deshacer.", 
                "Confirmar Eliminación", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);
            
            if(confirmacion == JOptionPane.YES_OPTION){
                eliminarFactura(idFactura);
            }
        });



        btnVolver.addActionListener(e -> {
            this.dispose(); // Cerrar este frame
        });
    }

    private void mostrarDetallesFactura(String detalles, String idFactura) {
        StringBuilder sb = new StringBuilder();
        sb.append("Detalles de la Factura #").append(idFactura).append("\n\n");
        
        String[] filas = detalles.split("\n");
        if(filas.length == 0 || (filas.length == 1 && filas[0].trim().isEmpty())) {
            sb.append("Esta factura no tiene productos asociados.\n");
            sb.append("Es una factura de solo encabezado.\n\n");
            sb.append("Total de la factura: $").append(modeloTabla.getValueAt(tablaFacturas.getSelectedRow(), 4));
        } else {
            sb.append("Producto\t\tCantidad\tSubtotal\n");
            sb.append("----------------------------------------\n");
            
            double total = 0;
            for(String fila : filas){
                if(!fila.trim().isEmpty()) {
                    String[] columnas = fila.split(";");
                    if(columnas.length >= 4){
                        try {
                            String producto = columnas[1];
                            String cantidad = columnas[2];
                            String subtotal = columnas[3];
                            total += Double.parseDouble(subtotal);
                            
                            sb.append(producto).append("\t\t")
                              .append(cantidad).append("\t\t")
                              .append("$").append(subtotal).append("\n");
                        } catch (NumberFormatException e) {
                            System.err.println("Error al parsear subtotal: " + fila);
                        }
                    }
                }
            }
            sb.append("----------------------------------------\n");
            sb.append("TOTAL: $").append(String.format("%.2f", total));
        }
        
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Detalles de Factura", JOptionPane.INFORMATION_MESSAGE);
    }

    private void crearFacturaCompleta() {
        try {
            // Obtener clientes
            clienteSocket.enviarMensaje("LISTAR_CLIENTES");
            String datosClientes = clienteSocket.recibirMensaje();
            
            if(datosClientes == null || datosClientes.startsWith("ERROR") || datosClientes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay clientes registrados. Debe crear clientes primero.");
                return;
            }
            
            // Obtener productos
            clienteSocket.enviarMensaje("LISTAR_PRODUCTOS");
            String datosProductos = clienteSocket.recibirMensaje();
            
            if(datosProductos == null || datosProductos.startsWith("ERROR") || datosProductos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay productos registrados. Debe crear productos primero.");
                return;
            }
            
            // Crear ventana de facturación
            JDialog dialog = new JDialog(this, "Crear Factura", true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());
            
            // Panel superior - Selección de cliente
            JPanel panelCliente = new JPanel(new FlowLayout());
            panelCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
            
            String[] filasClientes = datosClientes.split("\n");
            String[] opcionesClientes = new String[filasClientes.length];
            for(int i = 0; i < filasClientes.length; i++) {
                String[] columnas = filasClientes[i].split(";");
                if(columnas.length >= 2) {
                    opcionesClientes[i] = columnas[0] + " - " + columnas[1]; // ID - Nombre
                }
            }
            JComboBox<String> comboClientes = new JComboBox<>(opcionesClientes);
            panelCliente.add(new JLabel("Cliente:"));
            panelCliente.add(comboClientes);
            
            // Panel central - Tabla de productos
            JPanel panelProductos = new JPanel(new BorderLayout());
            panelProductos.setBorder(BorderFactory.createTitledBorder("Productos"));
            
            DefaultTableModel modeloProductos = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Tipo", "Precio", "Stock", "Cantidad", "Subtotal"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 5; // Solo la columna de cantidad es editable
                }
            };
            
            JTable tablaProductos = new JTable(modeloProductos);
            JScrollPane scrollProductos = new JScrollPane(tablaProductos);
            
            // Cargar productos en la tabla
            String[] filasProductos = datosProductos.split("\n");
            for(String fila : filasProductos) {
                if(!fila.trim().isEmpty()) {
                    String[] columnas = fila.split(";");
                    if(columnas.length >= 5) {
                        int id = Integer.parseInt(columnas[0].trim());
                        String nombre = columnas[1].trim();
                        String tipo = columnas[2].trim();
                        double precio = Double.parseDouble(columnas[3].trim());
                        int stock = Integer.parseInt(columnas[4].trim());
                        
                        modeloProductos.addRow(new Object[]{id, nombre, tipo, precio, stock, 0, 0.0});
                    }
                }
            }
            
            // Panel de botones para productos
            JPanel panelBotonesProductos = new JPanel();
            JButton btnAgregarProducto = new JButton("Agregar Producto");
            JButton btnQuitarProducto = new JButton("Quitar Producto");
            panelBotonesProductos.add(btnAgregarProducto);
            panelBotonesProductos.add(btnQuitarProducto);
            
            panelProductos.add(scrollProductos, BorderLayout.CENTER);
            panelProductos.add(panelBotonesProductos, BorderLayout.SOUTH);
            
            // Panel inferior - Total y botones
            JPanel panelInferior = new JPanel(new BorderLayout());
            JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JLabel lblTotal = new JLabel("Total: $0.00");
            lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
            panelTotal.add(lblTotal);
            
            JPanel panelBotones = new JPanel();
            JButton btnCrear = new JButton("Crear Factura");
            JButton btnCancelar = new JButton("Cancelar");
            panelBotones.add(btnCrear);
            panelBotones.add(btnCancelar);
            
            panelInferior.add(panelTotal, BorderLayout.NORTH);
            panelInferior.add(panelBotones, BorderLayout.SOUTH);
            
            // Agregar componentes al diálogo
            dialog.add(panelCliente, BorderLayout.NORTH);
            dialog.add(panelProductos, BorderLayout.CENTER);
            dialog.add(panelInferior, BorderLayout.SOUTH);
            
            // Eventos
            btnAgregarProducto.addActionListener(e -> {
                int fila = tablaProductos.getSelectedRow();
                if(fila == -1) {
                    JOptionPane.showMessageDialog(dialog, "Seleccione un producto");
                    return;
                }
                
                String cantidadStr = JOptionPane.showInputDialog(dialog, "Cantidad:");
                if(cantidadStr != null && !cantidadStr.trim().isEmpty()) {
                    try {
                        int cantidad = Integer.parseInt(cantidadStr);
                        int stock = (Integer) modeloProductos.getValueAt(fila, 4);
                        
                        if(cantidad <= 0) {
                            JOptionPane.showMessageDialog(dialog, "La cantidad debe ser mayor a 0");
                            return;
                        }
                        
                        if(cantidad > stock) {
                            JOptionPane.showMessageDialog(dialog, "No hay suficiente stock. Disponible: " + stock);
                            return;
                        }
                        
                        double precio = (Double) modeloProductos.getValueAt(fila, 3);
                        double subtotal = cantidad * precio;
                        
                        modeloProductos.setValueAt(cantidad, fila, 5);
                        modeloProductos.setValueAt(subtotal, fila, 6);
                        
                        actualizarTotal(modeloProductos, lblTotal);
                        
                    } catch(NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Cantidad inválida");
                    }
                }
            });
            
            btnQuitarProducto.addActionListener(e -> {
                int fila = tablaProductos.getSelectedRow();
                if(fila != -1) {
                    modeloProductos.setValueAt(0, fila, 5);
                    modeloProductos.setValueAt(0.0, fila, 6);
                    actualizarTotal(modeloProductos, lblTotal);
                }
            });
            
            btnCrear.addActionListener(e -> {
                // Verificar que hay productos seleccionados
                boolean hayProductos = false;
                for(int i = 0; i < modeloProductos.getRowCount(); i++) {
                    int cantidad = (Integer) modeloProductos.getValueAt(i, 5);
                    if(cantidad > 0) {
                        hayProductos = true;
                        break;
                    }
                }
                
                if(!hayProductos) {
                    JOptionPane.showMessageDialog(dialog, "Debe seleccionar al menos un producto");
                    return;
                }
                
                // Crear la factura
                String clienteSeleccionado = comboClientes.getSelectedItem().toString();
                String idCliente = clienteSeleccionado.split(" - ")[0];
                double total = Double.parseDouble(lblTotal.getText().replace("Total: $", ""));
                
                // Crear factura con productos
                crearFacturaConProductos(idCliente, total, modeloProductos);
                dialog.dispose();
            });
            
            btnCancelar.addActionListener(e -> dialog.dispose());
            
            dialog.setVisible(true);
            
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al crear factura: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void actualizarTotal(DefaultTableModel modelo, JLabel lblTotal) {
        double total = 0.0;
        for(int i = 0; i < modelo.getRowCount(); i++) {
            Double subtotal = (Double) modelo.getValueAt(i, 6);
            if(subtotal != null) {
                total += subtotal;
            }
        }
        lblTotal.setText(String.format("Total: $%.2f", total));
    }
    
    private void crearFacturaConProductos(String idCliente, double total, DefaultTableModel modeloProductos) {
        try {
            // Crear la factura base
            String mensaje = "AGREGAR_FACTURA;" + idCliente + ";" + total;
            clienteSocket.enviarMensaje(mensaje);
            String respuesta = clienteSocket.recibirMensaje();
            
            if("OK".equalsIgnoreCase(respuesta)) {
                // Obtener el ID de la factura creada (asumiendo que es el último)
                clienteSocket.enviarMensaje("LISTAR_FACTURAS");
                String datosFacturas = clienteSocket.recibirMensaje();
                String[] filas = datosFacturas.split("\n");
                String idFactura = filas[0].split(";")[0]; // La primera factura es la más reciente
                
                // Agregar productos a la factura
                boolean exito = true;
                for(int i = 0; i < modeloProductos.getRowCount(); i++) {
                    int cantidad = (Integer) modeloProductos.getValueAt(i, 5);
                    if(cantidad > 0) {
                        int idProducto = (Integer) modeloProductos.getValueAt(i, 0);
                        double subtotal = (Double) modeloProductos.getValueAt(i, 6);
                        
                        String mensajeDetalle = "AGREGAR_DETALLE_FACTURA;" + idFactura + ";" + idProducto + ";" + cantidad + ";" + subtotal;
                        clienteSocket.enviarMensaje(mensajeDetalle);
                        String respuestaDetalle = clienteSocket.recibirMensaje();
                        
                        if(!"OK".equalsIgnoreCase(respuestaDetalle)) {
                            exito = false;
                            break;
                        }
                    }
                }
                
                if(exito) {
                    JOptionPane.showMessageDialog(this, "Factura creada correctamente con productos");
                    cargarFacturas();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al agregar productos a la factura");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Error al crear factura: " + respuesta);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
        }
    }

    private void editarFactura(String idFactura) {
        try {
            // Obtener detalles actuales de la factura
            clienteSocket.enviarMensaje("OBTENER_DETALLES_FACTURA;" + idFactura);
            String detallesActuales = clienteSocket.recibirMensaje();
            
            // Obtener clientes disponibles
            clienteSocket.enviarMensaje("LISTAR_CLIENTES");
            String datosClientes = clienteSocket.recibirMensaje();
            
            if(datosClientes == null || datosClientes.startsWith("ERROR") || datosClientes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay clientes registrados.");
                return;
            }
            
            // Obtener productos disponibles
            clienteSocket.enviarMensaje("LISTAR_PRODUCTOS");
            String datosProductos = clienteSocket.recibirMensaje();
            
            if(datosProductos == null || datosProductos.startsWith("ERROR") || datosProductos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay productos registrados.");
                return;
            }
            
            // Crear ventana de edición
            JDialog dialog = new JDialog(this, "Editar Factura #" + idFactura, true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());
            
            // Panel superior - Selección de cliente
            JPanel panelCliente = new JPanel(new FlowLayout());
            panelCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
            
            String[] filasClientes = datosClientes.split("\n");
            String[] opcionesClientes = new String[filasClientes.length];
            for(int i = 0; i < filasClientes.length; i++) {
                String[] columnas = filasClientes[i].split(";");
                if(columnas.length >= 2) {
                    opcionesClientes[i] = columnas[0] + " - " + columnas[1]; // ID - Nombre
                }
            }
            JComboBox<String> comboClientes = new JComboBox<>(opcionesClientes);
            panelCliente.add(new JLabel("Cliente:"));
            panelCliente.add(comboClientes);
            
            // Panel central - Tabla de productos
            JPanel panelProductos = new JPanel(new BorderLayout());
            panelProductos.setBorder(BorderFactory.createTitledBorder("Productos"));
            
            DefaultTableModel modeloProductos = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Tipo", "Precio", "Stock", "Cantidad", "Subtotal"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 5; // Solo la columna de cantidad es editable
                }
            };
            
            JTable tablaProductos = new JTable(modeloProductos);
            JScrollPane scrollProductos = new JScrollPane(tablaProductos);
            
            // Cargar productos en la tabla
            String[] filasProductos = datosProductos.split("\n");
            for(String fila : filasProductos) {
                if(!fila.trim().isEmpty()) {
                    String[] columnas = fila.split(";");
                    if(columnas.length >= 5) {
                        int id = Integer.parseInt(columnas[0].trim());
                        String nombre = columnas[1].trim();
                        String tipo = columnas[2].trim();
                        double precio = Double.parseDouble(columnas[3].trim());
                        int stock = Integer.parseInt(columnas[4].trim());
                        
                        // Verificar si este producto ya está en la factura
                        int cantidadActual = 0;
                        if(detallesActuales != null && !detallesActuales.startsWith("ERROR") && !detallesActuales.isEmpty()) {
                            String[] filasDetalles = detallesActuales.split("\n");
                            for(String filaDetalle : filasDetalles) {
                                if(!filaDetalle.trim().isEmpty()) {
                                    String[] columnasDetalle = filaDetalle.split(";");
                                    if(columnasDetalle.length >= 4) {
                                        String nombreProducto = columnasDetalle[1];
                                        if(nombreProducto.equals(nombre)) {
                                            cantidadActual = Integer.parseInt(columnasDetalle[2]);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        
                        double subtotal = cantidadActual * precio;
                        modeloProductos.addRow(new Object[]{id, nombre, tipo, precio, stock, cantidadActual, subtotal});
                    }
                }
            }
            
            // Panel de botones para productos
            JPanel panelBotonesProductos = new JPanel();
            JButton btnAgregarProducto = new JButton("Agregar/Modificar Producto");
            JButton btnQuitarProducto = new JButton("Quitar Producto");
            panelBotonesProductos.add(btnAgregarProducto);
            panelBotonesProductos.add(btnQuitarProducto);
            
            panelProductos.add(scrollProductos, BorderLayout.CENTER);
            panelProductos.add(panelBotonesProductos, BorderLayout.SOUTH);
            
            // Panel inferior - Total y botones
            JPanel panelInferior = new JPanel(new BorderLayout());
            JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JLabel lblTotal = new JLabel("Total: $0.00");
            lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
            panelTotal.add(lblTotal);
            
            JPanel panelBotones = new JPanel();
            JButton btnGuardar = new JButton("Guardar Cambios");
            JButton btnCancelar = new JButton("Cancelar");
            panelBotones.add(btnGuardar);
            panelBotones.add(btnCancelar);
            
            panelInferior.add(panelTotal, BorderLayout.NORTH);
            panelInferior.add(panelBotones, BorderLayout.SOUTH);
            
            // Agregar componentes al diálogo
            dialog.add(panelCliente, BorderLayout.NORTH);
            dialog.add(panelProductos, BorderLayout.CENTER);
            dialog.add(panelInferior, BorderLayout.SOUTH);
            
            // Calcular total inicial
            actualizarTotal(modeloProductos, lblTotal);
            
            // Eventos
            btnAgregarProducto.addActionListener(e -> {
                int fila = tablaProductos.getSelectedRow();
                if(fila == -1) {
                    JOptionPane.showMessageDialog(dialog, "Seleccione un producto");
                    return;
                }
                
                String cantidadStr = JOptionPane.showInputDialog(dialog, "Cantidad:");
                if(cantidadStr != null && !cantidadStr.trim().isEmpty()) {
                    try {
                        int cantidad = Integer.parseInt(cantidadStr);
                        int stock = (Integer) modeloProductos.getValueAt(fila, 4);
                        
                        if(cantidad < 0) {
                            JOptionPane.showMessageDialog(dialog, "La cantidad no puede ser negativa");
                            return;
                        }
                        
                        if(cantidad > stock) {
                            JOptionPane.showMessageDialog(dialog, "No hay suficiente stock. Disponible: " + stock);
                            return;
                        }
                        
                        double precio = (Double) modeloProductos.getValueAt(fila, 3);
                        double subtotal = cantidad * precio;
                        
                        modeloProductos.setValueAt(cantidad, fila, 5);
                        modeloProductos.setValueAt(subtotal, fila, 6);
                        
                        actualizarTotal(modeloProductos, lblTotal);
                        
                    } catch(NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Cantidad inválida");
                    }
                }
            });
            
            btnQuitarProducto.addActionListener(e -> {
                int fila = tablaProductos.getSelectedRow();
                if(fila != -1) {
                    modeloProductos.setValueAt(0, fila, 5);
                    modeloProductos.setValueAt(0.0, fila, 6);
                    actualizarTotal(modeloProductos, lblTotal);
                }
            });
            
            btnGuardar.addActionListener(e -> {
                // Verificar que hay productos seleccionados
                boolean hayProductos = false;
                for(int i = 0; i < modeloProductos.getRowCount(); i++) {
                    int cantidad = (Integer) modeloProductos.getValueAt(i, 5);
                    if(cantidad > 0) {
                        hayProductos = true;
                        break;
                    }
                }
                
                if(!hayProductos) {
                    JOptionPane.showMessageDialog(dialog, "Debe seleccionar al menos un producto");
                    return;
                }
                
                // Actualizar la factura
                String clienteSeleccionado = comboClientes.getSelectedItem().toString();
                String idCliente = clienteSeleccionado.split(" - ")[0];
                double total = Double.parseDouble(lblTotal.getText().replace("Total: $", ""));
                
                actualizarFactura(idFactura, idCliente, total, modeloProductos);
                dialog.dispose();
            });
            
            btnCancelar.addActionListener(e -> dialog.dispose());
            
            dialog.setVisible(true);
            
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al editar factura: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void actualizarFactura(String idFactura, String idCliente, double total, DefaultTableModel modeloProductos) {
        try {
            // Actualizar encabezado de la factura
            String mensaje = "ACTUALIZAR_FACTURA;" + idFactura + ";" + idCliente + ";" + total;
            clienteSocket.enviarMensaje(mensaje);
            String respuesta = clienteSocket.recibirMensaje();
            
            if("OK".equalsIgnoreCase(respuesta)) {
                // Eliminar detalles actuales
                String mensajeEliminar = "ELIMINAR_DETALLES_FACTURA;" + idFactura;
                clienteSocket.enviarMensaje(mensajeEliminar);
                clienteSocket.recibirMensaje(); // Ignorar respuesta
                
                // Agregar nuevos detalles
                boolean exito = true;
                for(int i = 0; i < modeloProductos.getRowCount(); i++) {
                    int cantidad = (Integer) modeloProductos.getValueAt(i, 5);
                    if(cantidad > 0) {
                        int idProducto = (Integer) modeloProductos.getValueAt(i, 0);
                        double subtotal = (Double) modeloProductos.getValueAt(i, 6);
                        
                        String mensajeDetalle = "AGREGAR_DETALLE_FACTURA;" + idFactura + ";" + idProducto + ";" + cantidad + ";" + subtotal;
                        clienteSocket.enviarMensaje(mensajeDetalle);
                        String respuestaDetalle = clienteSocket.recibirMensaje();
                        
                        if(!"OK".equalsIgnoreCase(respuestaDetalle)) {
                            exito = false;
                            break;
                        }
                    }
                }
                
                if(exito) {
                    JOptionPane.showMessageDialog(this, "Factura actualizada correctamente");
                    cargarFacturas();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al actualizar productos de la factura");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar factura: " + respuesta);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
        }
    }
    
    private void eliminarFactura(String idFactura) {
        try {
            String mensaje = "ELIMINAR_FACTURA;" + idFactura;
            clienteSocket.enviarMensaje(mensaje);
            String respuesta = clienteSocket.recibirMensaje();
            
            if("OK".equalsIgnoreCase(respuesta)) {
                JOptionPane.showMessageDialog(this, "Factura eliminada correctamente");
                cargarFacturas();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar factura: " + respuesta);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
        }
    }

    private void cargarFacturas(){
        try{
            System.out.println("Solicitando lista de facturas...");
            clienteSocket.enviarMensaje("LISTAR_FACTURAS");
            String datos = clienteSocket.recibirMensaje();
            System.out.println("Datos recibidos de facturas: [" + datos + "]");
            
            modeloTabla.setRowCount(0);
            
            if(datos != null && !datos.startsWith("ERROR") && !datos.isEmpty()){
                String[] filas = datos.split("\n");
                System.out.println("Procesando " + filas.length + " filas de facturas");
                
                for(String fila: filas){
                    if(!fila.trim().isEmpty()){
                        String[] columnas = fila.split(";");
                        System.out.println("Columnas en fila: " + columnas.length + " - " + fila);
                        
                        if(columnas.length >= 5){
                            try {
                                int id = Integer.parseInt(columnas[0].trim());
                                int idCliente = Integer.parseInt(columnas[1].trim());
                                String nombreCliente = columnas[2].trim();
                                String fecha = columnas[3].trim();
                                double total = Double.parseDouble(columnas[4].trim());
                                
                                modeloTabla.addRow(new Object[]{id, idCliente, nombreCliente, fecha, total});
                                System.out.println("Factura agregada: ID=" + id + ", Cliente=" + nombreCliente);
                            } catch (NumberFormatException e) {
                                System.err.println("Error al parsear datos de factura: " + fila + " - " + e.getMessage());
                            }
                        } else {
                            System.err.println("Fila de factura con columnas insuficientes: " + fila);
                        }
                    }
                }
                System.out.println("Facturas cargadas: " + modeloTabla.getRowCount() + " registros");
            } else {
                System.out.println("No hay facturas registradas o error en la respuesta: " + datos);
            }
        }catch(Exception ex){
            System.err.println("Error al cargar facturas: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,"Error al cargar facturas: "+ex.getMessage());
        }
    }
}
