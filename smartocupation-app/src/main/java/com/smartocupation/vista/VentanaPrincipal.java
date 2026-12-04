package com.smartocupation.vista;

import com.smartocupation.componentes.SelectorRangoFechas;
import com.smartocupation.dao.LocalDAO;
import com.smartocupation.informe.GeneradorInforme;
import com.smartocupation.modelo.Alquiler;
import com.smartocupation.modelo.Local;
import com.smartocupation.servicio.BuscadorAlquileres;
import net.sf.jasperreports.engine.JRException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Ventana principal de la aplicación. He puesto todo aquí (filtros, tabla, detalle e informe)
 * para usar el mínimo de ventanas, y los avisos al usuario los muestro con diálogos JOptionPane.
 */
public class VentanaPrincipal extends JFrame {

    private static final String TODOS_LOCALES = "Todos los locales";
    private static final String[] ESTADOS = {"Todos", "Al corriente", "Pendiente", "Impagado", "Finalizado"};
    private static final NumberFormat EUROS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BuscadorAlquileres buscador;
    private final LocalDAO localDAO;

    // filtros
    private final SelectorRangoFechas selectorRango = new SelectorRangoFechas();
    private final JComboBox<Object> comboLocal = new JComboBox<>();
    private final JComboBox<String> comboEstado = new JComboBox<>(ESTADOS);
    private final JButton botonBuscar = new JButton("Buscar");
    private final JButton botonLimpiar = new JButton("Limpiar");

    // resultados
    private final ModeloTablaAlquileres modelo = new ModeloTablaAlquileres();
    private final JTable tabla = new JTable(modelo);
    private final PanelDetalle panelDetalle = new PanelDetalle();
    private final JLabel etiquetaResumen = new JLabel(" ");
    private final JButton botonInforme = new JButton("Generar informe");

    private JMenuItem menuBuscar;
    private JMenuItem menuInforme;

    // guardo los filtros de la última búsqueda para ponerlos en el informe
    private String filtroRango;
    private String filtroLocal;
    private String filtroEstado;

    private boolean cargando = true; // para no buscar mientras se rellenan los combos

    public VentanaPrincipal(BuscadorAlquileres buscador, LocalDAO localDAO) {
        this.buscador = buscador;
        this.localDAO = localDAO;

        setTitle("SmartOcupation - Consulta de alquileres");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // se pregunta antes de salir
        setMinimumSize(new Dimension(1000, 640));

        setJMenuBar(crearMenu());
        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.setBorder(new EmptyBorder(10, 10, 6, 10));
        contenido.add(crearPanelFiltros(), BorderLayout.NORTH);
        contenido.add(crearPanelResultados(), BorderLayout.CENTER);
        contenido.add(crearBarraInferior(), BorderLayout.SOUTH);
        setContentPane(contenido);

        configurarTabla();
        registrarEventos();
        cargarLocales();

        // al abrir cargo directamente los alquileres del último año
        selectorRango.setRangoRapido(3);
        cargando = false;

        setSize(1180, 760);
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(this::buscar);
    }

    // construcción de la ventana

    private JMenuBar crearMenu() {
        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setMnemonic(KeyEvent.VK_A);

        menuBuscar = new JMenuItem("Buscar alquileres");
        menuBuscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        menuBuscar.addActionListener(e -> buscar());

        JMenuItem menuLimpiar = new JMenuItem("Limpiar filtros");
        menuLimpiar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        menuLimpiar.addActionListener(e -> limpiar());

        menuInforme = new JMenuItem("Generar informe");
        menuInforme.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
        menuInforme.addActionListener(e -> generarInforme());

        JMenuItem menuSalir = new JMenuItem("Salir");
        menuSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        menuSalir.addActionListener(e -> salir());

        menuArchivo.add(menuBuscar);
        menuArchivo.add(menuLimpiar);
        menuArchivo.add(menuInforme);
        menuArchivo.addSeparator();
        menuArchivo.add(menuSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        menuAyuda.setMnemonic(KeyEvent.VK_Y);
        JMenuItem menuAtajos = new JMenuItem("Atajos de teclado");
        menuAtajos.addActionListener(e -> mostrarAtajos());
        JMenuItem menuAcerca = new JMenuItem("Acerca de");
        menuAcerca.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        menuAcerca.addActionListener(e -> mostrarAcercaDe());
        menuAyuda.add(menuAtajos);
        menuAyuda.add(menuAcerca);

        JMenuBar barra = new JMenuBar();
        barra.add(menuArchivo);
        barra.add(menuAyuda);
        return barra;
    }

    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Filtros de búsqueda"));

        JLabel etiquetaLocal = new JLabel("Local:");
        JLabel etiquetaEstado = new JLabel("Estado de cobro:");
        etiquetaLocal.setDisplayedMnemonic(KeyEvent.VK_O);
        etiquetaLocal.setLabelFor(comboLocal);
        etiquetaEstado.setDisplayedMnemonic(KeyEvent.VK_E);
        etiquetaEstado.setLabelFor(comboEstado);

        comboLocal.setToolTipText("Local de SmartOcupation donde se hizo el alquiler");
        comboEstado.setToolTipText("Situación de los cobros del alquiler");
        botonBuscar.setMnemonic(KeyEvent.VK_B);
        botonLimpiar.setMnemonic(KeyEvent.VK_L);
        botonBuscar.setToolTipText("Buscar alquileres con estos filtros (F5 o Intro)");
        botonLimpiar.setToolTipText("Volver a los filtros iniciales (Ctrl+L)");

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        panel.add(selectorRango, c);

        c.gridy = 1; c.gridwidth = 1;
        c.gridx = 0; panel.add(etiquetaLocal, c);
        c.gridx = 1; panel.add(comboLocal, c);
        c.gridx = 2; panel.add(etiquetaEstado, c);
        c.gridx = 3; panel.add(comboEstado, c);

        // botones a la derecha
        JPanel botones = new JPanel(new GridLayout(2, 1, 0, 6));
        botones.add(botonBuscar);
        botones.add(botonLimpiar);
        c.gridx = 4; c.gridy = 0; c.gridheight = 2; c.weightx = 1;
        c.anchor = GridBagConstraints.EAST;
        panel.add(botones, c);
        return panel;
    }

