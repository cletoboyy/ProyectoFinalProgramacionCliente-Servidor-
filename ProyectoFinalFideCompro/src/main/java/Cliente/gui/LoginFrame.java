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
import java.awt.event.ActionEvent;
import java.io.IOException;

public class LoginFrame extends JFrame {
    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("Login");
        setSize(300, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        txtUsuario = new JTextField(15);
        txtClave = new JPasswordField(15);
        btnLogin = new JButton("Iniciar Sesión");

        JPanel panel = new JPanel();
        panel.add(new JLabel("Usuario:"));
        panel.add(txtUsuario);
        panel.add(new JLabel("Contraseña:"));
        panel.add(txtClave);
        panel.add(btnLogin);
        add(panel);

        // Acción del botón
        btnLogin.addActionListener((ActionEvent e) -> {
            String usuario = txtUsuario.getText();
            String clave = new String(txtClave.getPassword());

            try {
                // Crear el socket cliente para conectar con el servidor
                ClienteSocket cliente = new ClienteSocket("localhost", 5051);

                // Enviar credenciales al servidor
                cliente.enviarMensaje("LOGIN;" + usuario + ";" + clave);

                // Recibir respuesta del servidor
                String respuesta = cliente.recibirMensaje();

                if ("OK".equalsIgnoreCase(respuesta)) {
                    JOptionPane.showMessageDialog(this, "Login exitoso");

                    // Abrir MenuPrincipal pasando el ClienteSocket
                    new MenuPrincipal(cliente).setVisible(true);

                    // Cerrar la ventana de login
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Credenciales inválidas");
                    cliente.cerrar(); // cerrar socket si login falla
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al conectar con el servidor: " + ex.getMessage());
            }
        });
    }
}
