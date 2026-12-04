package com.smartocupation.vista;

import com.smartocupation.modelo.Alquiler;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Modelo de la JTable con el resultado de la búsqueda. */
public class ModeloTablaAlquileres extends AbstractTableModel {

    private static final String[] COLUMNAS =
            {"Expediente", "Fecha entrada", "Meses", "Cliente", "Vivienda", "Local", "Cuota mensual", "Pendiente", "Estado de cobro"};

    private List<Alquiler> alquileres = new ArrayList<>();

    public void setAlquileres(List<Alquiler> alquileres) {
        this.alquileres = alquileres;
        fireTableDataChanged(); // la tabla se vuelve a pintar
    }

    public List<Alquiler> getAlquileres() {
        return alquileres;
    }

    public Alquiler getAlquiler(int fila) {
        return alquileres.get(fila);
    }

    @Override
    public int getRowCount() {
        return alquileres.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    // indico el tipo de cada columna para que la tabla ordene bien fechas y números
    @Override
    public Class<?> getColumnClass(int columna) {
        return switch (columna) {
            case 1 -> LocalDate.class;
            case 2 -> Integer.class;
            case 6, 7 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Alquiler a = alquileres.get(fila);
        return switch (columna) {
            case 0 -> a.getNumExpediente();
            case 1 -> a.getFechaEntrada();
            case 2 -> a.getMesesEstimados();
            case 3 -> a.getCliente().getNombreCompleto();
            case 4 -> a.getVivienda().getCodigoReferencia();
            case 5 -> a.getLocal().getCiudad();
            case 6 -> a.getVivienda().getPrecioMensual();
            case 7 -> a.getImportePendiente();
            case 8 -> a.getEstadoCobro();
            default -> null;
        };
    }
}
