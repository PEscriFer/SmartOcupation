package com.smartocupation.componentes;

import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import java.awt.*;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

/**
 * Componente para elegir un rango de fechas (desde - hasta).
 *
 * Lo he hecho a partir de dos JDateChooser de la librería JCalendar y les he añadido lo que
 * necesitaba la aplicación de SmartOcupation:
 *  - la fecha fin no puede ser anterior a la de inicio (se bloquea en el calendario)
 *  - aviso en rojo si el rango no es válido
 *  - un desplegable con rangos rápidos (último mes, últimos 3 meses...)
 *
 * Es un JavaBean: tiene constructor sin parámetros, es Serializable y sus propiedades
 * tienen get/set. Cuando cambia una fecha lanza eventos PropertyChange
 * ("fechaInicio", "fechaFin" y "rangoValido") para que la ventana que lo usa pueda reaccionar.
 */
public class SelectorRangoFechas extends JPanel implements Serializable {

    private static final long serialVersionUID = 1L;

    // nombres de las propiedades que se avisan con PropertyChange
    public static final String PROP_FECHA_INICIO = "fechaInicio";
    public static final String PROP_FECHA_FIN = "fechaFin";
    public static final String PROP_RANGO_VALIDO = "rangoValido";

    private static final String[] RANGOS_RAPIDOS =
            {"Personalizado", "Últimos 30 días", "Últimos 3 meses", "Último año", "Este año"};

    private final JLabel etiquetaInicio = new JLabel("Desde:");
    private final JLabel etiquetaFin = new JLabel("Hasta:");
    private final JDateChooser selectorInicio = new JDateChooser();
    private final JDateChooser selectorFin = new JDateChooser();
    private final JComboBox<String> comboRangos = new JComboBox<>(RANGOS_RAPIDOS);
    private final JLabel etiquetaAviso = new JLabel(" ");

    private String formatoFecha = "dd/MM/yyyy";
    private Color colorError = new Color(190, 30, 45);
    private boolean rangoValido = false;
    private boolean cambiandoDesdeCombo = false;

    public SelectorRangoFechas() {
        super(new GridBagLayout());
        configurarSelectores();
        colocarComponentes();

        // cuando el usuario cambia una fecha en cualquiera de los dos calendarios
        selectorInicio.addPropertyChangeListener("date", e -> fechaCambiada(PROP_FECHA_INICIO, e.getOldValue(), e.getNewValue()));
        selectorFin.addPropertyChangeListener("date", e -> fechaCambiada(PROP_FECHA_FIN, e.getOldValue(), e.getNewValue()));

        // al elegir un rango rápido se rellenan las dos fechas
        comboRangos.addActionListener(e -> aplicarRangoRapido(comboRangos.getSelectedIndex()));
    }

    private void configurarSelectores() {
        selectorInicio.setDateFormatString(formatoFecha);
        selectorFin.setDateFormatString(formatoFecha);
        selectorInicio.setPreferredSize(new Dimension(130, 28));
        selectorFin.setPreferredSize(new Dimension(130, 28));
        selectorInicio.setToolTipText("Fecha de entrada desde la que se buscan alquileres");
        selectorFin.setToolTipText("Fecha de entrada hasta la que se buscan alquileres (incluida)");
        comboRangos.setToolTipText("Rellena las dos fechas con un rango habitual");
        etiquetaInicio.setLabelFor(selectorInicio);
        etiquetaFin.setLabelFor(selectorFin);
        etiquetaAviso.setForeground(colorError);
        etiquetaAviso.setFont(etiquetaAviso.getFont().deriveFont(Font.PLAIN, 11f));
    }

    private void colocarComponentes() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; add(etiquetaInicio, c);
        c.gridx = 1; add(selectorInicio, c);
        c.gridx = 2; add(etiquetaFin, c);
        c.gridx = 3; add(selectorFin, c);
        c.gridx = 4; add(comboRangos, c);

