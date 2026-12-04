package com.smartocupation.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/** Pinta la columna "Estado de cobro" con un color según el estado. */
public class RenderEstado extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        String estado = valor == null ? "" : valor.toString();
        JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, "● " + estado, seleccionada, foco, fila, columna);
        celda.setFont(celda.getFont().deriveFont(Font.BOLD));
        if (!seleccionada) {
            celda.setForeground(Color.decode(colorEstado(estado)));
        }
        return celda;
    }

    /** Color de cada estado. Uso el mismo en el informe para que coincidan. */
    public static String colorEstado(String estado) {
        return switch (estado) {
            case "Al corriente" -> "#2E7D32";
            case "Pendiente" -> "#B26A00";
            case "Impagado" -> "#BE1E2D";
            default -> "#555555";
        };
    }
}
