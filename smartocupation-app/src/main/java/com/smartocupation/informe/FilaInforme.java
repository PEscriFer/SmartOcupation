package com.smartocupation.informe;

import com.smartocupation.modelo.Alquiler;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.Date;

/**
 * Una fila del informe de JasperReports. Jasper lee los campos ($F{...}) llamando a
 * estos getters, por eso he puesto aquí "aplanados" los datos del alquiler, cliente y vivienda.
 */
public class FilaInforme {

    private final Alquiler alquiler;

    public FilaInforme(Alquiler alquiler) {
        this.alquiler = alquiler;
    }

    public String getExpediente() { return alquiler.getNumExpediente(); }

    // paso la fecha a java.util.Date porque el pattern del .jrxml la necesita así
    public Date getFechaEntrada() {
        return Date.from(alquiler.getFechaEntrada().atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public Integer getMeses() { return alquiler.getMesesEstimados(); }
    public String getCliente() { return alquiler.getCliente().getNombreCompleto(); }
    public String getDni() { return alquiler.getCliente().getDni(); }
    public String getVivienda() { return alquiler.getVivienda().getCodigoReferencia(); }
    public String getLocal() { return alquiler.getLocal().getCiudad(); }
    public BigDecimal getCuota() { return alquiler.getVivienda().getPrecioMensual(); }
    public BigDecimal getCobrado() { return alquiler.getImporteCobrado(); }
    public BigDecimal getPendiente() { return alquiler.getImportePendiente(); }
    public BigDecimal getImporteContrato() { return alquiler.getImporteContrato(); }
    public String getEstado() { return alquiler.getEstadoCobro(); }
}
