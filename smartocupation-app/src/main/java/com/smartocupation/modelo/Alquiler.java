package com.smartocupation.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un alquiler del histórico, con su cliente, su vivienda y su estado de cobro. */
public class Alquiler {

    private final String numExpediente;
    private final LocalDate fechaEntrada;
    private final int mesesEstimados;
    private final Cliente cliente;
    private final Vivienda vivienda;
    private final Local local;
    private final int mensualidadesCobradas;
    private final int mensualidadesPendientes;
    private final String estadoCobro;

    public Alquiler(String numExpediente, LocalDate fechaEntrada, int mesesEstimados, Cliente cliente,
                    Vivienda vivienda, Local local, int mensualidadesCobradas, int mensualidadesPendientes,
                    String estadoCobro) {
        this.numExpediente = numExpediente;
        this.fechaEntrada = fechaEntrada;
        this.mesesEstimados = mesesEstimados;
        this.cliente = cliente;
        this.vivienda = vivienda;
        this.local = local;
        this.mensualidadesCobradas = mensualidadesCobradas;
        this.mensualidadesPendientes = mensualidadesPendientes;
        this.estadoCobro = estadoCobro;
    }

    public String getNumExpediente() { return numExpediente; }
    public LocalDate getFechaEntrada() { return fechaEntrada; }
    public int getMesesEstimados() { return mesesEstimados; }
    public Cliente getCliente() { return cliente; }
    public Vivienda getVivienda() { return vivienda; }
    public Local getLocal() { return local; }
    public int getMensualidadesCobradas() { return mensualidadesCobradas; }
    public int getMensualidadesPendientes() { return mensualidadesPendientes; }
    public String getEstadoCobro() { return estadoCobro; }

    /** Fecha prevista de salida según los meses estimados. */
    public LocalDate getFechaSalidaPrevista() {
        return fechaEntrada.plusMonths(mesesEstimados);
    }

    public BigDecimal getImporteCobrado() {
        return vivienda.getPrecioMensual().multiply(BigDecimal.valueOf(mensualidadesCobradas));
    }

    public BigDecimal getImportePendiente() {
        return vivienda.getPrecioMensual().multiply(BigDecimal.valueOf(mensualidadesPendientes));
    }

    public BigDecimal getImporteContrato() {
        return vivienda.getPrecioMensual().multiply(BigDecimal.valueOf(mesesEstimados));
    }
}
