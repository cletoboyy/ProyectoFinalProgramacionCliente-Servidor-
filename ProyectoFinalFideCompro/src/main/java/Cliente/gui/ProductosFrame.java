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
import java.util.*;

public class ProductosFrame extends JFrame {
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar, btnEditar, btnEliminar;
    private ClienteSocket clienteSocket;

    public ProductosFrame(ClienteSocket clienteSocket) {
        this.clienteSocket = clienteSocket;

        setTitle("Gestión de Productos");
        setSize(700,400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(new Object[]{"ID","Nombre","Tipo","Precio","Cantidad"},0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tablaProductos);

        btnAgregar = new JButton("Agregar");
        btnEditar = new JButton("Editar");
        btnEliminar = new JButton("Eliminar");
        JButton btnVolver = new JButton("Volver al Menú");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnAgregar);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVolver);

        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarProductos();
        
        // Hacer el frame visible
        setVisible(true);

        // ----------------- ACCIONES BOTONES -----------------
        btnAgregar.addActionListener(e -> {
            JTextField txtNombre = new JTextField();
            JTextField txtTipo = new JTextField();
            JTextField txtPrecio = new JTextField();
            JTextField txtCantidad = new JTextField();
            Object[] campos = {"Nombre:", txtNombre,"Tipo:", txtTipo,"Precio:", txtPrecio,"Cantidad:", txtCantidad};

            int opcion = JOptionPane.showConfirmDialog(this, campos, "Agregar Producto", JOptionPane.OK_CANCEL_OPTION);
            if(opcion == JOptionPane.OK_OPTION){
                String mensaje = "AGREGAR_PRODUCTO;" + txtNombre.getText() + ";" + txtTipo.getText() + ";" + txtPrecio.getText() + ";" + txtCantidad.getText();
                try{
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    if("OK".equalsIgnoreCase(respuesta)){
                        JOptionPane.showMessageDialog(this,"Producto agregado correctamente");
                        cargarProductos();
                    } else {
                        JOptionPane.showMessageDialog(this,"Error al agregar producto");
                    }
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(this,"Error de comunicación: "+ex.getMessage());
                }
            }
        });

        btnEditar.addActionListener(e -> {
            int fila = tablaProductos.getSelectedRow();
            if(fila == -1){
                JOptionPane.showMessageDialog(this,"Seleccione un producto para editar");
                return;
            }
            String id = modeloTabla.getValueAt(fila,0).toString();
            JTextField txtNombre = new JTextField(modeloTabla.getValueAt(fila,1).toString());
            JTextField txtTipo = new JTextField(modeloTabla.getValueAt(fila,2).toString());
            JTextField txtPrecio = new JTextField(modeloTabla.getValueAt(fila,3).toString());
            JTextField txtCantidad = new JTextField(modeloTabla.getValueAt(fila,4).toString());
            Object[] campos = {"Nombre:", txtNombre,"Tipo:", txtTipo,"Precio:", txtPrecio,"Cantidad:", txtCantidad};

            int opcion = JOptionPane.showConfirmDialog(this, campos, "Editar Producto", JOptionPane.OK_CANCEL_OPTION);
            if(opcion == JOptionPane.OK_OPTION){
                String mensaje = "EDITAR_PRODUCTO;" + id + ";" + txtNombre.getText() + ";" + txtTipo.getText() + ";" + txtPrecio.getText() + ";" + txtCantidad.getText();
                try{
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    if("OK".equalsIgnoreCase(respuesta)){
                        JOptionPane.showMessageDialog(this,"Producto editado correctamente");
                        cargarProductos();
                    } else {
                        JOptionPane.showMessageDialog(this,"Error al editar producto");
                    }
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(this,"Error de comunicación: "+ex.getMessage());
                }
            }
        });

        btnEliminar.addActionListener(e -> {
            int fila = tablaProductos.getSelectedRow();
            if(fila == -1){
                JOptionPane.showMessageDialog(this,"Seleccione un producto para eliminar");
                return;
            }
            String id = modeloTabla.getValueAt(fila,0).toString();
            int confirm = JOptionPane.showConfirmDialog(this,"¿Seguro que desea eliminar este producto?","Confirmar",JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION){
                String mensaje = "ELIMINAR_PRODUCTO;" + id;
                try{
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    if("OK".equalsIgnoreCase(respuesta)){
                        JOptionPane.showMessageDialog(this,"Producto eliminado correctamente");
                        cargarProductos();
                    } else {
                        JOptionPane.showMessageDialog(this,"Error al eliminar producto");
                    }
                }catch(Exception ex){
                    JOptionPane.showMessageDialog(this,"Error de comunicación: "+ex.getMessage());
                }
            }
        });

        btnVolver.addActionListener(e -> {
            this.dispose(); // Cerrar este frame
        });
    }

    private void cargarProductos(){
        try{
            System.out.println("Solicitando lista de productos...");
            clienteSocket.enviarMensaje("LISTAR_PRODUCTOS");
            String datos = clienteSocket.recibirMensaje();
            System.out.println("Datos recibidos de productos: [" + datos + "]");
            
            modeloTabla.setRowCount(0);
            
            if(datos != null && !datos.startsWith("ERROR") && !datos.isEmpty()){
                String[] filas = datos.split("\n");
                System.out.println("Procesando " + filas.length + " filas de productos");
                
                for(String fila: filas){
                    if(!fila.trim().isEmpty()){
                        String[] columnas = fila.split(";");
                        System.out.println("Columnas en fila: " + columnas.length + " - " + fila);
                        
                        if(columnas.length >= 5){
                            try {
                                int id = Integer.parseInt(columnas[0].trim());
                                String nombre = columnas[1].trim();
                                String tipo = columnas[2].trim();
                                double precio = Double.parseDouble(columnas[3].trim());
                                int cantidad = Integer.parseInt(columnas[4].trim());
                                
                                modeloTabla.addRow(new Object[]{id, nombre, tipo, precio, cantidad});
                                System.out.println("Producto agregado: ID=" + id + ", Nombre=" + nombre);
                            } catch (NumberFormatException e) {
                                System.err.println("Error al parsear datos de producto: " + fila + " - " + e.getMessage());
                            }
                        } else {
                            System.err.println("Fila de producto con columnas insuficientes: " + fila);
                        }
                    }
                }
                System.out.println("Productos cargados: " + modeloTabla.getRowCount() + " registros");
            } else {
                System.out.println("No hay productos registrados o error en la respuesta: " + datos);
            }
        }catch(Exception ex){
            System.err.println("Error al cargar productos: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,"Error al cargar productos: "+ex.getMessage());
        }
    }
}
