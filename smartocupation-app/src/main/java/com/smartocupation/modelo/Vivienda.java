package com.smartocupation.modelo;

import java.math.BigDecimal;

/** Vivienda en alquiler con sus datos inmobiliarios. */
public class Vivienda {

    private final int id;
    private final String codigoReferencia;
    private final String direccion;
    private final String localidad;
    private final int metros;
    private final int habitaciones;
    private final int banos;
    private final BigDecimal precioMensual;

    public Vivienda(int id, String codigoReferencia, String direccion, String localidad,
                    int metros, int habitaciones, int banos, BigDecimal precioMensual) {
        this.id = id;
        this.codigoReferencia = codigoReferencia;
        this.direccion = direccion;
        this.localidad = localidad;
        this.metros = metros;
        this.habitaciones = habitaciones;
        this.banos = banos;
        this.precioMensual = precioMensual;
    }

    public int getId() { return id; }
    public String getCodigoReferencia() { return codigoReferencia; }
    public String getDireccion() { return direccion; }
    public String getLocalidad() { return localidad; }
    public int getMetros() { return metros; }
    public int getHabitaciones() { return habitaciones; }
    public int getBanos() { return banos; }
    public BigDecimal getPrecioMensual() { return precioMensual; }
}
