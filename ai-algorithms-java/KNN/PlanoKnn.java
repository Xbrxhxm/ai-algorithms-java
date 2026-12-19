// Archivo: PlanoKnn.java

/**
 * Modelo y lógica principal de la práctica KNN.
 * Mantiene los puntos de referencia y los puntos añadidos manualmente,
 * genera conjuntos tridimensionales, ejecuta la clasificación por vecinos
 * más cercanos y comunica los resultados a las vistas 2D y 3D.
 */

import java.util.*;
import javax.swing.*;
import javafx.scene.paint.Color;

class PlanoKnn extends JPanel {
    private List<Punto> puntos;
    private List<Color> coloresClase;
    private boolean modoManual3D;
    private JTextArea areaResultados;
    private Random aleatorio;
    private List<Punto> vecinosDestacados;
    private Visualizador3D visualizador3D;
    private double zCoordenadaManual = 0;
    private List<Color> coloresActivos;
    private MetricasDeDistancia.MetricaDeDistancia metricaActual;
    private Plano2D panel2D; // <<-- 1. NUEVO ATRIBUTO

    public List<Punto> obtenerPuntos() {
        return this.puntos;
    }

    public List<Color> obtenerColoresClase() {
        return this.coloresClase;
    }

    public List<Punto> obtenerVecinosDestacados() {
        return this.vecinosDestacados;
    }
    // Cada punto conserva sus coordenadas, clase y procedencia (generado o manual).
    class Punto {
        double x, y, z;
        int claseAsignada;
        boolean esManual;

        Punto(double x, double y, double z, boolean esManual) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.claseAsignada = -1;
            this.esManual = esManual;
        }

