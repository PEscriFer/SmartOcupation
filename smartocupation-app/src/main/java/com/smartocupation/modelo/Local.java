package com.smartocupation.modelo;

/** Local (oficina) de SmartOcupation. */
public class Local {

    private final int id;
    private final String nombre;
    private final String ciudad;

    public Local(int id, String nombre, String ciudad) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }

    // devuelvo el nombre para que sea lo que se ve en el desplegable
    @Override
    public String toString() {
        return nombre;
    }
}
