package com.smartocupation;

import com.smartocupation.dao.LocalDAO;
import com.smartocupation.servicio.BuscadorAlquileres;
import com.smartocupation.vista.VentanaPrincipal;

import javax.swing.*;

/** Arranque de la aplicación de SmartOcupation. */
public class Main {

    public static void main(String[] args) {
        // uso el aspecto Nimbus porque viene con Java y se ve igual en cualquier sistema
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (Exception e) {
            // si falla, dejo el aspecto por defecto
        }

        // creo la interfaz en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() ->
                new VentanaPrincipal(new BuscadorAlquileres(), new LocalDAO()).setVisible(true));
    }
}
