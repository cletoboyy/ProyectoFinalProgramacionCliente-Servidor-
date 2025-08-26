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
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import java.awt.*;

public class ClientesFrame extends JFrame {

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private JButton btnAgregar, btnEditar, btnEliminar;
    private ClienteSocket clienteSocket;

    public ClientesFrame(ClienteSocket clienteSocket) {
        this.clienteSocket = clienteSocket;

        setTitle("Gestión de Clientes");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Cédula", "Dirección", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaClientes.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tablaClientes);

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

        // Cargar clientes al abrir
        cargarClientes();
        
        // Hacer el frame visible
        setVisible(true);

        // ------------------- BOTÓN AGREGAR -------------------
        btnAgregar.addActionListener(e -> {
            JTextField txtNombre = new JTextField();
            JTextField txtCedula = new JTextField();
            JTextField txtDireccion = new JTextField();
            JTextField txtTelefono = new JTextField();

            Object[] campos = {
                    "Nombre:", txtNombre,
                    "Cédula:", txtCedula,
                    "Dirección:", txtDireccion,
                    "Teléfono:", txtTelefono
            };

            int opcion = JOptionPane.showConfirmDialog(this, campos, "Agregar Cliente", JOptionPane.OK_CANCEL_OPTION);

            if (opcion == JOptionPane.OK_OPTION) {
                String nombre = txtNombre.getText().trim().replace(";", ",");
                String cedula = txtCedula.getText().trim().replace(";", ",");
                String direccion = txtDireccion.getText().trim().replace(";", ",");
                String telefono = txtTelefono.getText().trim().replace(";", ",");

                if(nombre.isEmpty() || cedula.isEmpty()) {
                    JOptionPane.showMessageDialog(this,"Nombre y Cédula son obligatorios");
                    return;
                }

                String mensaje = String.format("AGREGAR_CLIENTE;%s;%s;%s;%s", nombre, cedula, direccion, telefono);
                System.out.println("Enviando mensaje: " + mensaje);

                try {
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    System.out.println("Respuesta recibida: " + respuesta);
                    
                    if (respuesta != null && respuesta.equals("OK")) {
                        JOptionPane.showMessageDialog(this, "Cliente agregado correctamente");
                        cargarClientes(); // Actualiza la tabla
                    } else {
                        String errorMsg = (respuesta != null) ? respuesta : "Sin respuesta del servidor";
                        JOptionPane.showMessageDialog(this, "Error: " + errorMsg);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    System.err.println("Error al agregar cliente: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
                }
            }
        });

        // ------------------- BOTÓN EDITAR -------------------
        btnEditar.addActionListener(e -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente para editar");
                return;
            }

            String id = modeloTabla.getValueAt(fila, 0).toString();
            String nombreActual = modeloTabla.getValueAt(fila, 1).toString();
            String cedulaActual = modeloTabla.getValueAt(fila, 2).toString();
            String direccionActual = modeloTabla.getValueAt(fila, 3).toString();
            String telefonoActual = modeloTabla.getValueAt(fila, 4).toString();

            JTextField txtNombre = new JTextField(nombreActual);
            JTextField txtCedula = new JTextField(cedulaActual);
            JTextField txtDireccion = new JTextField(direccionActual);
            JTextField txtTelefono = new JTextField(telefonoActual);

            Object[] campos = {
                    "Nombre:", txtNombre,
                    "Cédula:", txtCedula,
                    "Dirección:", txtDireccion,
                    "Teléfono:", txtTelefono
            };

            int opcion = JOptionPane.showConfirmDialog(this, campos, "Editar Cliente", JOptionPane.OK_CANCEL_OPTION);

            if (opcion == JOptionPane.OK_OPTION) {
                String nombre = txtNombre.getText().trim().replace(";", "");
                String cedula = txtCedula.getText().trim().replace(";", "");
                String direccion = txtDireccion.getText().trim().replace(";", "");
                String telefono = txtTelefono.getText().trim().replace(";", "");

                if(nombre.isEmpty() || cedula.isEmpty()) {
                    JOptionPane.showMessageDialog(this,"Nombre y Cédula son obligatorios");
                    return;
                }

                String mensaje = String.format("EDITAR_CLIENTE;%s;%s;%s;%s;%s", id, nombre, cedula, direccion, telefono);

                try {
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    if (respuesta.equals("OK")) {
                        JOptionPane.showMessageDialog(this, "Cliente editado correctamente");
                        cargarClientes(); // Actualiza la tabla
                    } else {
                        JOptionPane.showMessageDialog(this, "Error: " + respuesta);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
                }
            }
        });

        // ------------------- BOTÓN ELIMINAR -------------------
        btnEliminar.addActionListener(e -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente para eliminar");
                return;
            }

            String id = modeloTabla.getValueAt(fila, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar este cliente?", "Confirmar", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String mensaje = "ELIMINAR_CLIENTE;" + id.trim();
                try {
                    clienteSocket.enviarMensaje(mensaje);
                    String respuesta = clienteSocket.recibirMensaje();
                    if (respuesta.equals("OK")) {
                        JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente");
                        cargarClientes(); // Actualiza la tabla
                    } else {
                        JOptionPane.showMessageDialog(this, "Error: " + respuesta);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error de comunicación: " + ex.getMessage());
                }
            }
        });

        btnVolver.addActionListener(e -> {
            this.dispose(); // Cerrar este frame
        });
    }

    // ------------------- MÉTODO PARA CARGAR CLIENTES -------------------
    private void cargarClientes() {
        try {
            System.out.println("Solicitando lista de clientes...");
            modeloTabla.setRowCount(0);
            
            clienteSocket.enviarMensaje("LISTAR_CLIENTES");
            String datos = clienteSocket.recibirMensaje();
            System.out.println("Datos recibidos de clientes: [" + datos + "]");
            
            // Verificar si la respuesta es válida
            if (datos == null) {
                System.err.println("Respuesta nula del servidor");
                JOptionPane.showMessageDialog(this, "Error: No se recibió respuesta del servidor");
                return;
            }
            
            datos = datos.trim();
            
            if (datos.isEmpty()) {
                System.out.println("No hay clientes registrados");
                return;
            }
            
            if (datos.startsWith("ERROR")) {
                System.err.println("Error del servidor: " + datos);
                JOptionPane.showMessageDialog(this, "Error del servidor: " + datos);
                return;
            }

            String[] filas = datos.split("\n");
            System.out.println("Procesando " + filas.length + " filas de clientes");
            
            for (String fila : filas) {
                if (fila.trim().isEmpty()) continue;
                
                String[] columnas = fila.split(";");
                System.out.println("Columnas en fila: " + columnas.length + " - " + fila);
                
                if (columnas.length == 5) {
                    try {
                        int id = Integer.parseInt(columnas[0].trim());
                        String nombre = columnas[1].trim();
                        String cedula = columnas[2].trim();
                        String direccion = columnas[3].trim();
                        String telefono = columnas[4].trim();
                        
                        modeloTabla.addRow(new Object[]{id, nombre, cedula, direccion, telefono});
                        System.out.println("Cliente agregado: ID=" + id + ", Nombre=" + nombre);
                    } catch (NumberFormatException e) {
                        System.err.println("Error al parsear datos de cliente: " + fila + " - " + e.getMessage());
                    }
                } else {
                    System.err.println("Fila ignorada por formato incorrecto: " + fila + " (columnas: " + columnas.length + ")");
                }
            }
            
            System.out.println("Clientes cargados exitosamente: " + modeloTabla.getRowCount() + " registros");
            
        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Error al cargar clientes: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + ex.getMessage());
        }
    }

}

