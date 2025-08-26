/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Cliente;

/**
 *
 * @author Allan
 */



import java.io.*;
import java.net.Socket;

public class ClienteSocket {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public ClienteSocket(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    // Enviar un mensaje al servidor de forma segura
    public void enviarMensaje(String mensaje) {
        if(mensaje == null || mensaje.isEmpty()) {
            System.err.println("Intento de enviar mensaje nulo o vacío");
            return;
        }
        mensaje = mensaje.trim().replace("\n", "").replace("\r", "");
        System.out.println("Enviando mensaje: [" + mensaje + "]");
        out.println(mensaje);
        out.flush();
    }

    // Recibir un mensaje del servidor de forma segura
    public String recibirMensaje() throws IOException {
        StringBuilder mensajeCompleto = new StringBuilder();
        String linea;
        
        // Leer todas las líneas hasta que no haya más datos disponibles
        while ((linea = in.readLine()) != null) {
            mensajeCompleto.append(linea);
            // Si la línea no termina con \n, significa que es la última
            if (!in.ready()) {
                break;
            }
            mensajeCompleto.append("\n");
        }
        
        String mensaje = mensajeCompleto.toString().trim();
        if(!mensaje.isEmpty()) {
            System.out.println("Mensaje completo recibido del servidor: [" + mensaje + "]");
        } else {
            System.err.println("Mensaje vacío recibido del servidor");
        }
        return mensaje;
    }

    // Cerrar conexión
    public void cerrar() {
        try {
            if(in != null) in.close();
            if(out != null) out.close();
            if(socket != null && !socket.isClosed()) socket.close();
        } catch(IOException ex) {
            ex.printStackTrace();
            System.err.println("Error al cerrar la conexión: " + ex.getMessage());
        }
    }
}