        @Override
        public String toString() {
            return String.format("(%.1f, %.1f, %.1f)", x, y, z) + (esManual ? " [Manual]" : "");
        }
    }

    // Vecino asocia un punto de referencia con la distancia calculada al punto consultado.
    class Vecino implements Comparable<Vecino> {
        Punto punto;
        double distancia;

        Vecino(Punto punto, double distancia) {
            this.punto = punto;
            this.distancia = distancia;
        }

        public int compareTo(Vecino otro) {
            return Double.compare(this.distancia, otro.distancia);
        }

        @Override
        public String toString() {
            return punto.toString() + " - Distancia: " + String.format("%.2f", distancia);
        }
    }

    public PlanoKnn(JTextArea areaResultados) {
        this.areaResultados = areaResultados;
        this.puntos = new ArrayList<>();
        this.aleatorio = new Random();
        this.modoManual3D = false;
        this.vecinosDestacados = new ArrayList<>();
        this.metricaActual = new MetricasDeDistancia.DistanciaEuclidiana(); // Métrica por defecto
        coloresClase = generarColores(1000);
        this.coloresActivos = new ArrayList<>();
    }

    public void establecerVisualizador3D(Visualizador3D visualizador) {
        this.visualizador3D = visualizador;
    }
    public List<Color> obtenerColoresActivos() {
        return this.coloresActivos;
    }
    public void establecerPanel2D(Plano2D panel) {
        this.panel2D = panel;
    }

    public void establecerMetricaDeDistancia(MetricasDeDistancia.MetricaDeDistancia metrica) {
        this.metricaActual = metrica;
        areaResultados.append("Métrica de distancia cambiada a: " + metrica.toString() + "\n");
    }

    public boolean hayPuntosManuales() {
        for (Punto p : puntos) {
            if (p.esManual) return true;
        }
        return false;
    }

    private List<Color> generarColores(int numColores) {
        List<Color> colores = new ArrayList<>();
        for (int i = 0; i < numColores; i++) {
            colores.add(Color.rgb(aleatorio.nextInt(256), aleatorio.nextInt(256), aleatorio.nextInt(256)));
        }
        return colores;
    }

    /** Genera grupos de puntos alrededor de centros aleatorios en el espacio 3D. */
    public void generarPuntosEsfericos3D(int cantidad, int numClases) {
        limpiarTodoParcialmente();
        this.coloresActivos = coloresClase.subList(0, numClases);
        double radioEsfera = 100.0;
        double[][] centros = new double[numClases][3];
        for (int i = 0; i < numClases; i++) {
            centros[i][0] = (aleatorio.nextDouble() - 0.5) * 300;
            centros[i][1] = (aleatorio.nextDouble() - 0.5) * 300;
            centros[i][2] = (aleatorio.nextDouble() - 0.5) * 300;
        }
        for (int i = 0; i < numClases; i++) {
            Color colorClase = coloresClase.get(i);
            for (int j = 0; j < cantidad / numClases; j++) {
                // Coordenadas esféricas: theta y phi determinan la dirección del punto.
                double u = aleatorio.nextDouble();
                double v = aleatorio.nextDouble();
                double theta = 2 * Math.PI * u;
                double phi = Math.acos(2 * v - 1);
                // La raíz cúbica distribuye el radio para poblar el volumen de la esfera.
                double radioPunto = radioEsfera * Math.cbrt(aleatorio.nextDouble());

                double x = centros[i][0] + radioPunto * Math.sin(phi) * Math.cos(theta);
                double y = centros[i][1] + radioPunto * Math.sin(phi) * Math.sin(theta);
                double z = centros[i][2] + radioPunto * Math.cos(phi);

                Punto nuevoPunto = new Punto(x, y, z, false);
                nuevoPunto.claseAsignada = i;
                puntos.add(nuevoPunto);
                if (visualizador3D != null) {
                    visualizador3D.agregarPunto3D(x, y, z, colorClase, 4.0);
                }
            }
        }
        if (visualizador3D != null) {
            visualizador3D.mostrarLeyendaClases(coloresActivos);
        }
        areaResultados.append(puntos.size() + " puntos generados para " + numClases + " clases.\n");
    }

    public void activarModoManual3D() {
        modoManual3D = true;
        if (visualizador3D != null) {
            visualizador3D.activarModoManual(this::agregarPuntoManual3D);
        }
        areaResultados.append("Modo manual activado. Clic en el visualizador para agregar puntos.\n");
    }

    public void desactivarModoManual3D() {
        modoManual3D = false;
        if (visualizador3D != null) {
            visualizador3D.desactivarModoManual();
        }
        areaResultados.append("Modo manual desactivado.\n");
    }

    public void activarModoManual2D() {
        if (panel2D != null) {
            areaResultados.append("Modo manual 2D activado. Clic en el plano 2D para agregar puntos.\n");
            // Le pasamos al panel 2D el método que debe ejecutar cuando haya un clic.
            panel2D.activarModoManual(this::agregarPuntoManual2D);
        }
    }

    public void desactivarModoManual2D() {
        if (panel2D != null) {
            panel2D.desactivarModoManual();
            areaResultados.append("Modo manual 2D desactivado.\n");
        }
    }

    /** Convierte el clic de pantalla a coordenadas del modelo y fija Z=0. */
    private void agregarPuntoManual2D(int xPantalla, int yPantalla) {
        int centroX = panel2D.getWidth() / 2;
        int centroY = panel2D.getHeight() / 2;

        double xModelo = xPantalla - centroX;
        double yModelo = -(yPantalla - centroY);

        // Creamos el nuevo punto con Z=0
        Punto nuevoPunto = new Punto(xModelo, yModelo, 0, true);
        puntos.add(nuevoPunto);

        // Sincronizar vistas
        if (visualizador3D != null) {
            visualizador3D.agregarPunto3D(nuevoPunto.x, nuevoPunto.y, nuevoPunto.z, Color.MAGENTA, 8.0);
        }
        panel2D.repaint();

        areaResultados.append("Punto manual 2D agregado en: " + nuevoPunto + "\n");

        int respuesta = JOptionPane.showConfirmDialog(null,
                "¿Desea agregar otro punto manual en el plano 2D?", "Punto Agregado",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            panel2D.desactivarModoManual();
            areaResultados.append("Modo manual 2D desactivado.\n");
            desactivarModoManual2D();
        }
    }

    public void actualizarPuntoTemporalZ(double z) {
        this.zCoordenadaManual = z;
        if (visualizador3D != null) {
            visualizador3D.actualizarPuntoTemporalZ(z);
        }
    }

    /** Crea un punto manual usando la coordenada Z configurada en la interfaz. */
    private void agregarPuntoManual3D(double x, double y) {
        Punto nuevoPunto = new Punto(x, y, this.zCoordenadaManual, true);
        puntos.add(nuevoPunto);
        if (visualizador3D != null) {
            visualizador3D.agregarPunto3D(x, y, this.zCoordenadaManual, Color.MAGENTA, 8.0);
        }

        // <<-- 3. LÍNEAS AÑADIDAS
        if (panel2D != null) {
            panel2D.repaint(); // Avisa al panel 2D que se redibuje
        }

        areaResultados.append("Punto manual agregado en: " + nuevoPunto + "\n");
        int respuesta = JOptionPane.showConfirmDialog(null,
                "¿Desea agregar otro punto manual?", "Punto Agregado",
                JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            desactivarModoManual3D();
        }
    }

    /**
     * Clasifica cada punto manual comparándolo únicamente con los puntos generados.
     * Ordena los vecinos por distancia y utiliza los primeros K para votar la clase.
     */
    public void ejecutarKNN(int k) {
        vecinosDestacados.clear();
        if (!hayPuntosDeReferencia()) {
            areaResultados.append("ERROR: No hay puntos de referencia (generados) para clasificar.\n");
            return;
        }
        areaResultados.append("\n--- EJECUTANDO KNN con K=" + k + " ---\n");
        int puntosClasificados = 0;

        for (Punto puntoManual : puntos) {
            if (puntoManual.esManual) {
                List<Vecino> vecinos = new ArrayList<>();
                for (Punto otroPunto : puntos) {
                    if (!otroPunto.esManual) {
                        double distancia = metricaActual.calcular(puntoManual, otroPunto);
                        vecinos.add(new Vecino(otroPunto, distancia));
                    }
                }

                // Vecino.compareTo ordena de menor a mayor distancia.
                Collections.sort(vecinos);
                List<Vecino> kVecinosMasCercanos = vecinos.subList(0, Math.min(k, vecinos.size()));

                // Guardamos los vecinos para resaltarlos en la vista 2D
                vecinosDestacados.addAll(kVecinosMasCercanos.stream().map(v -> v.punto).toList());

                int claseGanadora = determinarClaseGanadora(kVecinosMasCercanos);

                if (claseGanadora != -1) {
                    puntoManual.claseAsignada = claseGanadora;
                    puntosClasificados++;

                    if (visualizador3D != null) {
                        visualizador3D.cambiarColorPunto(puntoManual.x, puntoManual.y, puntoManual.z, coloresClase.get(claseGanadora));

                        List<double[]> coordenadasVecinos = new ArrayList<>();
                        for (Vecino vecino : kVecinosMasCercanos) {
                            coordenadasVecinos.add(new double[]{vecino.punto.x, vecino.punto.y, vecino.punto.z});
                        }
                        visualizador3D.resaltarVecinos(coordenadasVecinos);
                    }
                    imprimirResultadosClasificacion(puntoManual, kVecinosMasCercanos);
                }
            }
        }
        areaResultados.append("--- CLASIFICACIÓN COMPLETADA: " + puntosClasificados + " puntos clasificados ---\n\n");
    }

    /** Cuenta los votos de los K vecinos y devuelve la clase con mayor frecuencia. */
    private int determinarClaseGanadora(List<Vecino> vecinos) {
        Map<Integer, Integer> votosPorClase = new HashMap<>();
        for (Vecino vecino : vecinos) {
            votosPorClase.put(vecino.punto.claseAsignada, votosPorClase.getOrDefault(vecino.punto.claseAsignada, 0) + 1);
        }

        int claseGanadora = -1;
        int maxVotos = -1;
        for (Map.Entry<Integer, Integer> entry : votosPorClase.entrySet()) {
            if (entry.getValue() > maxVotos) {
                maxVotos = entry.getValue();
                claseGanadora = entry.getKey();
            }
        }
        return claseGanadora;
    }

    private void imprimirResultadosClasificacion(Punto puntoClasificado, List<Vecino> vecinos) {
        areaResultados.append("PUNTO " + puntoClasificado + " -> CLASE " + (puntoClasificado.claseAsignada + 1) + "\n");
        areaResultados.append("  Vecinos más cercanos:\n");
        for (Vecino vecino : vecinos) {
            areaResultados.append("    - " + vecino + " (Clase " + (vecino.punto.claseAsignada + 1) + ")\n");
        }
    }

    private boolean hayPuntosDeReferencia() {
        for (Punto p : puntos) {
            if (!p.esManual) return true;
        }
        return false;
    }

    /** Al regenerar datos, elimina los puntos de referencia y conserva los manuales. */
    private void limpiarTodoParcialmente() {
        // Elimina solo los puntos generados, mantiene los manuales
        puntos.removeIf(p -> !p.esManual);
        if (visualizador3D != null) {
            visualizador3D.limpiarPuntos3D();
            // Vuelve a dibujar los puntos manuales que quedaron
            for (Punto p : puntos) {
                if (p.esManual) {
                    Color color = p.claseAsignada == -1 ? Color.MAGENTA : coloresClase.get(p.claseAsignada);
                    visualizador3D.agregarPunto3D(p.x, p.y, p.z, color, 8.0);
                }
            }
        }
    }

    public void limpiarTodo() {
        puntos.clear();
        vecinosDestacados.clear();
        modoManual3D = false;
        coloresActivos.clear();
        if (visualizador3D != null) {
            visualizador3D.limpiarPuntos3D();
        }
        areaResultados.setText("--------- KNN 3D - RESULTADOS ---------\nPLANO LIMPIO\n");
    }
}