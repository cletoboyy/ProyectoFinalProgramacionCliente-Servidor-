/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Util;

/**
 *
 * @author Allan
 */


import java.sql.Connection;
import Modelo.cliente;
import Modelo.Producto;
import Modelo.Factura;
import Servidor.ServiciosBD;

public class Protocolo {

    public static String procesarMensaje(String mensaje, Connection conexionBD) {
        ServiciosBD servicios = new ServiciosBD(conexionBD);

        try {
            if (mensaje == null || mensaje.trim().isEmpty()) {
                return "ERROR;Mensaje vacío";
            }

            String[] partes = mensaje.split(";");
            String comando = partes[0].toUpperCase().trim();

            switch (comando) {

                // ------------------ LOGIN ------------------
                case "LOGIN": {
                    if (partes.length < 3) return "ERROR;Parámetros insuficientes";
                    String correo = partes[1].trim();
                    String clave = partes[2].trim();
                    return servicios.validarUsuario(correo, clave) ? "OK" : "ERROR;Credenciales incorrectas";
                }

                // ------------------ CLIENTES ------------------
                case "AGREGAR_CLIENTE": {
                    if (partes.length < 5) return "ERROR;Parámetros insuficientes para agregar cliente";
                    try {
                        cliente c = new cliente(
                                partes[1].trim(),
                                partes[2].trim(),
                                partes[3].trim(),
                                partes[4].trim()
                        );
                        System.out.println("Intentando agregar cliente: " + c.getNombre() + ", " + c.getCedula());
                        boolean exito = servicios.agregarCliente(c);
                        System.out.println("Resultado de agregar cliente: " + exito);
                        String respuesta = exito ? "OK" : "ERROR;No se pudo agregar el cliente";
                        System.out.println("Respuesta que se enviará: [" + respuesta + "]");
                        return respuesta;
                    } catch (Exception e) {
                        System.err.println("Error al procesar AGREGAR_CLIENTE: " + e.getMessage());
                        return "ERROR;Error interno al agregar cliente: " + e.getMessage();
                    }
                }

                case "EDITAR_CLIENTE": {
                    if (partes.length < 6) return "ERROR;Parámetros insuficientes para editar cliente";
                    try {
                        int id = Integer.parseInt(partes[1].trim());
                        cliente c = new cliente(
                            id,
                            partes[2].trim(),  // nombre
                            partes[3].trim(),  // cedula
                            partes[4].trim(),  // direccion
                            partes[5].trim()   // telefono
                        );
                        System.out.println("Intentando editar cliente ID: " + id + ", Nombre: " + c.getNombre());
                        boolean exito = servicios.editarCliente(c);
                        System.out.println("Resultado de editar cliente: " + exito);
                        return exito ? "OK" : "ERROR;No se pudo editar el cliente";
                    } catch (NumberFormatException e) {
                        System.err.println("Error de formato numérico al editar cliente: " + e.getMessage());
                        return "ERROR;ID de cliente inválido";
                    } catch (Exception e) {
                        System.err.println("Error al procesar EDITAR_CLIENTE: " + e.getMessage());
                        return "ERROR;Error interno al editar cliente: " + e.getMessage();
                    }
                }

                case "ELIMINAR_CLIENTE": {
                    if (partes.length < 2) return "ERROR;Parámetros insuficientes";
                    int id;
                    try {
                        id = Integer.parseInt(partes[1].trim());
                    } catch (NumberFormatException e) {
                        return "ERROR;ID de cliente inválido";
                    }
                    boolean exito = servicios.eliminarCliente(id);
                    return exito ? "OK" : "ERROR;No se pudo eliminar el cliente";
                }

                case "LISTAR_CLIENTES": {
                    try {
                        System.out.println("=== PROCESANDO LISTAR_CLIENTES ===");
                        String lista = servicios.listarClientes();
                        System.out.println("Datos recibidos del servidor: [" + lista + "]");
                        if (lista == null || lista.isEmpty()) {
                            System.out.println("No hay clientes registrados");
                            return "ERROR;No hay clientes registrados";
                        }
                        System.out.println("Lista de clientes enviada: " + lista.length() + " caracteres");
                        System.out.println("=== FIN LISTAR_CLIENTES ===");
                        return lista;
                    } catch (Exception e) {
                        System.err.println("Error al listar clientes: " + e.getMessage());
                        return "ERROR;Error interno al listar clientes: " + e.getMessage();
                    }
                }

                // ------------------ PRODUCTOS ------------------
                case "AGREGAR_PRODUCTO": {
                    if (partes.length < 5) return "ERROR;Parámetros insuficientes para agregar producto";
                    try {
                        Producto p = new Producto(
                                partes[1].trim(),
                                partes[2].trim(),
                                Double.parseDouble(partes[3].trim()),
                                Integer.parseInt(partes[4].trim())
                        );
                        System.out.println("Intentando agregar producto: " + p.getNombre() + ", " + p.getTipo());
                        boolean exito = servicios.agregarProducto(p);
                        System.out.println("Resultado de agregar producto: " + exito);
                        return exito ? "OK" : "ERROR;No se pudo agregar el producto";
                    } catch (NumberFormatException e) {
                        System.err.println("Error de formato numérico al agregar producto: " + e.getMessage());
                        return "ERROR;Formato inválido en precio o cantidad";
                    } catch (Exception e) {
                        System.err.println("Error al procesar AGREGAR_PRODUCTO: " + e.getMessage());
                        return "ERROR;Error interno al agregar producto: " + e.getMessage();
                    }
                }

                case "EDITAR_PRODUCTO": {
                    if (partes.length < 6) return "ERROR;Parámetros insuficientes para editar producto";
                    try {
                        int idProducto = Integer.parseInt(partes[1].trim());
                        Producto p = new Producto(
                                idProducto,
                                partes[2].trim(),
                                partes[3].trim(),
                                Double.parseDouble(partes[4].trim()),
                                Integer.parseInt(partes[5].trim())
                        );
                        System.out.println("Intentando editar producto ID: " + idProducto + ", Nombre: " + p.getNombre());
                        boolean exito = servicios.editarProducto(p);
                        System.out.println("Resultado de editar producto: " + exito);
                        return exito ? "OK" : "ERROR;No se pudo editar el producto";
                    } catch (NumberFormatException e) {
                        System.err.println("Error de formato numérico al editar producto: " + e.getMessage());
                        return "ERROR;Formato inválido en ID, precio o cantidad";
                    } catch (Exception e) {
                        System.err.println("Error al procesar EDITAR_PRODUCTO: " + e.getMessage());
                        return "ERROR;Error interno al editar producto: " + e.getMessage();
                    }
                }

                case "ELIMINAR_PRODUCTO": {
                    if (partes.length < 2) return "ERROR;Parámetros insuficientes";
                    int idProducto = Integer.parseInt(partes[1].trim());
                    boolean exito = servicios.eliminarProducto(idProducto);
                    return exito ? "OK" : "ERROR;No se pudo eliminar el producto";
                }

                case "LISTAR_PRODUCTOS": {
                    try {
                        System.out.println("=== PROCESANDO LISTAR_PRODUCTOS ===");
                        String lista = servicios.listarProductos();
                        System.out.println("Datos recibidos del servidor: [" + lista + "]");
                        if (lista == null || lista.isEmpty()) {
                            System.out.println("No hay productos registrados");
                            return "ERROR;No hay productos registrados";
                        }
                        System.out.println("Productos enviados al cliente: " + lista.length() + " caracteres");
                        System.out.println("=== FIN LISTAR_PRODUCTOS ===");
                        return lista;
                    } catch (Exception e) {
                        System.err.println("Error al listar productos: " + e.getMessage());
                        return "ERROR;Error interno al listar productos: " + e.getMessage();
                    }
                }

                // ------------------ FACTURAS ------------------
                case "AGREGAR_FACTURA": {
                    if (partes.length < 3) return "ERROR;Parámetros insuficientes";
                    try {
                        int idCliente = Integer.parseInt(partes[1].trim());
                        double total = Double.parseDouble(partes[2].trim());
                        
                        // Crear cliente temporal para la factura
                        cliente c = new cliente();
                        c.setIdCliente(idCliente);
                        
                        Factura f = new Factura();
                        f.setCliente(c);
                        f.setTotal(total);
                        // La lista de productos se inicializa vacía en el constructor
                        
                        boolean exito = servicios.agregarFactura(f);
                        return exito ? "OK" : "ERROR;No se pudo agregar la factura";
                    } catch (NumberFormatException e) {
                        return "ERROR;Parámetros numéricos inválidos";
                    }
                }

                case "LISTAR_FACTURAS": {
                    try {
                        System.out.println("=== PROCESANDO LISTAR_FACTURAS ===");
                        String lista = servicios.listarFacturas();
                        System.out.println("Datos recibidos del servidor: [" + lista + "]");
                        if (lista == null || lista.isEmpty()) {
                            System.out.println("No hay facturas registradas");
                            return "ERROR;No hay facturas registradas";
                        }
                        System.out.println("Facturas enviadas al cliente: " + lista.length() + " caracteres");
                        System.out.println("=== FIN LISTAR_FACTURAS ===");
                        return lista;
                    } catch (Exception e) {
                        System.err.println("Error al listar facturas: " + e.getMessage());
                        return "ERROR;Error interno al listar facturas: " + e.getMessage();
                    }
                }

                case "OBTENER_DETALLES_FACTURA": {
                    try {
                        System.out.println("=== PROCESANDO OBTENER_DETALLES_FACTURA ===");
                        if (partes.length < 2) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idFactura = Integer.parseInt(partes[1].trim());
                        System.out.println("Solicitando detalles para factura ID: " + idFactura);
                        String detalles = servicios.obtenerDetallesFactura(idFactura);
                        System.out.println("Detalles recibidos del servidor: [" + detalles + "]");
                        if (detalles == null || detalles.isEmpty()) {
                            System.out.println("No se encontraron detalles para la factura");
                            return "ERROR;No se encontraron detalles";
                        }
                        System.out.println("Detalles enviados al cliente: " + detalles.length() + " caracteres");
                        System.out.println("=== FIN OBTENER_DETALLES_FACTURA ===");
                        return detalles;
                    } catch (NumberFormatException e) {
                        System.err.println("Error: ID de factura inválido - " + e.getMessage());
                        return "ERROR;ID de factura inválido";
                    } catch (Exception e) {
                        System.err.println("Error al procesar OBTENER_DETALLES_FACTURA: " + e.getMessage());
                        return "ERROR;Error interno al obtener detalles: " + e.getMessage();
                    }
                }

                case "ACTUALIZAR_STOCK": {
                    try {
                        System.out.println("=== PROCESANDO ACTUALIZAR_STOCK ===");
                        if (partes.length < 3) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idProducto = Integer.parseInt(partes[1].trim());
                        int nuevoStock = Integer.parseInt(partes[2].trim());
                        System.out.println("Actualizando stock del producto ID: " + idProducto + " a: " + nuevoStock);
                        boolean exito = servicios.actualizarStock(idProducto, nuevoStock);
                        System.out.println("Resultado de actualizar stock: " + exito);
                        System.out.println("=== FIN ACTUALIZAR_STOCK ===");
                        return exito ? "OK" : "ERROR;No se pudo actualizar el stock";
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Parámetros numéricos inválidos - " + e.getMessage());
                        return "ERROR;Parámetros numéricos inválidos";
                    } catch (Exception e) {
                        System.err.println("Error al procesar ACTUALIZAR_STOCK: " + e.getMessage());
                        return "ERROR;Error interno al actualizar stock: " + e.getMessage();
                    }
                }

                case "AGREGAR_DETALLE_FACTURA": {
                    try {
                        System.out.println("=== PROCESANDO AGREGAR_DETALLE_FACTURA ===");
                        if (partes.length < 5) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idFactura = Integer.parseInt(partes[1].trim());
                        int idProducto = Integer.parseInt(partes[2].trim());
                        int cantidad = Integer.parseInt(partes[3].trim());
                        double subtotal = Double.parseDouble(partes[4].trim());
                        
                        System.out.println("Agregando detalle - Factura: " + idFactura + ", Producto: " + idProducto + ", Cantidad: " + cantidad + ", Subtotal: " + subtotal);
                        boolean exito = servicios.agregarDetalleFactura(idFactura, idProducto, cantidad, subtotal);
                        System.out.println("Resultado de agregar detalle: " + exito);
                        System.out.println("=== FIN AGREGAR_DETALLE_FACTURA ===");
                        return exito ? "OK" : "ERROR;No se pudo agregar el detalle";
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Parámetros numéricos inválidos - " + e.getMessage());
                        return "ERROR;Parámetros numéricos inválidos";
                    } catch (Exception e) {
                        System.err.println("Error al procesar AGREGAR_DETALLE_FACTURA: " + e.getMessage());
                        return "ERROR;Error interno al agregar detalle: " + e.getMessage();
                    }
                }

                case "ACTUALIZAR_FACTURA": {
                    try {
                        System.out.println("=== PROCESANDO ACTUALIZAR_FACTURA ===");
                        if (partes.length < 4) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idFactura = Integer.parseInt(partes[1].trim());
                        int idCliente = Integer.parseInt(partes[2].trim());
                        double total = Double.parseDouble(partes[3].trim());
                        
                        System.out.println("Actualizando factura - ID: " + idFactura + ", Cliente: " + idCliente + ", Total: " + total);
                        boolean exito = servicios.actualizarFactura(idFactura, idCliente, total);
                        System.out.println("Resultado de actualizar factura: " + exito);
                        System.out.println("=== FIN ACTUALIZAR_FACTURA ===");
                        return exito ? "OK" : "ERROR;No se pudo actualizar la factura";
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Parámetros numéricos inválidos - " + e.getMessage());
                        return "ERROR;Parámetros numéricos inválidos";
                    } catch (Exception e) {
                        System.err.println("Error al procesar ACTUALIZAR_FACTURA: " + e.getMessage());
                        return "ERROR;Error interno al actualizar factura: " + e.getMessage();
                    }
                }

                case "ELIMINAR_FACTURA": {
                    try {
                        System.out.println("=== PROCESANDO ELIMINAR_FACTURA ===");
                        if (partes.length < 2) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idFactura = Integer.parseInt(partes[1].trim());
                        
                        System.out.println("Eliminando factura - ID: " + idFactura);
                        boolean exito = servicios.eliminarFactura(idFactura);
                        System.out.println("Resultado de eliminar factura: " + exito);
                        System.out.println("=== FIN ELIMINAR_FACTURA ===");
                        return exito ? "OK" : "ERROR;No se pudo eliminar la factura";
                    } catch (NumberFormatException e) {
                        System.err.println("Error: ID de factura inválido - " + e.getMessage());
                        return "ERROR;ID de factura inválido";
                    } catch (Exception e) {
                        System.err.println("Error al procesar ELIMINAR_FACTURA: " + e.getMessage());
                        return "ERROR;Error interno al eliminar factura: " + e.getMessage();
                    }
                }

                case "ELIMINAR_DETALLES_FACTURA": {
                    try {
                        System.out.println("=== PROCESANDO ELIMINAR_DETALLES_FACTURA ===");
                        if (partes.length < 2) {
                            System.out.println("Error: Parámetros insuficientes");
                            return "ERROR;Parámetros insuficientes";
                        }
                        int idFactura = Integer.parseInt(partes[1].trim());
                        
                        System.out.println("Eliminando detalles de factura - ID: " + idFactura);
                        boolean exito = servicios.eliminarDetallesFactura(idFactura);
                        System.out.println("Resultado de eliminar detalles: " + exito);
                        System.out.println("=== FIN ELIMINAR_DETALLES_FACTURA ===");
                        return exito ? "OK" : "ERROR;No se pudieron eliminar los detalles";
                    } catch (NumberFormatException e) {
                        System.err.println("Error: ID de factura inválido - " + e.getMessage());
                        return "ERROR;ID de factura inválido";
                    } catch (Exception e) {
                        System.err.println("Error al procesar ELIMINAR_DETALLES_FACTURA: " + e.getMessage());
                        return "ERROR;Error interno al eliminar detalles: " + e.getMessage();
                    }
                }

                // ------------------ COMANDO DESCONOCIDO ------------------
                default:
                    return "ERROR;Comando no reconocido";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR;" + e.getMessage();
        }
    }
}






