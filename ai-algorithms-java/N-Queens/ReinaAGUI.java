package Nreinas;
import javax.swing.*;
import java.awt.*;
import java.util.List;   
import java.util.Arrays; 

public class ReinaAGUI extends JFrame {

    private TableroPanel tableroPanel;
    private JSpinner nSpinner;
    private JSpinner poblacionSpinner;
    private JSpinner generacionesSpinner;
    private JButton iniciarButton;
    private JLabel statusLabel;
    
    // Componentes para el panel derecho
    private JTextArea topIndividuosTextArea;
    private JScrollPane scrollPane; // Panel con scroll

    private final Color COLOR_VINO = new Color(128, 0, 32); 

    public ReinaAGUI() {
        setTitle("N-Reinas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(COLOR_VINO);
        JLabel titleLabel = new JLabel("Problema de las N-Reinas");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        
        // Panel del Tablero (Izquierda)
        tableroPanel = new TableroPanel();

        // Panel del Top 10 (Derecha)
        topIndividuosTextArea = new JTextArea(" Listo para iniciar...\n");
        topIndividuosTextArea.setEditable(false);
        topIndividuosTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        // Asignar el JScrollPane al campo de la clase
        scrollPane = new JScrollPane(topIndividuosTextArea);
        scrollPane.setPreferredSize(new Dimension(300, 500)); 

        // Contenedor dividido
        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            tableroPanel,
            scrollPane // Usar la variable de clase
        );
        splitPane.setDividerLocation(510); 
        
        add(splitPane, BorderLayout.CENTER); 

        JPanel controlPanel = crearControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        // Configuración final
        pack();
        setLocationRelativeTo(null); 
        setVisible(true);
        tableroPanel.setTablero(8, null); 
    }
    
    private JPanel crearControlPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.LIGHT_GRAY.brighter());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setOpaque(false);

        nSpinner = new JSpinner(new SpinnerNumberModel(8, 4, 100, 1)); // Límite N subido a 100
        inputPanel.add(new JLabel("N (Reinas):"));
        inputPanel.add(nSpinner);

        poblacionSpinner = new JSpinner(new SpinnerNumberModel(100, 10, 1000, 10));
        inputPanel.add(new JLabel("Población:"));
        inputPanel.add(poblacionSpinner);

        generacionesSpinner = new JSpinner(new SpinnerNumberModel(1000, 10, 10000, 100));
        inputPanel.add(new JLabel("Max Gen:"));
        inputPanel.add(generacionesSpinner);

        mainPanel.add(inputPanel, BorderLayout.WEST);

        JPanel outputPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        outputPanel.setOpaque(false);
        
        iniciarButton = new JButton("Comenzar AG");
        iniciarButton.setBackground(new Color(0, 150, 0));
        iniciarButton.setForeground(Color.WHITE);
        iniciarButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        iniciarButton.addActionListener(e -> comenzarAlgoritmo());
        outputPanel.add(iniciarButton);

        statusLabel = new JLabel("Listo", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setForeground(COLOR_VINO); 
        outputPanel.add(statusLabel);
        
        mainPanel.add(outputPanel, BorderLayout.EAST);
        
        return mainPanel;
    }

     class ActualizacionGeneracion {
        final int generacion;
        final List<Individuo> top10;

        ActualizacionGeneracion(int generacion, List<Individuo> top10) {
            this.generacion = generacion;
            this.top10 = top10;
        }
    }

    private void comenzarAlgoritmo() {
        iniciarButton.setEnabled(false);
        statusLabel.setText("Calculando...");
        topIndividuosTextArea.setText(""); // Limpiar panel derecho

        int n = (Integer) nSpinner.getValue();
        int poblacion = (Integer) poblacionSpinner.getValue();
        int generaciones = (Integer) generacionesSpinner.getValue();
        
        // Hilo de trabajo para no congelar la GUI
        new SwingWorker<Individuo, ActualizacionGeneracion>() {
            
            
            protected Individuo doInBackground() throws Exception {
                AlgoritmoGenetico ag = new AlgoritmoGenetico(n, poblacion, generaciones);

                // Conectar el callback del AG al método "publish" de SwingWorker
                ag.setGenerationCallback((gen, listaTop) -> {
                    publish(new ActualizacionGeneracion(gen, listaTop));
                });
                
                return ag.resolver();
            }

           
            protected void process(List<ActualizacionGeneracion> chunks) {
                

                JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
                boolean estaAlFinal = (verticalBar.getValue() + verticalBar.getVisibleAmount() + 20) >= verticalBar.getMaximum();

               
                for (ActualizacionGeneracion actualizacion : chunks) {
                    
                    if (actualizacion.top10.isEmpty()) continue; // Omitir si está vacío
                  
                    Individuo mejor = actualizacion.top10.get(0);
                    tableroPanel.setTablero(mejor.getN(), mejor.getPosiciones());

                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("--- Generación: %d ---\n", actualizacion.generacion));
                    sb.append(String.format("Aptitud Óptima: %d\n\n", (n * (n - 1) / 2)));
                    
                    for (int i = 0; i < actualizacion.top10.size(); i++) {
                        Individuo ind = actualizacion.top10.get(i);
                        sb.append(String.format("#%02d (Apt: %d): %s\n",
                                (i + 1),
                                ind.getAptitud(),
                                Arrays.toString(ind.getPosiciones())));
                    }
                    sb.append("\n"); // Espacio entre generaciones

                    topIndividuosTextArea.append(sb.toString());

                    statusLabel.setText(String.format("Calculando... Gen: %d", actualizacion.generacion));
                }
                
                if (estaAlFinal) {
                    topIndividuosTextArea.setCaretPosition(topIndividuosTextArea.getDocument().getLength());
                }}
                

          
            protected void done() {
                try {
                    Individuo resultado = get(); // Obtener resultado final
                    
                    // Actualizar tablero con solución final
                    tableroPanel.setTablero(n, resultado.getPosiciones());
                    pack(); 

                    int aptitudMeta = n * (n - 1) / 2;
                    if (resultado.getAptitud() == aptitudMeta) {
                         statusLabel.setText(" Solución Óptima Encontrada (N=" + n + ")");
                         statusLabel.setForeground(new Color(0, 100, 0));
                    } else {
                         statusLabel.setText("Mejor Solución: Aptitud " + resultado.getAptitud() + "/" + aptitudMeta);
                         statusLabel.setForeground(Color.ORANGE.darker()); 
                    }
                    
                    // Escribir resultado final en el panel derecho
                    StringBuilder sb = new StringBuilder();
                    sb.append("--- RESULTADO FINAL ---\n");
                    sb.append(String.format("Aptitud Óptima: %d\n", aptitudMeta));
                    sb.append(String.format("Aptitud Lograda: %d\n\n", resultado.getAptitud()));
                    sb.append(String.format("Mejor Individuo:\n%s\n", Arrays.toString(resultado.getPosiciones())));
                    topIndividuosTextArea.append(sb.toString());
                    topIndividuosTextArea.setCaretPosition(topIndividuosTextArea.getDocument().getLength());
                    
                } catch (Exception ex) {
                    statusLabel.setText(" Error: " + ex.getMessage() );
                    statusLabel.setForeground(Color.RED.darker());
                    ex.printStackTrace();
                } finally {
                    iniciarButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new ReinaAGUI());
    }
}