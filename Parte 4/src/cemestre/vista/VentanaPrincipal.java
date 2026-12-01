package cemestre.vista;

import cemestre.io.AdaptadorProlog;
import cemestre.io.FuenteCombinaciones;
import cemestre.io.Lector;
import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.Curso;
import cemestre.orden.CriterioOrden;
import cemestre.orden.OrdenPorCreditos;
import cemestre.orden.OrdenPorDias;
import cemestre.orden.OrdenPorHoraInicio;
import cemestre.orden.OrdenPorHuecos;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;

// Ventana principal del programa
public class VentanaPrincipal extends JFrame {

    // Carpeta donde Prolog deja sus resultados
    private static final String CARPETA_PROLOG = buscarCarpetaProlog();

    // Busca "Parte 3/data" a partir de donde está el .jar
    private static String buscarCarpetaProlog() {
        List<File> candidatas = new ArrayList<>();
        try {
            File jar = new File(VentanaPrincipal.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File carpetaJar = jar.isFile() ? jar.getParentFile() : jar;
            candidatas.add(new File(carpetaJar.getParentFile(), "Parte 3/data"));
        } catch (Exception e) {
            // si no se puede saber dónde está el jar, se usa solo la carpeta actual
        }
        candidatas.add(new File("../Parte 3/data"));
        for (File carpeta : candidatas) {
            if (carpeta.isDirectory()) {
                return carpeta.getPath() + File.separator;
            }
        }
        return "../Parte 3/data/";
    }

    // Nombres de las dos vistas del panel derecho (CardLayout)
    private static final String VISTA_HORARIO = "HORARIO";
    private static final String VISTA_DETALLE = "DETALLE";

    // Todas las combinaciones del archivo cargado, en el orden en que vienen
    private List<Combinacion> combinaciones = new ArrayList<>();

    // Componentes de la ventana
    private final DefaultListModel<Combinacion> modeloLista = new DefaultListModel<>(); // datos que muestra la lista
    private final JList<Combinacion> lista = new JList<>(modeloLista);
    private final JComboBox<CriterioOrden> selectorCriterio = new JComboBox<>();
    private final JLabel resumen = new JLabel("Cargue un archivo de Prolog");
    private final JTextArea detalle = new JTextArea();

    // Panel derecho intercambiable entre Horario y Detalle
    private final CardLayout vistasDerecha = new CardLayout();
    private final JPanel panelVistas = new JPanel(vistasDerecha);
    private final PanelHorario panelHorario = new PanelHorario();

    public VentanaPrincipal() {
        super("CEmestre - Constructor de horarios");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null); // centra la ventana en la pantalla

        // Los cuatro criterios se agregan al selector
        selectorCriterio.addItem(new OrdenPorDias());
        selectorCriterio.addItem(new OrdenPorHuecos());
        selectorCriterio.addItem(new OrdenPorHoraInicio());
        selectorCriterio.addItem(new OrdenPorCreditos());

        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearPanelCentral(), BorderLayout.CENTER);
        add(resumen, BorderLayout.SOUTH);
        resumen.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }

    // Botones de carga y selector de criterio
    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton botonCE = new JButton("Cargar CE");
        JButton botonPI = new JButton("Cargar PI");
        JButton botonAbrir = new JButton("Abrir archivo...");

        // Cada botón llama a cargar con la ruta del archivo correspondiente
        botonCE.addActionListener(e -> cargar(CARPETA_PROLOG + "salida_CE.json"));
        botonPI.addActionListener(e -> cargar(CARPETA_PROLOG + "salida_PI.json"));
        botonAbrir.addActionListener(e -> elegirArchivo());

        // Cada vez que se cambia el criterio se vuelve a ordenar la lista
        selectorCriterio.addActionListener(e -> ordenarYMostrar());

        barra.add(botonCE);
        barra.add(botonPI);
        barra.add(botonAbrir);
        barra.add(new JLabel("   Ordenar por:"));
        barra.add(selectorCriterio);
        return barra;
    }

    // Lista a la izquierda y vistas (Horario / Detalle) a la derecha, separados por una barra que se puede mover
    private JSplitPane crearPanelCentral() {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // solo se elige una combinación a la vez
        lista.setCellRenderer(new RenderCombinacion());
        // Cuando se elige una combinación se actualizan tanto el horario como el detalle
        lista.addListSelectionListener(e -> mostrarSeleccion(lista.getSelectedValue()));

        JSplitPane panel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(lista), crearPanelDerecho());
        panel.setDividerLocation(500);
        return panel;
    }

    // Panel derecho con los botones Horario / Detalle arriba y las dos vistas debajo
    private JPanel crearPanelDerecho() {
        JPanel barraVistas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JToggleButton botonHorario = new JToggleButton("Horario");
        JToggleButton botonDetalle = new JToggleButton("Detalle");

        // ButtonGroup garantiza que solo uno de los dos botones esté activo a la vez
        ButtonGroup grupoVistas = new ButtonGroup();
        grupoVistas.add(botonHorario);
        grupoVistas.add(botonDetalle);
        botonHorario.setSelected(true);

        botonHorario.addActionListener(e -> vistasDerecha.show(panelVistas, VISTA_HORARIO));
        botonDetalle.addActionListener(e -> vistasDerecha.show(panelVistas, VISTA_DETALLE));

        barraVistas.add(botonHorario);
        barraVistas.add(botonDetalle);

        // Vista de detalle en texto
        detalle.setEditable(false);
        detalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        panelVistas.add(panelHorario, VISTA_HORARIO);
        panelVistas.add(new JScrollPane(detalle), VISTA_DETALLE);
        vistasDerecha.show(panelVistas, VISTA_HORARIO);

        JPanel derecho = new JPanel(new BorderLayout());
        derecho.add(barraVistas, BorderLayout.NORTH);
        derecho.add(panelVistas, BorderLayout.CENTER);
        return derecho;
    }

    // Abre una ventana para buscar un archivo JSON en la computadora
    private void elegirArchivo() {
        JFileChooser selector = new JFileChooser(new File(CARPETA_PROLOG));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            cargar(selector.getSelectedFile().getPath());
        }
    }

    // Lee el archivo con el adaptador y muestra las combinaciones
    // Si hay un error se muestra un mensaje y la lista queda como estaba
    private void cargar(String ruta) {
        FuenteCombinaciones fuente = new AdaptadorProlog(new Lector(ruta));
        try {
            combinaciones = fuente.obtenerCombinaciones();
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error al cargar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ordenarYMostrar();
        actualizarResumen(ruta);
    }

    // Ordena una copia de las combinaciones con el criterio elegido y la pone en la lista
    private void ordenarYMostrar() {
        CriterioOrden criterio = (CriterioOrden) selectorCriterio.getSelectedItem();
        Combinacion seleccionada = lista.getSelectedValue(); // para volver a seleccionarla después

        List<Combinacion> ordenadas = new ArrayList<>(combinaciones);
        ordenadas.sort(criterio.getComparador());

        modeloLista.clear();
        for (Combinacion c : ordenadas) {
            modeloLista.addElement(c);
        }
        if (seleccionada != null && ordenadas.contains(seleccionada)) {
            lista.setSelectedValue(seleccionada, true);
        } else if (!ordenadas.isEmpty()) {
            lista.setSelectedIndex(0);
        }
    }

    // Texto de la parte de abajo con cuántas combinaciones hay de cada tipo
    private void actualizarResumen(String ruta) {
        int validas = 0;
        for (Combinacion c : combinaciones) {
            if (c.esValida()) {
                validas++;
            }
        }
        int rechazadas = combinaciones.size() - validas;
        resumen.setText(new File(ruta).getName() + "  |  " + combinaciones.size() + " combinaciones, "
                + validas + " válidas, " + rechazadas + " rechazadas");
    }

    // Actualiza tanto la vista de horario como la vista de detalle al cambiar de combinación
    private void mostrarSeleccion(Combinacion c) {
        mostrarDetalle(c);
        panelHorario.setCombinacion(c);
    }

    // Escribe en el panel derecho los cursos y horarios de la combinación elegida
    private void mostrarDetalle(Combinacion c) {
        if (c == null) {
            detalle.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Combinación ").append(c.getId()).append("\n");
        sb.append("Créditos: ").append(c.getCreditosTotales()).append("\n");
        sb.append("Estado: ").append(c.esValida() ? "Válida" : "Rechazada").append("\n");
        // Solo las rechazadas tienen razón, por eso se revisa el tipo
        if (c instanceof CombinacionRechazada) {
            CombinacionRechazada r = (CombinacionRechazada) c;
            sb.append("Razón: ").append(r.getRazon()).append("\n");
            sb.append("Detalle: ").append(r.getDetalle()).append("\n");
        }
        sb.append("\nCursos:\n");
        for (Curso curso : c.getCursos()) {
            sb.append("  ").append(curso.getCodigo()).append("  ").append(curso.getNombre())
              .append("  (grupo ").append(curso.getGrupo().getNumero())
              .append(", ").append(curso.getCreditos()).append(" créditos)\n");
            for (Bloque b : curso.getGrupo().getHorarios()) {
                sb.append("      ").append(b).append("\n");
            }
        }
        detalle.setText(sb.toString());
        detalle.setCaretPosition(0);
    }

    // Define cómo se ve cada fila de la lista
    // Las válidas se pintan en verde y las rechazadas en rojo
    private static class RenderCombinacion extends DefaultListCellRenderer {

        private static final Color VERDE = new Color(0, 120, 0);
        private static final Color ROJO = new Color(170, 0, 0);

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            Combinacion c = (Combinacion) value;
            if (!isSelected) {
                setForeground(c.esValida() ? VERDE : ROJO);
            }
            return this;
        }
    }
}
