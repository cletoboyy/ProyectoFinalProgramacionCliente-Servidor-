/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servidor;

/**
 *
 * @author Allan
 */




import java.sql.Connection;
import java.sql.DriverManager;

public class ConexionBD {
    public static Connection getConexion() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/fidecompro?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            String usuario = "andres";
            String contrasena = "123";

            conn = DriverManager.getConnection(url, usuario, contrasena);
            System.out.println("Conexión a la base de datos exitosa.");
            
            // Inicializar usuario por defecto si no existe
            inicializarUsuarioPorDefecto(conn);
            
        } catch (Exception e) {
            System.out.println("Error al conectar a la base de datos:");
            e.printStackTrace();
        }
        return conn;
    }
    
    private static void inicializarUsuarioPorDefecto(Connection conn) {
        try {
            // Verificar si el usuario 'andres' ya existe
            String checkSql = "SELECT COUNT(*) FROM usuarios WHERE correo = 'andres'";
            java.sql.PreparedStatement checkPs = conn.prepareStatement(checkSql);
            java.sql.ResultSet rs = checkPs.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            
            if (count == 0) {
                // Insertar usuario por defecto
                String insertSql = "INSERT INTO usuarios (nombre, correo, contrasena) VALUES (?, ?, ?)";
                java.sql.PreparedStatement insertPs = conn.prepareStatement(insertSql);
                insertPs.setString(1, "Andres");
                insertPs.setString(2, "andres");
                insertPs.setString(3, "123");
                insertPs.executeUpdate();
                System.out.println("Usuario por defecto 'andres' creado exitosamente.");
            } else {
                System.out.println("El usuario 'andres' ya existe en la base de datos.");
            }
        } catch (Exception e) {
            System.out.println("Error al inicializar usuario por defecto: " + e.getMessage());
        }
    }
}


