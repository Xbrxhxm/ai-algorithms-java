import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

//MAIN
public class PlanoCartesiano extends JPanel {

    //ATRIBUTOS
    private List<int[]> puntos;
    private List<int[]> clusters;
    private List<Color> clusterColors;
    private Map<int[], Color> puntoColorMap;
    private boolean modoAgregarClusters;
    private boolean modoAgregarPuntosManual;
    private Color clusterColor;
    private int clustersRestantes;
    private JTextArea areaResultados;

    //CONSTRUCTOR 
    public PlanoCartesiano(JTextArea areaResultados) {

        //INICIALIZACION
        setBackground(Color.WHITE);
        puntos = new ArrayList<>();
        clusters = new ArrayList<>();
        clusterColors = new ArrayList<>();
        puntoColorMap = new HashMap<>();
        modoAgregarClusters = false;
        modoAgregarPuntosManual = false;
        clusterColor = Color.BLUE;
        clustersRestantes = 0;
        this.areaResultados = areaResultados;

        //MANEJA LA ENTRADA DEL RATON EN PUNTOS O CLUSTERS
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (modoAgregarClusters && clustersRestantes > 0) {
                    agregarCluster(e.getX(), e.getY());
                } else if (modoAgregarPuntosManual) {
                    agregarPunto(e.getX(), e.getY());
                }
            }
        });
    }

    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.LIGHT_GRAY);
        int width = getWidth();
        int height = getHeight();
        g2d.drawLine(width / 2, 0, width / 2, height);
        g2d.drawLine(0, height / 2, width, height / 2);

        //DIBUJAR LOS PUNTOS 
        for (int[] punto : puntos) {
            g.setColor(puntoColorMap.getOrDefault(punto, Color.RED));
            g.fillOval(punto[0] - 2, punto[1] - 2, 4, 4);
        }

        // DIBUJAR CLUSTERS
        for (int i = 0; i < clusters.size(); i++) {
            g.setColor(clusterColors.get(i));
            int[] cluster = clusters.get(i);
            drawTriangle(g2d, cluster[0], cluster[1], 10);
        }
    }


    //DIBUJA LA FIGURA TRIANGULO EN X,Y
    private void drawTriangle(Graphics2D g, int x, int y, int size) {
        int[] xPoints = { x, x - size / 2, x + size / 2 };
        int[] yPoints = { y - size / 2, y + size / 2, y + size / 2 };
        g.fillPolygon(xPoints, yPoints, 3);
    }

    //AÑADE UN CLUSTERS A LA LISTA Y COLOR 
    public void agregarCluster(int x, int y) {
        clusters.add(new int[]{x, y});
        clusterColors.add(clusterColor);
        clustersRestantes--;
        repaint();
        if (clustersRestantes == 0) {
            modoAgregarClusters = false;
            areaResultados.append("CLUSTERS AGREGADOS EXITOSAMENTE :)\n\n");
        }
    }

    //PARA AGREGAR CLUSTERS
    public void activarModoAgregarClusters(boolean activar, Color color, int numClusters) {
        modoAgregarClusters = activar;
        clusterColor = color;
        clustersRestantes = numClusters;
    }

    //CAMBIAR A MODO MANUAL
    public void activarModoAgregarPuntosManual(boolean activar) {
        modoAgregarPuntosManual = activar;
    }

    //DEVUELVE EL ESTADO ACTUAL SI ESTA EN MANUAL
    public boolean isModoAgregarPuntosManual() {
        return modoAgregarPuntosManual;
    }

    //GENERA PUNTOS ALEATORIOS Y LOS AGRGA AL PLANO
    public void agregarPuntosAleatorios(int cantidad) {
        Random rand = new Random();
        for (int i = 0; i < cantidad; i++) {
            int x = rand.nextInt(getWidth());
            int y = rand.nextInt(getHeight());
            agregarPunto(x, y);
        }
    }

    //LIMPIA TODOS LOS DATOS EN EL PLANO E INTERFAZ
    public void limpiarPlano() {
        puntos.clear();
        clusters.clear();
        clusterColors.clear();
        puntoColorMap.clear();
        areaResultados.setText("------------RESULTADOS------------\n");
        repaint();
    }

    //AÑADE UN PUNTO A LA LISTA Y SE ACTUALIZA LA VISTA
    public void agregarPunto(int x, int y) {
        puntos.add(new int[]{x, y});
        repaint();
    }

    //LISTA DE COLORES ALEATORIOS
    private List<Color> generarColores(int numColores) {
        List<Color> colores = new ArrayList<>();
        Random rand = new Random();
        
        for (int i = 0; i < numColores; i++) {
            colores.add(new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)));
        }
        
        return colores;
    }

    //ALGORITMO K MEANS
    public void ejecutarKMeans() {

        //GENERAN LOS COLORES PARA MAX 30 CLUSTERS
        int numClusters = clusters.size();
        clusterColors = generarColores(Math.min(30, numClusters));

        //VERIFICAR QUE ESTEN LOS DATOS CORRECTOS PARA INICIAR
        if (clusters.isEmpty() || puntos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "DEBE AGREGAR PUNTOS Y CLUSTERS ANTES DE EJECUTAR. ");
            return;
        }
    
        final int delay = 2000; //RETRAZO DE 2 SEG POR ITERACION
        final int[] iteracion = {0}; 
    
        // ARRAY PARA GUARDAR CLUSTERS CERCANOS
        int[] asignaciones = new int[puntos.size()];
        
        //TIMER DE ITERACION DE 2 SEG
        Timer timer = new Timer(delay, new ActionListener() {

            //CAMBIO DE ASIGNACION DE PUNTOS
            private boolean cambio = true;
    
            
            public void actionPerformed(ActionEvent e) {

                //DETIENE TIMER SI NO HAY MAS
                if (!cambio) {
                    ((Timer) e.getSource()).stop();
                    areaResultados.append("ALGORITMO FINALIZADO EN " + iteracion[0] + " ITERACIONES.\n");
                    return;
                }
                
                //INCREMENTA LA ITERACION
                iteracion[0]++;
                areaResultados.append("ITERACION " + iteracion[0] + ":\n");
                cambio = false;
                /*
                 *ASIGNACIONES DEL CLUSTER
                 */
                //ITERACION DE TODOS LOS PUNTOS
                for (int i = 0; i < puntos.size(); i++) {
                    int[] punto = puntos.get(i);//PUNTO ACTUAL
                    int clusterMasCercano = 0; //CLUSTER MAS CERCANO
                    double distanciaMinima = distanciaEuclidiana(punto, clusters.get(0)); //CALCULAR DISTACIA MAS CERCANA
                    
                    //ITERACION DE TODOS LOS CLUSTERS
                    for (int j = 1; j < clusters.size(); j++) {
                        double distancia = distanciaEuclidiana(punto, clusters.get(j)); //CALCULAR DISTACIA 

                        //ACTUALIZA EL CLUSTER MAS CERCAMO SI HAY UNO.
                        if (distancia < distanciaMinima) {
                            distanciaMinima = distancia;
                            clusterMasCercano = j;
                        }
                    }
                    
                    //MARCA EL CAMBIO DE CLUSTER SI SE CAMBIA A OTRO
                    if (asignaciones[i] != clusterMasCercano) {
                        cambio = true;
                        asignaciones[i] = clusterMasCercano;
                    }
    
                    //SE ACTUALIZA EL COLOR DE LOS PUNTOS BASADO AL CLUSTER
                    puntoColorMap.put(punto, clusterColors.get(clusterMasCercano));
                }
    
                //VUELVE A CALCULAR LA POSICION DE LOS CENTROIDES
                int[][] nuevosCentroides = new int[clusters.size()][2]; //ARREGLO PARA LOS NUEVOS CENTROIDES
                int[] conteoPuntos = new int[clusters.size()]; //NUMERO DE PUNTOS EN EL CLUSTER
                
                //SUMA DE COORDENADA EN CADA CLUSTER  Y CUENTA LOS PUNTOS EN EL
                for (int i = 0; i < puntos.size(); i++) {
                    int clusterAsignado = asignaciones[i];
                    nuevosCentroides[clusterAsignado][0] += puntos.get(i)[0];
                    nuevosCentroides[clusterAsignado][1] += puntos.get(i)[1];
                    conteoPuntos[clusterAsignado]++;
                }
                
                for (int j = 0; j < clusters.size(); j++) {
                    //NUEVA POSICION DE LOS PUNTOS EN CADA CLUSTER
                    if (conteoPuntos[j] != 0) {
                        nuevosCentroides[j][0] /= conteoPuntos[j];
                        nuevosCentroides[j][1] /= conteoPuntos[j];
                    }
                    
                    //REVISION DE CAMBIO DE CENTROIDE CAMBIADO
                    if (!Arrays.equals(clusters.get(j), nuevosCentroides[j])) {
                        cambio = true;
                    }
                    
                    
                    clusters.set(j, nuevosCentroides[j]);
                }
                
                //MOSTRAR COORDENADAS DE CADA CENTROIDE EN LA ITERACION
                for (int i = 0; i < clusters.size(); i++) {
                    areaResultados.append("Cords. cent. " + (i + 1) + ": (" + clusters.get(i)[0] + ", " + clusters.get(i)[1] + ")\n");
                }
                areaResultados.append("\n");
    
                //SE REINICIA EL PANEL
                SwingUtilities.invokeLater(() -> repaint());
            }
        });
        
        //INICIALIZACION DEL TIIMER 
        timer.start();
    }
    
    //CALCULAR LA DISTANCIA ENTRE DOS PUNTOS
    private double distanciaEuclidiana(int[] punto1, int[] punto2) {
        return Math.sqrt(Math.pow(punto1[0] - punto2[0], 2) + Math.pow(punto1[1] - punto2[1], 2));
    }
}
