package com.smartocupation.vista;

import com.smartocupation.informe.GeneradorInforme;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.swing.JRViewer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.Locale;

/**
 * Diálogo donde se ve el informe dentro de la aplicación. Uso el visor JRViewer de
 * JasperReports, que es un JPanel y se puede meter en cualquier ventana Swing.
 * El propio visor ya trae botones para imprimir, guardar y hacer zoom.
 */
public class DialogoInforme extends JDialog {

    private final JasperPrint informe;

    public DialogoInforme(Frame ventana, String titulo, JasperPrint informe) {
        super(ventana, titulo, true); // modal: hay que cerrarlo para volver a la ventana
        this.informe = informe;

        JRViewer visor = new JRViewer(informe, Locale.forLanguageTag("es-ES"));

        JButton botonPdf = new JButton("Guardar PDF");
        JButton botonCerrar = new JButton("Cerrar");
        botonPdf.setMnemonic(KeyEvent.VK_G);
        botonCerrar.setMnemonic(KeyEvent.VK_C);
        botonPdf.setToolTipText("Guarda el informe en un fichero PDF");
        botonPdf.addActionListener(e -> guardarPdf());
        botonCerrar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(botonPdf);
        botones.add(botonCerrar);

        add(visor, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        // Escape cierra el diálogo
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setSize(1150, 720);
        setLocationRelativeTo(ventana);
    }

    private void guardarPdf() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar informe en PDF");
        selector.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        selector.setSelectedFile(new File("informe_alquileres.pdf"));

        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fichero = selector.getSelectedFile();
            if (!fichero.getName().toLowerCase().endsWith(".pdf")) {
                fichero = new File(fichero.getParentFile(), fichero.getName() + ".pdf");
            }
            try {
                GeneradorInforme.exportarPdf(informe, fichero.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Informe guardado en:\n" + fichero.getAbsolutePath(),
                        "Informe guardado", JOptionPane.INFORMATION_MESSAGE);
            } catch (JRException ex) {
                JOptionPane.showMessageDialog(this, "No se ha podido guardar el PDF:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
