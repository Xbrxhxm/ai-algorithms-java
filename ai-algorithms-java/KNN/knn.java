// Archivo: knn.java

/**
 * Ventana principal de la aplicación KNN.
 * Construye los controles de configuración, el panel de resultados y las vistas
 * 2D/3D. Los eventos de la interfaz delegan la generación y clasificación
 * de puntos al modelo PlanoKnn.
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javafx.embed.swing.JFXPanel;

public class knn extends JFrame {

    private int ratonX, ratonY;
    private PlanoKnn plano;
    private JTextArea areaResultados;
    private JSpinner spinnerPuntos, spinnerClases, spinnerK;
    private Visualizador3D visualizador3D;
    private JTextField campoCoordenadaZ;
    private JPanel panelCentral;
    private CardLayout cardLayout;
    private Plano2D panel2D;
    private boolean vista3DACTIVA = true;

    public knn() {
        setSize(1400, 700);
        setResizable(false);
        setUndecorated(true);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        new JFXPanel(); // Inicializa JavaFX

        // --- PANELES BÁSICOS ---
        JPanel panelSuperior = crearPanelSuperior();
        this.add(panelSuperior, BorderLayout.NORTH);

        JPanel panelResultados = crearPanelResultados();
        this.add(panelResultados, BorderLayout.EAST);


        plano = new PlanoKnn(areaResultados);

        visualizador3D = new Visualizador3D();
        plano.establecerVisualizador3D(visualizador3D);
        panel2D = new Plano2D(plano);

        plano.establecerPanel2D(panel2D);

        cardLayout = new CardLayout();
        panelCentral = new JPanel(cardLayout);
        panelCentral.add(visualizador3D.obtenerPanel(), "VISTA_3D"); // Carta 1
        panelCentral.add(panel2D, "VISTA_2D");                      // Carta 2

        JPanel panelLateral = crearPanelLateral();
        this.add(panelLateral, BorderLayout.WEST);

        this.add(panelCentral, BorderLayout.CENTER);

        setVisible(true);
    }

    /** Construye la barra superior y permite arrastrar la ventana sin decoración. */
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setPreferredSize(new Dimension(this.getWidth(), 45));

        panel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                ratonX = e.getX();
                ratonY = e.getY();
            }
        });
        panel.addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - ratonX, e.getYOnScreen() - ratonY);
            }
        });

        JLabel titulo = new JLabel("Visualizador K-NN 3D");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setForeground(new Color(210, 180, 140));
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(titulo, BorderLayout.CENTER);

        JButton btnSalir = new JButton("X");
        btnSalir.setBackground(new Color(30, 30, 30));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFocusPainted(false);
        btnSalir.setBorder(null);
        btnSalir.setFont(new Font("Arial", Font.BOLD, 20));
        btnSalir.addActionListener(e -> System.exit(0));
        panel.add(btnSalir, BorderLayout.EAST);

        return panel;
    }

    /** Crea los parámetros, botones y listeners que controlan la práctica. */
    private JPanel crearPanelLateral() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(86, 7, 12));
        panel.setPreferredSize(new Dimension(300, this.getHeight()));
        int yPos = 20;

        // --- CONTROLES ---
        JLabel lblPuntos = new JLabel("Número de Puntos:");
        lblPuntos.setForeground(Color.WHITE);
        lblPuntos.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPuntos.setBounds(20, yPos, 200, 30);
        panel.add(lblPuntos);
        yPos += 30;
        spinnerPuntos = new JSpinner(new SpinnerNumberModel(100, 1, 10000, 50));
        spinnerPuntos.setBounds(20, yPos, 260, 30);
        panel.add(spinnerPuntos);
        yPos += 50;

        JLabel lblClases = new JLabel("Número de Clases:");
        lblClases.setForeground(Color.WHITE);
        lblClases.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblClases.setBounds(20, yPos, 200, 30);
        panel.add(lblClases);
        yPos += 30;
        spinnerClases = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        spinnerClases.setBounds(20, yPos, 260, 30);
        panel.add(spinnerClases);
        yPos += 50;

        JLabel lblK = new JLabel("Valor de K (Vecinos):");
        lblK.setForeground(Color.WHITE);
        lblK.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblK.setBounds(20, yPos, 200, 30);
        panel.add(lblK);
        yPos += 30;
        spinnerK = new JSpinner(new SpinnerNumberModel(3, 1, 100, 1));
        spinnerK.setBounds(20, yPos, 260, 30);
        panel.add(spinnerK);
        yPos += 50;

        JLabel lblMetrica = new JLabel("Métrica de Distancia:");
        lblMetrica.setForeground(Color.WHITE);
        lblMetrica.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMetrica.setBounds(20, yPos, 200, 30);
        panel.add(lblMetrica);
        yPos += 30;
        String[] nombresMetricas = {"Euclidiana", "Manhattan", "Chebyshev", "Minkowski", "Coseno"};
        JComboBox<String> comboMetricas = new JComboBox<>(nombresMetricas);
        comboMetricas.setBounds(20, yPos, 260, 30);
        panel.add(comboMetricas);
        yPos += 50;

        JLabel lblZ = new JLabel("Coordenada Z (Modo Manual):");
        lblZ.setForeground(Color.WHITE);
        lblZ.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblZ.setBounds(20, yPos, 250, 30);
        panel.add(lblZ);
        yPos += 30;
        campoCoordenadaZ = new JTextField("0");
        campoCoordenadaZ.setBounds(20, yPos, 260, 30);
        panel.add(campoCoordenadaZ);
        yPos += 45;

        // --- BOTONES DE ACCIÓN (ORDEN LÓGICO) ---
        JButton btnGenerar = new JButton("Generar Puntos");
        btnGenerar.setBounds(20, yPos, 260, 35);
        panel.add(btnGenerar);
        yPos += 40;

        JButton btnManual = new JButton("Modo Manual");
        btnManual.setBounds(20, yPos, 260, 35);
        panel.add(btnManual);
        yPos += 40;

        JButton btnClasificar = new JButton("Clasificar Puntos");
        btnClasificar.setBounds(20, yPos, 260, 35);
        panel.add(btnClasificar);
        yPos += 40;

        JButton btnLimpiar = new JButton("Limpiar Todo");
        btnLimpiar.setBounds(20, yPos, 260, 35);
        panel.add(btnLimpiar);
        yPos += 55; // Deja un espacio

        // --- BOTONES DE VISTA (AL FINAL Y BIEN POSICIONADOS) ---
        JButton btnVista2D = new JButton("Ver en 2D");
        btnVista2D.setBounds(20, yPos, 125, 35);
        panel.add(btnVista2D);

        JButton btnVista3D = new JButton("Ver en 3D");
        btnVista3D.setBounds(155, yPos, 125, 35);
        panel.add(btnVista3D);

        // --- LÓGICA DE EVENTOS ---
        btnVista2D.addActionListener(e -> {
            cardLayout.show(panelCentral, "VISTA_2D");
            vista3DACTIVA = false; // <-- ACTUALIZAR ESTADO
            plano.desactivarModoManual3D();
            plano.desactivarModoManual2D();
        });
        btnVista3D.addActionListener(e -> {
            cardLayout.show(panelCentral, "VISTA_3D");
            vista3DACTIVA = true; // <-- ACTUALIZAR ESTADO
            plano.desactivarModoManual2D();
            plano.desactivarModoManual3D();
        });

        btnManual.addActionListener(e -> { // <-- LÓGICA INTELIGENTE
            if (vista3DACTIVA) {
                plano.activarModoManual3D();
            } else {
                plano.activarModoManual2D();
            }
        });

        btnGenerar.addActionListener(e -> {
            int numPuntos = (int) spinnerPuntos.getValue();
            int numClases = (int) spinnerClases.getValue();
            plano.generarPuntosEsfericos3D(numPuntos, numClases);
            panel2D.repaint();
        });

        btnManual.addActionListener(e -> plano.activarModoManual3D());

        btnClasificar.addActionListener(e -> {
            plano.ejecutarKNN((int) spinnerK.getValue());
            panel2D.repaint();
        });

        btnLimpiar.addActionListener(e -> {
            plano.limpiarTodo();
            panel2D.repaint();
        });

        Runnable actualizadorZ = () -> {
            try {
                double z = Double.parseDouble(campoCoordenadaZ.getText());
                plano.actualizarPuntoTemporalZ(z);
            } catch (NumberFormatException ex) {
                // No hacer nada
            }
        };
        campoCoordenadaZ.addActionListener(e -> actualizadorZ.run());
        campoCoordenadaZ.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { actualizadorZ.run(); }
        });

        comboMetricas.addActionListener(e -> {
            String seleccion = (String) comboMetricas.getSelectedItem();
            MetricasDeDistancia.MetricaDeDistancia nuevaMetrica = null;
            switch (seleccion) {
                case "Euclidiana": nuevaMetrica = new MetricasDeDistancia.DistanciaEuclidiana(); break;
                case "Manhattan": nuevaMetrica = new MetricasDeDistancia.DistanciaManhattan(); break;
                case "Chebyshev": nuevaMetrica = new MetricasDeDistancia.DistanciaChebyshev(); break;
                case "Coseno": nuevaMetrica = new MetricasDeDistancia.DistanciaCoseno(); break;
                case "Minkowski":
                    try {
                        String p_str = JOptionPane.showInputDialog(this, "Introduce el valor de p (entero >= 1):", "2");
                        if (p_str != null && !p_str.trim().isEmpty()) {
                            int p = Integer.parseInt(p_str);
                            nuevaMetrica = new MetricasDeDistancia.DistanciaMinkowski(p);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Valor de p inválido.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
            }
            if (nuevaMetrica != null) {
                plano.establecerMetricaDeDistancia(nuevaMetrica);
                if (plano.hayPuntosManuales()) {
                    plano.ejecutarKNN((int) spinnerK.getValue());
                    panel2D.repaint();
                }
            }
        });

        return panel;
    }

    /** Panel de texto donde se registran cambios de configuración y clasificaciones. */
    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout());
        areaResultados = new JTextArea("--------- KNN 3D - RESULTADOS ---------\n");
        areaResultados.setBackground(new Color(86, 7, 12));
        areaResultados.setForeground(Color.WHITE);
        areaResultados.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setPreferredSize(new Dimension(300, this.getHeight()));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /** Punto de entrada: inicia la interfaz en el hilo de eventos de Swing. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new knn());
    }
}