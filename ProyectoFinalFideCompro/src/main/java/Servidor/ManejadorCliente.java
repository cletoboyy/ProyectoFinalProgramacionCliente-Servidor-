/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servidor;

/**
 *
 * @author Allan
 */


import Util.Protocolo;
import java.io.*;
import java.net.Socket;
import java.sql.Connection;

public class ManejadorCliente implements Runnable {
    private Socket socket;
    private Connection conexionBD;

    public ManejadorCliente(Socket socket, Connection conexionBD) {
        this.socket = socket;
        this.conexionBD = conexionBD;
    }

    @Override
    public void run() {
        try (
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                mensaje = mensaje.trim(); // evita saltos de línea o espacios
                System.out.println("Cliente dice: " + mensaje);

                // Procesa el mensaje usando Protocolo
                String respuesta = Protocolo.procesarMensaje(mensaje, conexionBD);
                System.out.println("Respuesta del protocolo: [" + respuesta + "]");

                // Envía un solo mensaje al cliente
                salida.println(respuesta);
                System.out.println("Respuesta enviada al cliente: [" + respuesta + "]");
            }
        } catch (IOException e) {
            System.out.println("Error en la comunicación con el cliente: " + e.getMessage());
        } finally {
            try {
                if(socket != null && !socket.isClosed()) socket.close();
            } catch(IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}



