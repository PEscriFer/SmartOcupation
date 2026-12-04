package com.smartocupation.vista;

import com.smartocupation.modelo.Alquiler;
import com.smartocupation.modelo.Cliente;
import com.smartocupation.modelo.Vivienda;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Panel de abajo con los datos del alquiler seleccionado en la tabla. Los he separado en
 * pestañas (alquiler, cliente y vivienda) para no tener que abrir otra ventana.
 */
public class PanelDetalle extends JTabbedPane {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat EUROS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

    private final JPanel panelAlquiler = crearPanel();
    private final JPanel panelCliente = crearPanel();
    private final JPanel panelVivienda = crearPanel();

    public PanelDetalle() {
        addTab("Alquiler", new JScrollPane(panelAlquiler));
        addTab("Cliente", new JScrollPane(panelCliente));
        addTab("Vivienda", new JScrollPane(panelVivienda));
        setMnemonicAt(0, 'A');
        setMnemonicAt(1, 'C');
        setMnemonicAt(2, 'V');
        mostrar(null);
    }

    private static JPanel crearPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return p;
    }

    /** Rellena las pestañas con el alquiler; con null se muestra un mensaje. */
    public void mostrar(Alquiler a) {
        panelAlquiler.removeAll();
        panelCliente.removeAll();
        panelVivienda.removeAll();

        if (a == null) {
            String texto = "Selecciona un alquiler de la tabla para ver sus datos";
            panelAlquiler.add(new JLabel(texto));
            panelCliente.add(new JLabel(texto));
            panelVivienda.add(new JLabel(texto));
        } else {
            datosAlquiler(a);
            datosCliente(a.getCliente());
            datosVivienda(a.getVivienda());
        }
        // añado una fila vacía al final que ocupa el espacio sobrante, así los datos quedan arriba
        for (JPanel p : new JPanel[]{panelAlquiler, panelCliente, panelVivienda}) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = 99;
            c.weighty = 1;
            p.add(Box.createGlue(), c);
        }
        revalidate();
        repaint();
    }

    private void datosAlquiler(Alquiler a) {
        int f = 0;
        f = campo(panelAlquiler, f, "Nº de expediente", a.getNumExpediente(), "Local", a.getLocal().getNombre());
        f = campo(panelAlquiler, f, "Fecha de entrada", a.getFechaEntrada().format(FECHA),
                "Salida prevista", a.getFechaSalidaPrevista().format(FECHA));
        f = campo(panelAlquiler, f, "Tiempo estimado", a.getMesesEstimados() + " meses",
                "Importe del contrato", EUROS.format(a.getImporteContrato()));
        f = campo(panelAlquiler, f, "Mensualidades cobradas", a.getMensualidadesCobradas() + " (" + EUROS.format(a.getImporteCobrado()) + ")",
                "Mensualidades pendientes", a.getMensualidadesPendientes() + " (" + EUROS.format(a.getImportePendiente()) + ")");
        campo(panelAlquiler, f, "Estado de cobro", a.getEstadoCobro(), "", "");
    }

    private void datosCliente(Cliente c) {
        int f = 0;
        f = campo(panelCliente, f, "Nombre", c.getNombreCompleto(), "DNI", c.getDni());
        f = campo(panelCliente, f, "Teléfono", c.getTelefono(), "Email", c.getEmail());
        f = campo(panelCliente, f, "Dirección de facturación", c.getDireccionFacturacion(), "Código postal", c.getCodigoPostal());
        campo(panelCliente, f, "Forma de pago", c.getMetodoPago(), "IBAN", c.getIban());
    }

    private void datosVivienda(Vivienda v) {
        int f = 0;
        f = campo(panelVivienda, f, "Referencia", v.getCodigoReferencia(), "Precio mensual", EUROS.format(v.getPrecioMensual()));
        f = campo(panelVivienda, f, "Dirección", v.getDireccion(), "Localidad", v.getLocalidad());
        campo(panelVivienda, f, "Superficie", v.getMetros() + " m²",
                "Distribución", v.getHabitaciones() + " habitaciones, " + v.getBanos() + (v.getBanos() == 1 ? " baño" : " baños"));
    }

    /** Añade una fila con dos parejas etiqueta-valor y devuelve la siguiente fila. */
    private int campo(JPanel panel, int fila, String etiqueta1, String valor1, String etiqueta2, String valor2) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 0, 3, 12);

        c.gridx = 0; panel.add(etiqueta(etiqueta1), c);
        c.gridx = 1; c.weightx = 0.5; panel.add(new JLabel(valor1), c);
        c.gridx = 2; c.weightx = 0; panel.add(etiqueta(etiqueta2), c);
        c.gridx = 3; c.weightx = 0.5; panel.add(new JLabel(valor2), c);
        return fila + 1;
    }

    private static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto.isEmpty() ? "" : texto + ":");
        l.setForeground(new Color(90, 90, 90));
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }
}