        // fila de abajo para el aviso de error
        c.gridx = 1; c.gridy = 1; c.gridwidth = 4;
        add(etiquetaAviso, c);
    }

    /** Se llama cada vez que cambia una de las dos fechas. */
    private void fechaCambiada(String propiedad, Object anterior, Object nueva) {
        // bloqueo en el calendario de fin los días anteriores a la fecha de inicio
        selectorFin.setMinSelectableDate(getFechaInicio());

        // si el usuario toca una fecha a mano, pongo el combo en "Personalizado"
        if (!cambiandoDesdeCombo && comboRangos.getSelectedIndex() != 0) {
            comboRangos.setSelectedIndex(0);
        }

        firePropertyChange(propiedad, anterior, nueva);
        actualizarValidez();
    }

    /** Comprueba el rango, muestra el aviso y avisa si ha cambiado la validez. */
    private void actualizarValidez() {
        boolean anterior = rangoValido;
        Date inicio = getFechaInicio();
        Date fin = getFechaFin();

        if (inicio == null || fin == null) {
            rangoValido = false;
            etiquetaAviso.setText("Indica las dos fechas del rango");
        } else if (inicio.after(fin)) {
            rangoValido = false;
            etiquetaAviso.setText("La fecha de inicio es posterior a la fecha de fin");
        } else {
            rangoValido = true;
            etiquetaAviso.setText(" ");
        }
        firePropertyChange(PROP_RANGO_VALIDO, anterior, rangoValido);
    }

    private void aplicarRangoRapido(int opcion) {
        if (opcion == 0) {
            return; // personalizado: se dejan las fechas como estén
        }
        Calendar hoy = Calendar.getInstance();
        Calendar desde = (Calendar) hoy.clone();
        switch (opcion) {
            case 1 -> desde.add(Calendar.DAY_OF_MONTH, -30);
            case 2 -> desde.add(Calendar.MONTH, -3);
            case 3 -> desde.add(Calendar.YEAR, -1);
            case 4 -> desde.set(Calendar.DAY_OF_YEAR, 1);
        }
        cambiandoDesdeCombo = true;
        setFechaInicio(desde.getTime());
        setFechaFin(hoy.getTime());
        cambiandoDesdeCombo = false;
    }

    // propiedades del JavaBean

    public Date getFechaInicio() {
        return selectorInicio.getDate();
    }

    public void setFechaInicio(Date fecha) {
        selectorInicio.setDate(fecha);
    }

    public Date getFechaFin() {
        return selectorFin.getDate();
    }

    public void setFechaFin(Date fecha) {
        selectorFin.setDate(fecha);
    }

    /** true si están las dos fechas y la de inicio no es posterior a la de fin. */
    public boolean isRangoValido() {
        return rangoValido;
    }

    public String getTextoInicio() {
        return etiquetaInicio.getText();
    }

    public void setTextoInicio(String texto) {
        etiquetaInicio.setText(texto);
    }

    public String getTextoFin() {
        return etiquetaFin.getText();
    }

    public void setTextoFin(String texto) {
        etiquetaFin.setText(texto);
    }

    public String getFormatoFecha() {
        return formatoFecha;
    }

    public void setFormatoFecha(String formatoFecha) {
        this.formatoFecha = formatoFecha;
        selectorInicio.setDateFormatString(formatoFecha);
        selectorFin.setDateFormatString(formatoFecha);
    }

    public Color getColorError() {
        return colorError;
    }

    public void setColorError(Color colorError) {
        this.colorError = colorError;
        etiquetaAviso.setForeground(colorError);
    }

    public boolean isRangosRapidosVisibles() {
        return comboRangos.isVisible();
    }

    public void setRangosRapidosVisibles(boolean visibles) {
        comboRangos.setVisible(visibles);
    }

    /** Selecciona uno de los rangos rápidos (0 = personalizado ... 4 = este año). */
    public void setRangoRapido(int opcion) {
        comboRangos.setSelectedIndex(opcion);
    }

    /** Borra las dos fechas. */
    public void limpiar() {
        comboRangos.setSelectedIndex(0);
        setFechaInicio(null);
        setFechaFin(null);
    }

    @Override
    public void setEnabled(boolean activo) {
        super.setEnabled(activo);
        selectorInicio.setEnabled(activo);
        selectorFin.setEnabled(activo);
        comboRangos.setEnabled(activo);
    }
}
