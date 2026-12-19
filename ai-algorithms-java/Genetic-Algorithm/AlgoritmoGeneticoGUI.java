import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class AlgoritmoGeneticoGUI extends JFrame {

    private JTextField campoObjetivo, campoTamanoPoblacion, campoMaxGeneraciones;
    private JButton botonIniciar;
    private JTextArea areaResultados, areaMejores;
    private JScrollPane scrollResultados, scrollMejores;

    public AlgoritmoGeneticoGUI() {
        super("Algoritmo Genético de Palabras");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Encabezado
        JPanel panelCabecera = new JPanel();
        panelCabecera.setBackground(new Color(46, 139, 87)); 
        panelCabecera.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panelCabecera.setBorder(new EmptyBorder(10, 10, 10, 10));

        panelCabecera.add(crearCampoConEtiqueta("Cadena Objetivo:", 20));
        campoObjetivo = (JTextField) ((JPanel) panelCabecera.getComponent(0)).getComponent(1);

        panelCabecera.add(crearCampoConEtiqueta("Tamaño Población:", 8));
        campoTamanoPoblacion = (JTextField) ((JPanel) panelCabecera.getComponent(1)).getComponent(1);

        panelCabecera.add(crearCampoConEtiqueta("Max. Generaciones (opcional):", 8));
        campoMaxGeneraciones = (JTextField) ((JPanel) panelCabecera.getComponent(2)).getComponent(1);

        botonIniciar = new JButton("INICIAR");
        botonIniciar.setFont(new Font("Arial", Font.BOLD, 14));
        panelCabecera.add(botonIniciar);

        add(panelCabecera, BorderLayout.NORTH);

        // Resultados
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Monospaced", Font.PLAIN, 12));
        scrollResultados = new JScrollPane(areaResultados);
        
        areaMejores = new JTextArea();
        areaMejores.setEditable(false);
        areaMejores.setFont(new Font("Monospaced", Font.BOLD, 12));
        scrollMejores = new JScrollPane(areaMejores);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollResultados, scrollMejores);
        splitPane.setResizeWeight(0.75); 
        splitPane.setBorder(new EmptyBorder(10,10,10,10));

        add(splitPane, BorderLayout.CENTER);

        botonIniciar.addActionListener(e -> iniciarAlgoritmo());
    }
    
    private JPanel crearCampoConEtiqueta(String textoEtiqueta, int anchoCampo) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setOpaque(false); 
        JLabel etiqueta = new JLabel(textoEtiqueta);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField campo = new JTextField(anchoCampo);
        panel.add(etiqueta);
        panel.add(campo);
        return panel;
    }

    private void iniciarAlgoritmo() {
        // Validación de entradas
        String objetivo = campoObjetivo.getText();
        if (objetivo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cadena objetivo no puede estar vacía.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int tamanoPoblacion;
        try {
            tamanoPoblacion = Integer.parseInt(campoTamanoPoblacion.getText());
            if (tamanoPoblacion < 10) { // Necesitamos al menos 10 para la selección
                 JOptionPane.showMessageDialog(this, "El tamaño de la población debe ser al menos 10.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese un número válido para el tamaño de la población.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int maxGeneraciones = Integer.MAX_VALUE;
        if (!campoMaxGeneraciones.getText().trim().isEmpty()) {
            try {
                maxGeneraciones = Integer.parseInt(campoMaxGeneraciones.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Por favor, ingrese un número válido para las generaciones máximas.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        areaResultados.setText("");
        areaMejores.setText("");
        botonIniciar.setEnabled(false);
        campoObjetivo.setEnabled(false);
        campoTamanoPoblacion.setEnabled(false);
        campoMaxGeneraciones.setEnabled(false);

        final int finalMaxGeneraciones = maxGeneraciones;
        SwingWorker<String, String> worker = new SwingWorker<>() {
            protected String doInBackground() throws Exception {
                Poblacion poblacion = new Poblacion(objetivo, tamanoPoblacion);
                int generacion = 1;
                int aptitudMaximaPosible = objetivo.length() * 2;

                while (generacion <= finalMaxGeneraciones) {
                    poblacion.evolucionar();
                    Individuo mejorIndividuo = poblacion.getMejorIndividuo();
                    
                    StringBuilder sbResultados = new StringBuilder();
                    sbResultados.append("--- GENERACIÓN ").append(generacion).append(" ---\n");
                    for(Individuo ind : poblacion.getIndividuos()){
                        sbResultados.append(String.format("Individuo: %s | Aptitud: %d\n", ind.getCromosoma(), ind.getAptitud()));
                    }
                    
                    StringBuilder sbMejores = new StringBuilder();
                    sbMejores.append("--- GENERACIÓN ").append(generacion).append(" ---\n");
                    sbMejores.append(String.format("Mejor: %s\nAptitud: %d\n\n", mejorIndividuo.getCromosoma(), mejorIndividuo.getAptitud()));
                    
                    publish(sbResultados.toString(), sbMejores.toString());

                    // Condición de parada
                    if (mejorIndividuo.getAptitud() == aptitudMaximaPosible) {
                        return String.format("ENCONTRADO,\n\nCoincidencia encontrada en la generación %d.\n\nIndividuo: %s", generacion, mejorIndividuo.getCromosoma());
                    }
                    generacion++;
                }
                return "Límite de generaciones alcanzado sin encontrar la solución.";
            }

            public void process(List<String> chunks) {
                // Actualiza la UI con los datos de cada generación
                areaResultados.append(chunks.get(0) + "\n");
                areaMejores.append(chunks.get(1));
                // Auto-scroll hacia el final
                areaResultados.setCaretPosition(areaResultados.getDocument().getLength());
                areaMejores.setCaretPosition(areaMejores.getDocument().getLength());
            }
            
            public void done() {
                try {
                    String resultadoFinal = get();
                    areaMejores.append("\n====================\n" + resultadoFinal);
                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                    areaMejores.append("\n====================\nError durante la ejecución del algoritmo.");
                } finally {
                    botonIniciar.setEnabled(true);
                    campoObjetivo.setEnabled(true);
                    campoTamanoPoblacion.setEnabled(true);
                    campoMaxGeneraciones.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AlgoritmoGeneticoGUI().setVisible(true);
        });
    }
}