    private JSplitPane crearPanelResultados() {
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(new TitledBorder("Alquileres encontrados"));
        panelDetalle.setBorder(new EmptyBorder(4, 0, 0, 0));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTabla, panelDetalle);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        return split;
    }

    private JPanel crearBarraInferior() {
        JPanel barra = new JPanel(new BorderLayout());
        botonInforme.setMnemonic(KeyEvent.VK_G);
        botonInforme.setToolTipText("Informe de los alquileres de la tabla (Ctrl+I)");
        barra.add(etiquetaResumen, BorderLayout.CENTER);
        barra.add(botonInforme, BorderLayout.EAST);
        return barra;
    }

    private void configurarTabla() {
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(false);
        tabla.setRowSorter(new TableRowSorter<>(modelo)); // ordenar al pulsar la cabecera
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setToolTipText("Doble clic para ver el informe de un alquiler");

        // pongo las fechas en formato español y los euros alineados a la derecha
        tabla.setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object valor) {
                setText(valor == null ? "" : ((LocalDate) valor).format(FECHA));
            }
        });
        DefaultTableCellRenderer renderEuros = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object valor) {
                setText(valor == null ? "" : EUROS.format(valor));
            }
        };
        renderEuros.setHorizontalAlignment(SwingConstants.RIGHT);
        tabla.setDefaultRenderer(BigDecimal.class, renderEuros);
        tabla.getColumnModel().getColumn(8).setCellRenderer(new RenderEstado());

        int[] anchos = {110, 100, 55, 200, 100, 80, 105, 95, 130};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    // eventos

    private void registrarEventos() {
        // botones
        botonBuscar.addActionListener(e -> buscar());
        botonLimpiar.addActionListener(e -> limpiar());
        botonInforme.addActionListener(e -> generarInforme());
        getRootPane().setDefaultButton(botonBuscar); // Intro = buscar

        // al cambiar el local o el estado vuelvo a buscar sin tener que pulsar Buscar
        comboLocal.addActionListener(e -> { if (!cargando) buscar(); });
        comboEstado.addActionListener(e -> { if (!cargando) buscar(); });

        // escucho el evento de mi componente: solo dejo buscar si el rango es válido
        selectorRango.addPropertyChangeListener(SelectorRangoFechas.PROP_RANGO_VALIDO, e -> {
            boolean valido = (Boolean) e.getNewValue();
            botonBuscar.setEnabled(valido);
            menuBuscar.setEnabled(valido);
        });

        // al seleccionar una fila se muestran sus datos en las pestañas de abajo
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                panelDetalle.mostrar(alquilerSeleccionado());
            }
        });

        // con doble clic en una fila saco el informe solo de ese alquiler
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && alquilerSeleccionado() != null) {
                    Alquiler a = alquilerSeleccionado();
                    mostrarInforme(List.of(a), a.getFechaEntrada().format(FECHA), a.getLocal().getNombre(),
                            a.getEstadoCobro(), "Alquiler " + a.getNumExpediente());
                }
            }
        });

        // Escape en la tabla quita la selección
        tabla.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "quitarSeleccion");
        tabla.getActionMap().put("quitarSeleccion", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabla.clearSelection();
            }
        });

        // cerrar con la X de la ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
    }

    // acciones

    private void cargarLocales() {
        comboLocal.addItem(TODOS_LOCALES);
        try {
            for (Local l : localDAO.listar()) {
                comboLocal.addItem(l);
            }
        } catch (SQLException ex) {
            errorBaseDatos(ex);
        }
    }

    private void buscar() {
        if (!selectorRango.isRangoValido()) {
            JOptionPane.showMessageDialog(this, "Revisa el rango de fechas: indica las dos fechas y que\n"
                    + "la de inicio no sea posterior a la de fin.", "Rango no válido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer idLocal = (comboLocal.getSelectedItem() instanceof Local l) ? l.getId() : null;
        String estado = comboEstado.getSelectedIndex() == 0 ? null : (String) comboEstado.getSelectedItem();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            List<Alquiler> lista = buscador.buscar(selectorRango.getFechaInicio(), selectorRango.getFechaFin(), idLocal, estado);
            modelo.setAlquileres(lista);

            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
            filtroRango = "del " + f.format(selectorRango.getFechaInicio()) + " al " + f.format(selectorRango.getFechaFin());
            filtroLocal = comboLocal.getSelectedItem().toString();
            filtroEstado = (String) comboEstado.getSelectedItem();

            actualizarResumen(lista);
            if (lista.isEmpty()) {
                panelDetalle.mostrar(null);
                JOptionPane.showMessageDialog(this, "No hay alquileres con fecha de entrada " + filtroRango
                        + "\ncon los filtros elegidos.", "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            } else {
                tabla.setRowSelectionInterval(0, 0); // se muestra el más reciente
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rango no válido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            errorBaseDatos(ex);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void actualizarResumen(List<Alquiler> lista) {
        BigDecimal cobrado = BigDecimal.ZERO;
        BigDecimal pendiente = BigDecimal.ZERO;
        long impagados = 0;
        for (Alquiler a : lista) {
            cobrado = cobrado.add(a.getImporteCobrado());
            pendiente = pendiente.add(a.getImportePendiente());
            if ("Impagado".equals(a.getEstadoCobro())) impagados++;
        }
        etiquetaResumen.setText(String.format("  %d alquileres   ·   Cobrado: %s   ·   Pendiente de cobro: %s   ·   Impagados: %d",
                lista.size(), EUROS.format(cobrado), EUROS.format(pendiente), impagados));
        botonInforme.setEnabled(!lista.isEmpty());
        menuInforme.setEnabled(!lista.isEmpty());
    }

    private void limpiar() {
        cargando = true;
        selectorRango.setRangoRapido(3);
        comboLocal.setSelectedIndex(0);
        comboEstado.setSelectedIndex(0);
        cargando = false;
        modelo.setAlquileres(List.of());
        panelDetalle.mostrar(null);
        etiquetaResumen.setText("  Filtros reiniciados. Pulsa Buscar para consultar.");
        botonInforme.setEnabled(false);
        menuInforme.setEnabled(false);
    }

    private void generarInforme() {
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Primero haz una búsqueda con resultados.",
                    "Informe", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        mostrarInforme(modelo.getAlquileres(), filtroRango, filtroLocal, filtroEstado, "Informe de alquileres");
    }

    /** Genera el informe con JasperReports y lo abre en el diálogo con el visor. */
    private void mostrarInforme(List<Alquiler> alquileres, String rango, String local, String estado, String titulo) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            new DialogoInforme(this, titulo, GeneradorInforme.generar(alquileres, rango, local, estado)).setVisible(true);
        } catch (JRException ex) {
            JOptionPane.showMessageDialog(this, "No se ha podido generar el informe:\n" + ex.getMessage(),
                    "Error en el informe", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private Alquiler alquilerSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.getAlquiler(tabla.convertRowIndexToModel(fila));
    }

    private void errorBaseDatos(SQLException ex) {
        JOptionPane.showMessageDialog(this, "No se ha podido consultar la base de datos.\n"
                + "Comprueba que MySQL está arrancado en XAMPP y que existe la base de datos smartocupation.\n\n"
                + "Detalle: " + ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAtajos() {
        JOptionPane.showMessageDialog(this,
                "F5 o Intro  -  Buscar\nCtrl+L  -  Limpiar filtros\nCtrl+I  -  Generar informe\n"
              + "Doble clic en una fila  -  Informe de ese alquiler\nEsc  -  Quitar selección / cerrar informe\n"
              + "F1  -  Acerca de\nCtrl+Q  -  Salir",
                "Atajos de teclado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(this,
                "SmartOcupation - Consulta de alquileres\nVersión 1.0\n\n"
              + "Trabajo de enfoque de Desarrollo de Interfaces (2º DAM)",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void salir() {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres cerrar la aplicación?",
                "Salir", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
