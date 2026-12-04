package com.smartocupation.modelo;

/** Cliente con sus datos personales y de facturación. */
public class Cliente {

    private final int id;
    private final String nombre;
    private final String apellidos;
    private final String dni;
    private final String telefono;
    private final String email;
    private final String direccionFacturacion;
    private final String codigoPostal;
    private final String metodoPago;
    private final String iban;

    public Cliente(int id, String nombre, String apellidos, String dni, String telefono, String email,
                   String direccionFacturacion, String codigoPostal, String metodoPago, String iban) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.telefono = telefono;
        this.email = email;
        this.direccionFacturacion = direccionFacturacion;
        this.codigoPostal = codigoPostal;
        this.metodoPago = metodoPago;
        this.iban = iban;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getNombreCompleto() { return nombre + " " + apellidos; }
    public String getDni() { return dni; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public String getDireccionFacturacion() { return direccionFacturacion; }
    public String getCodigoPostal() { return codigoPostal; }
    public String getMetodoPago() { return metodoPago; }
    public String getIban() { return iban; }
}
