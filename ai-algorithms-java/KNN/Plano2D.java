// Archivo: Plano2D.java

/**
 * Panel Swing encargado de representar los puntos del modelo en dos dimensiones.
 * El origen se coloca en el centro del panel y la coordenada Y se invierte
 * al dibujar para compensar que el eje vertical de la pantalla crece hacia abajo.
 * También permite capturar clics cuando se activa la inserción manual.
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BiConsumer;

public class Plano2D extends JPanel {

    private PlanoKnn planoKnn;
    private MouseAdapter mouseListenerManual;


    public Plano2D(PlanoKnn planoKnn) {
        this.planoKnn = planoKnn;
        this.setBackground(new Color(240, 240, 240));
    }


    /** Registra un listener temporal para convertir clics en nuevos puntos. */
    public void activarModoManual(BiConsumer<Integer, Integer> alAgregarPunto) {
        this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));

        mouseListenerManual = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                alAgregarPunto.accept(e.getX(), e.getY());
            }
        };

        this.addMouseListener(mouseListenerManual);
    }


    public void desactivarModoManual() {
        this.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        if (mouseListenerManual != null) {
            this.removeMouseListener(mouseListenerManual);
            mouseListenerManual = null;
        }
    }


    /** Dibuja ejes, puntos, vecinos resaltados y la leyenda de clases. */
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Activar antialiasing para un renderizado más suave
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Obtenemos los datos actualizados del modelo
        List<PlanoKnn.Punto> puntos = planoKnn.obtenerPuntos();
        List<javafx.scene.paint.Color> colores = planoKnn.obtenerColoresClase();
        List<PlanoKnn.Punto> vecinosDestacados = planoKnn.obtenerVecinosDestacados();

        // El origen (0,0) de nuestro plano estará en el centro del panel
        int centroX = getWidth() / 2;
        int centroY = getHeight() / 2;

        // Dibujar ejes
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(0, centroY, getWidth(), centroY); // Eje X
        g2d.drawLine(centroX, 0, centroX, getHeight()); // Eje Y

        // Dibujar cada punto de la lista
        if (puntos != null && colores != null) {
            for (PlanoKnn.Punto p : puntos) {
                // Convertir color de JavaFX a AWT
                Color colorAWT;
                if (p.claseAsignada != -1) {
                    javafx.scene.paint.Color fxColor = colores.get(p.claseAsignada);
                    colorAWT = new Color((int)(fxColor.getRed() * 255), (int)(fxColor.getGreen() * 255), (int)(fxColor.getBlue() * 255));
                } else {
                    colorAWT = Color.MAGENTA; // Color para puntos manuales sin clasificar
                }
                g2d.setColor(colorAWT);


                // Se invierte la 'y' porque en Swing el eje Y crece hacia abajo
                int xPantalla = centroX + (int)p.x;
                int yPantalla = centroY - (int)p.y;

                int diametro = p.esManual ? 12 : 8;
                if (!p.esManual && vecinosDestacados.contains(p)) {
                    diametro = 11; // Resaltado de vecinos
                    g2d.setColor(colorAWT.darker());
                }

                g2d.fillOval(xPantalla - diametro / 2, yPantalla - diametro / 2, diametro, diametro);
            }
        }

        // Dibujar la leyenda de colores
        List<javafx.scene.paint.Color> coloresActivos = planoKnn.obtenerColoresActivos();
        if (coloresActivos != null && !coloresActivos.isEmpty()) {
            int xLeyenda = 15;
            int yLeyenda = 20;
            int tamanoCuadro = 15;

            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));

            for (int i = 0; i < coloresActivos.size(); i++) {
                javafx.scene.paint.Color fxColor = coloresActivos.get(i);
                Color colorAWT = new Color((int)(fxColor.getRed() * 255), (int)(fxColor.getGreen() * 255), (int)(fxColor.getBlue() * 255));

                g2d.setColor(colorAWT);
                g2d.fillRect(xLeyenda, yLeyenda, tamanoCuadro, tamanoCuadro);

                g2d.setColor(Color.BLACK);
                g2d.drawRect(xLeyenda, yLeyenda, tamanoCuadro, tamanoCuadro);
                g2d.drawString("Clase " + (i + 1), xLeyenda + tamanoCuadro + 5, yLeyenda + tamanoCuadro - 2);

                yLeyenda += tamanoCuadro + 8; // Espacio para la siguiente entrada
            }
        }
    }
}