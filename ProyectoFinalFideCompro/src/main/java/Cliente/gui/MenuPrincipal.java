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
import java.awt.*;

public class MenuPrincipal extends JFrame {
    private ClienteSocket cliente;

    public MenuPrincipal(ClienteSocket cliente) {
        this.cliente = cliente;

        setTitle("Menú Principal");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 10, 10));

        JButton btnGestionClientes = new JButton("Gestión de Clientes");
        JButton btnGestionProductos = new JButton("Gestión de Productos");
        JButton btnGestionFacturas = new JButton("Gestión de Facturas");
        JButton btnInventario = new JButton("Gestión de Inventario");
        JButton btnSalir = new JButton("Salir");

        panel.add(btnGestionClientes);
        panel.add(btnGestionProductos);
        panel.add(btnGestionFacturas);
        panel.add(btnInventario);
        panel.add(btnSalir);

        add(panel);

        // Eventos
        btnGestionClientes.addActionListener(e -> {
            new ClientesFrame(cliente).setVisible(true);
        });

        btnGestionProductos.addActionListener(e -> {
            new ProductosFrame(cliente).setVisible(true);
        });

        btnGestionFacturas.addActionListener(e -> {
            new FacturasFrame(cliente).setVisible(true);
        });

        btnInventario.addActionListener(e -> {
            new InventarioFrame(cliente).setVisible(true);
        });

        btnSalir.addActionListener(e -> {
            try { cliente.cerrar(); } catch (Exception ex) {}
            System.exit(0);
        });
    }
}

