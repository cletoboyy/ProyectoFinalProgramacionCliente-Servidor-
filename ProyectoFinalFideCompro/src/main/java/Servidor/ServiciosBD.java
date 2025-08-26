/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servidor;

/**
 *
 * @author Allan
 */


import Modelo.cliente;
import Modelo.Producto;
import Modelo.Factura;
import Modelo.DetalleFactura;
import java.sql.*;
import java.util.List;

public class ServiciosBD {
    private Connection conexion;

    public ServiciosBD(Connection conexion) {
        this.conexion = conexion;
    }

    // ----------------- CLIENTES -----------------
    public boolean agregarCliente(cliente c) {
        try {
            String sql = "INSERT INTO clientes(nombre, cedula, direccion, telefono) VALUES(?,?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getCedula());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            int resultado = ps.executeUpdate();
            System.out.println("Resultado de INSERT: " + resultado + " filas afectadas");
            return resultado > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error SQL al agregar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean validarUsuario(String correo, String contrasena) {
    try {
        System.out.println("Intentando validar usuario - Correo: [" + correo + "], Contraseña: [" + contrasena + "]");
        
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contrasena = ?";
        PreparedStatement ps = conexion.prepareStatement(sql);
        ps.setString(1, correo);
        ps.setString(2, contrasena);
        
        System.out.println("Ejecutando consulta SQL: " + sql);
        ResultSet rs = ps.executeQuery();
        
        boolean existe = rs.next();
        System.out.println("Resultado de validación: " + (existe ? "USUARIO VÁLIDO" : "USUARIO INVÁLIDO"));
        
        if (existe) {
            System.out.println("Usuario encontrado - ID: " + rs.getInt("idUsuario") + ", Nombre: " + rs.getString("nombre"));
        }
        
        return existe;
    } catch (SQLException e) {
        System.err.println("Error SQL al validar usuario: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
    
    
    public boolean editarCliente(cliente c) {
        try {
            String sql = "UPDATE clientes SET nombre=?, cedula=?, direccion=?, telefono=? WHERE idCliente=?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getCedula());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            ps.setInt(5, c.getIdCliente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarCliente(int id) {
        try {
            String sql = "DELETE FROM clientes WHERE idCliente=?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String listarClientes() {
        try {
            System.out.println("=== INICIO listarClientes ===");
            String sql = "SELECT * FROM clientes ORDER BY idCliente";
            System.out.println("SQL: " + sql);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            StringBuilder sb = new StringBuilder();
            int contador = 0;
            
            while (rs.next()) {
                contador++;
                int id = rs.getInt("idCliente");
                String nombre = rs.getString("nombre");
                String cedula = rs.getString("cedula");
                String direccion = rs.getString("direccion");
                String telefono = rs.getString("telefono");
                
                System.out.println("Cliente " + contador + ": ID=" + id + ", Nombre=" + nombre + ", Cédula=" + cedula);
                
                // Manejar valores nulos y caracteres especiales
                nombre = (nombre == null) ? "" : nombre.replace(";", ",").trim();
                cedula = (cedula == null) ? "" : cedula.replace(";", ",").trim();
                direccion = (direccion == null) ? "" : direccion.replace(";", ",").trim();
                telefono = (telefono == null) ? "" : telefono.replace(";", ",").trim();
                
                String fila = id + ";" + nombre + ";" + cedula + ";" + direccion + ";" + telefono;
                sb.append(fila);
                
                // Agregar salto de línea si no es el último registro
                if (!rs.isLast()) {
                    sb.append("\n");
                }
                
                System.out.println("Fila agregada: [" + fila + "]");
            }
            
            String resultado = sb.toString();
            System.out.println("Clientes listados: " + contador + " registros");
            System.out.println("Resultado final: [" + resultado + "]");
            System.out.println("=== FIN listarClientes ===");
            return resultado;
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al listar clientes: " + e.getMessage());
            return "";
        }
    }

    // ----------------- PRODUCTOS -----------------
    public boolean agregarProducto(Producto p) {
        try {
            String sql = "INSERT INTO productos(nombre, tipo, precio, cantidadInventario) VALUES(?,?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTipo());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getCantidadInventario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean editarProducto(Producto p) {
        try {
            String sql = "UPDATE productos SET nombre=?, tipo=?, precio=?, cantidadInventario=? WHERE idProducto=?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTipo());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getCantidadInventario());
            ps.setInt(5, p.getIdProducto());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarProducto(int id) {
        try {
            String sql = "DELETE FROM productos WHERE idProducto=?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String listarProductos() {
        try {
            System.out.println("=== INICIO listarProductos ===");
            String sql = "SELECT * FROM productos ORDER BY idProducto";
            System.out.println("SQL: " + sql);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            StringBuilder sb = new StringBuilder();
            int contador = 0;
            
            while (rs.next()) {
                contador++;
                int id = rs.getInt("idProducto");
                String nombre = rs.getString("nombre");
                String tipo = rs.getString("tipo");
                double precio = rs.getDouble("precio");
                int cantidad = rs.getInt("cantidadInventario");
                
                System.out.println("Producto " + contador + ": ID=" + id + ", Nombre=" + nombre + ", Tipo=" + tipo);
                
                // Manejar valores nulos y caracteres especiales
                nombre = (nombre == null) ? "" : nombre.replace(";", ",").trim();
                tipo = (tipo == null) ? "" : tipo.replace(";", ",").trim();
                
                String fila = id + ";" + nombre + ";" + tipo + ";" + precio + ";" + cantidad;
                sb.append(fila);
                
                // Agregar salto de línea si no es el último registro
                if (!rs.isLast()) {
                    sb.append("\n");
                }
                
                System.out.println("Fila agregada: [" + fila + "]");
            }
            
            String resultado = sb.toString();
            System.out.println("Productos listados: " + contador + " registros");
            System.out.println("Resultado final: [" + resultado + "]");
            System.out.println("=== FIN listarProductos ===");
            return resultado;
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al listar productos: " + e.getMessage());
            return "";
        }
    }

    // ----------------- FACTURAS -----------------
    public boolean agregarFactura(Factura f) {
        try {
            String sql = "INSERT INTO facturas(idCliente, fecha, total) VALUES(?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, f.getCliente().getIdCliente());
            ps.setDate(2, new java.sql.Date(f.getFecha().getTime()));
            ps.setDouble(3, f.getTotal());
            
            int resultado = ps.executeUpdate();
            if (resultado > 0) {
                // Obtener el ID de la factura generada
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    int idFactura = rs.getInt(1);
                    // Agregar detalles de la factura solo si hay productos
                    if (f.getProductos() != null && !f.getProductos().isEmpty()) {
                        return agregarDetallesFactura(idFactura, f.getProductos());
                    } else {
                        // Factura sin productos (solo encabezado)
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error SQL al agregar factura: " + e.getMessage());
            return false;
        }
    }

    private boolean agregarDetallesFactura(int idFactura, List<DetalleFactura> detalles) {
        try {
            String sql = "INSERT INTO detalle_factura(idFactura, idProducto, cantidad, subtotal) VALUES(?,?,?,?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            
            for (DetalleFactura detalle : detalles) {
                ps.setInt(1, idFactura);
                ps.setInt(2, detalle.getProducto().getIdProducto());
                ps.setInt(3, detalle.getCantidad());
                ps.setDouble(4, detalle.getSubtotal());
                ps.executeUpdate();
                
                // Actualizar inventario
                actualizarInventario(detalle.getProducto().getIdProducto(), detalle.getCantidad());
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void actualizarInventario(int idProducto, int cantidadVendida) {
        try {
            String sql = "UPDATE productos SET cantidadInventario = cantidadInventario - ? WHERE idProducto = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, cantidadVendida);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String listarFacturas() {
        try {
            System.out.println("=== INICIO listarFacturas ===");
            String sql = "SELECT f.idFactura, f.idCliente, c.nombre as nombreCliente, f.fecha, f.total " +
                        "FROM facturas f " +
                        "JOIN clientes c ON f.idCliente = c.idCliente " +
                        "ORDER BY f.idFactura DESC";
            System.out.println("SQL: " + sql);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            StringBuilder sb = new StringBuilder();
            int contador = 0;
            
            while (rs.next()) {
                contador++;
                int idFactura = rs.getInt("idFactura");
                int idCliente = rs.getInt("idCliente");
                String nombreCliente = rs.getString("nombreCliente");
                java.sql.Date fecha = rs.getDate("fecha");
                double total = rs.getDouble("total");
                
                System.out.println("Factura " + contador + ": ID=" + idFactura + ", Cliente=" + nombreCliente + ", Total=" + total);
                
                // Manejar valores nulos y caracteres especiales
                nombreCliente = (nombreCliente == null) ? "" : nombreCliente.replace(";", ",").trim();
                String fechaStr = (fecha == null) ? "" : fecha.toString();
                
                String fila = idFactura + ";" + idCliente + ";" + nombreCliente + ";" + fechaStr + ";" + total;
                sb.append(fila);
                
                // Agregar salto de línea si no es el último registro
                if (!rs.isLast()) {
                    sb.append("\n");
                }
                
                System.out.println("Fila agregada: [" + fila + "]");
            }
            
            String resultado = sb.toString();
            System.out.println("Facturas listadas: " + contador + " registros");
            System.out.println("Resultado final: [" + resultado + "]");
            System.out.println("=== FIN listarFacturas ===");
            return resultado;
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al listar facturas: " + e.getMessage());
            return "";
        }
    }

    public String obtenerDetallesFactura(int idFactura) {
        try {
            System.out.println("=== INICIO obtenerDetallesFactura para factura " + idFactura + " ===");
            String sql = "SELECT df.idDetalle, p.nombre, df.cantidad, df.subtotal " +
                        "FROM detalle_factura df " +
                        "JOIN productos p ON df.idProducto = p.idProducto " +
                        "WHERE df.idFactura = ?";
            System.out.println("SQL: " + sql + " con parámetro: " + idFactura);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idFactura);
            ResultSet rs = ps.executeQuery();
            StringBuilder sb = new StringBuilder();
            int contador = 0;
            
            while (rs.next()) {
                contador++;
                int idDetalle = rs.getInt("idDetalle");
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidad");
                double subtotal = rs.getDouble("subtotal");
                
                System.out.println("Detalle " + contador + ": ID=" + idDetalle + ", Producto=" + nombre + ", Cantidad=" + cantidad + ", Subtotal=" + subtotal);
                
                // Manejar valores nulos y caracteres especiales
                nombre = (nombre == null) ? "" : nombre.replace(";", ",").trim();
                
                String fila = idDetalle + ";" + nombre + ";" + cantidad + ";" + subtotal;
                sb.append(fila);
                
                // Agregar salto de línea si no es el último registro
                if (!rs.isLast()) {
                    sb.append("\n");
                }
                
                System.out.println("Fila agregada: [" + fila + "]");
            }
            
            String resultado = sb.toString();
            System.out.println("Detalles de factura " + idFactura + " listados: " + contador + " registros");
            System.out.println("Resultado final: [" + resultado + "]");
            System.out.println("=== FIN obtenerDetallesFactura ===");
            return resultado;
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al obtener detalles de factura: " + e.getMessage());
            return "";
        }
    }

    // ----------------- INVENTARIO -----------------
    public boolean actualizarStock(int idProducto, int nuevoStock) {
        try {
            System.out.println("=== INICIO actualizarStock ===");
            String sql = "UPDATE productos SET cantidadInventario = ? WHERE idProducto = ?";
            System.out.println("SQL: " + sql + " - ID Producto: " + idProducto + ", Nuevo Stock: " + nuevoStock);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, nuevoStock);
            ps.setInt(2, idProducto);
            int resultado = ps.executeUpdate();
            System.out.println("Filas afectadas: " + resultado);
            System.out.println("=== FIN actualizarStock ===");
            return resultado > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al actualizar stock: " + e.getMessage());
            return false;
        }
    }

    // ----------------- DETALLES DE FACTURA -----------------
    public boolean agregarDetalleFactura(int idFactura, int idProducto, int cantidad, double subtotal) {
        try {
            System.out.println("=== INICIO agregarDetalleFactura ===");
            String sql = "INSERT INTO detalle_factura(idFactura, idProducto, cantidad, subtotal) VALUES(?,?,?,?)";
            System.out.println("SQL: " + sql + " - Factura: " + idFactura + ", Producto: " + idProducto + ", Cantidad: " + cantidad + ", Subtotal: " + subtotal);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idFactura);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setDouble(4, subtotal);
            int resultado = ps.executeUpdate();
            System.out.println("Filas afectadas: " + resultado);
            
            // Actualizar inventario (reducir stock)
            if (resultado > 0) {
                actualizarInventario(idProducto, cantidad);
            }
            
            System.out.println("=== FIN agregarDetalleFactura ===");
            return resultado > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al agregar detalle de factura: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarFactura(int idFactura, int idCliente, double total) {
        try {
            System.out.println("=== INICIO actualizarFactura ===");
            String sql = "UPDATE facturas SET idCliente = ?, total = ? WHERE idFactura = ?";
            System.out.println("SQL: " + sql + " - Factura: " + idFactura + ", Cliente: " + idCliente + ", Total: " + total);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idCliente);
            ps.setDouble(2, total);
            ps.setInt(3, idFactura);
            int resultado = ps.executeUpdate();
            System.out.println("Filas afectadas: " + resultado);
            System.out.println("=== FIN actualizarFactura ===");
            return resultado > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al actualizar factura: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarFactura(int idFactura) {
        try {
            System.out.println("=== INICIO eliminarFactura ===");
            
            // Primero eliminar los detalles de la factura
            eliminarDetallesFactura(idFactura);
            
            // Luego eliminar la factura
            String sql = "DELETE FROM facturas WHERE idFactura = ?";
            System.out.println("SQL: " + sql + " - Factura: " + idFactura);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idFactura);
            int resultado = ps.executeUpdate();
            System.out.println("Filas afectadas: " + resultado);
            System.out.println("=== FIN eliminarFactura ===");
            return resultado > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al eliminar factura: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarDetallesFactura(int idFactura) {
        try {
            System.out.println("=== INICIO eliminarDetallesFactura ===");
            String sql = "DELETE FROM detalle_factura WHERE idFactura = ?";
            System.out.println("SQL: " + sql + " - Factura: " + idFactura);
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idFactura);
            int resultado = ps.executeUpdate();
            System.out.println("Filas afectadas: " + resultado);
            System.out.println("=== FIN eliminarDetallesFactura ===");
            return resultado >= 0; // Puede ser 0 si no hay detalles
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error al eliminar detalles de factura: " + e.getMessage());
            return false;
        }
    }
}
