/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author Allan
 */




public class cliente {
    private int idCliente;
    private String nombre;
    private String cedula;
    private String direccion;
    private String telefono;

    // Constructor sin argumentos (para casos especiales)
    public cliente() {
        // Constructor vacío para casos donde solo necesitamos el ID
    }

    // Constructor sin id (para agregar)
    public cliente(String nombre, String cedula, String direccion, String telefono) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    // Constructor con id (para editar)
    public cliente(int idCliente, String nombre, String cedula, String direccion, String telefono) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.cedula = cedula;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    // Getters
    public int getIdCliente() { return idCliente; }
    public String getNombre() { return nombre; }
    public String getCedula() { return cedula; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }

    // Setters
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}



