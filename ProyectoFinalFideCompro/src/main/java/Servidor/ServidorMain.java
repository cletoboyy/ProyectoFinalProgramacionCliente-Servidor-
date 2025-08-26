/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servidor;

/**
 *
 * @author Allan
 */


import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;

public class ServidorMain {
    public static void main(String[] args) {
        System.out.println("Iniciando servidor...");

        try {
            int puerto = 5051; // Cambiado a 5051 para evitar conflictos
            System.out.println("Intentando abrir el ServerSocket en el puerto " + puerto + "...");
            ServerSocket server = new ServerSocket(puerto);
            System.out.println("Servidor iniciado en el puerto " + puerto + ".");

            // Conectar a la base de datos
            Connection conn = ConexionBD.getConexion();
            if (conn == null) {
                System.out.println("No se pudo conectar a la base de datos. El servidor se cerrará.");
                return;
            }

            System.out.println("Servidor listo para aceptar clientes...");

            while (true) {
                Socket socket = server.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress());

                // Iniciar hilo para manejar cliente
                new Thread(new ManejadorCliente(socket, conn)).start();
            }
        } catch (java.net.BindException e) {
            System.out.println("Error: El puerto 5051 ya está en uso.");
            System.out.println("Posibles soluciones:");
            System.out.println("1. Cerrar cualquier instancia anterior del servidor");
            System.out.println("2. Cambiar el puerto en el código");
            System.out.println("3. Usar el comando: netstat -ano | findstr 5051");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Error en el servidor:");
            e.printStackTrace();
        }
    }
}



