// Archivo: Visualizador3D.java

/**
 * Vista tridimensional implementada con JavaFX e integrada en Swing mediante
 * JFXPanel. Dibuja los ejes, puntos y leyenda; permite rotar y acercar la escena,
 * y captura clics para la incorporación manual de puntos.
 */

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.*;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.scene.PerspectiveCamera;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.Collections;

public class Visualizador3D {
    private JFXPanel panelFX;
    private Group raiz;
    private Scene escena;
    private PerspectiveCamera camara;

    private double anclaX, anclaY;
    private double anguloAnclaX = 0;
    private double anguloAnclaY = 0;
    private final Rotate rotacionX = new Rotate(0, Rotate.X_AXIS);
    private final Rotate rotacionY = new Rotate(0, Rotate.Y_AXIS);

    private List<Sphere> esferas;
    private BiConsumer<Double, Double> alAgregarPunto;
    private boolean modoManualActivo = false;
    private Sphere puntoTemporal;

    private static final double TAMANO_EJES = 400;

    public Visualizador3D() {
        panelFX = new JFXPanel();
        esferas = new ArrayList<>();
        inicializarJavaFX();
    }

    /** Prepara la escena, cámara, transformaciones y elementos iniciales de JavaFX. */
    private void inicializarJavaFX() {
        Platform.runLater(() -> {
            raiz = new Group();
            escena = new Scene(raiz, 800, 600, true, SceneAntialiasing.BALANCED);
            escena.setFill(Color.rgb(240, 240, 240));

            camara = new PerspectiveCamera(true);
            camara.setNearClip(0.1);
            camara.setFarClip(10000.0);
            camara.setTranslateZ(-800);

            raiz.getTransforms().addAll(rotacionY, rotacionX);

            escena.setCamera(camara);
            panelFX.setScene(escena);

            configurarEventosMouse();
            crearPuntoTemporal();
            dibujarSistemaCoordenadas();
        });
    }

    /** Configura rotación, zoom, inserción manual y seguimiento del punto temporal. */
    private void configurarEventosMouse() {
        escena.setOnMousePressed(evento -> {
            anclaX = evento.getSceneX();
            anclaY = evento.getSceneY();
            anguloAnclaX = rotacionX.getAngle();
            anguloAnclaY = rotacionY.getAngle();
        });

        escena.setOnMouseDragged(evento -> {
            if (evento.isPrimaryButtonDown()) {
                rotacionX.setAngle(anguloAnclaX - (evento.getSceneY() - anclaY));
                rotacionY.setAngle(anguloAnclaY + (evento.getSceneX() - anclaX));
            }
        });

        escena.setOnScroll(evento -> {
            double zoom = evento.getDeltaY() > 0 ? 1.1 : 0.9;
            camara.setTranslateZ(camara.getTranslateZ() * zoom);
        });

        escena.setOnMouseClicked(evento -> {
            if (modoManualActivo && evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 1) {
                if (alAgregarPunto != null) {
                    double x = (evento.getSceneX() - escena.getWidth() / 2);
                    double y = (evento.getSceneY() - escena.getHeight() / 2);
                    alAgregarPunto.accept(x, -y); // Invertir Y para que coincida con coordenadas matemáticas
                }
            }
        });

        escena.setOnMouseMoved(evento -> {
            if (modoManualActivo && puntoTemporal != null) {
                double x = (evento.getSceneX() - escena.getWidth() / 2);
                double y = (evento.getSceneY() - escena.getHeight() / 2);
                puntoTemporal.setTranslateX(x);
                puntoTemporal.setTranslateY(-y); // Invertir Y
                puntoTemporal.setVisible(true);
            }
        });

        escena.setOnMouseExited(evento -> {
            if(puntoTemporal != null) puntoTemporal.setVisible(false);
        });
    }

    /** Dibuja los tres ejes cartesianos y sus referencias numéricas. */
    private void dibujarSistemaCoordenadas() {
        // Ejes
        Box ejeX = new Box(TAMANO_EJES, 2, 2);
        ejeX.setMaterial(new PhongMaterial(Color.RED));
        Box ejeY = new Box(2, TAMANO_EJES, 2);
        ejeY.setMaterial(new PhongMaterial(Color.GREEN));
        Box ejeZ = new Box(2, 2, TAMANO_EJES);
        ejeZ.setMaterial(new PhongMaterial(Color.BLUE));
        raiz.getChildren().addAll(ejeX, ejeY, ejeZ);

        // Etiquetas de ejes
        raiz.getChildren().add(crearTexto3D("X", Color.RED, TAMANO_EJES / 2 + 15, 0, 0));
        raiz.getChildren().add(crearTexto3D("Y", Color.GREEN, 0, -TAMANO_EJES / 2 - 15, 0));
        raiz.getChildren().add(crearTexto3D("Z", Color.BLUE, 0, 0, TAMANO_EJES / 2 + 15));

        // Coordenadas numéricas en los ejes
        for(int i = -200; i <= 200; i += 25) {
            if(i == 0) continue;
            raiz.getChildren().add(crearTexto3D(String.valueOf(i), Color.DARKSLATEGRAY, i, -15, 0));
            raiz.getChildren().add(crearTexto3D(String.valueOf(i), Color.DARKSLATEGRAY, 5, -i, 0));
            raiz.getChildren().add(crearTexto3D(String.valueOf(i), Color.DARKSLATEGRAY, -20, 5, i));
        }
    }

    private Text crearTexto3D(String contenido, Color color, double x, double y, double z) {
        Text texto = new Text(contenido);
        texto.setFill(color);
        texto.setFont(Font.font("Segoe UI", 8));
        texto.setTranslateX(x);
        texto.setTranslateY(y);
        texto.setTranslateZ(z);
        return texto;
    }

    private void crearPuntoTemporal() {
        puntoTemporal = new Sphere(5);
        puntoTemporal.setMaterial(new PhongMaterial(Color.GOLD));
        puntoTemporal.setVisible(false);
        raiz.getChildren().add(puntoTemporal);
    }

    /** Agrega una esfera a la escena; las operaciones JavaFX se ejecutan en su hilo. */
    public void agregarPunto3D(double x, double y, double z, Color color, double tamano) {
        Platform.runLater(() -> {
            Sphere esfera = new Sphere(tamano);
            esfera.setTranslateX(x);
            esfera.setTranslateY(-y); // Invertir Y para visualización
            esfera.setTranslateZ(z);
            esfera.setMaterial(new PhongMaterial(color));
            raiz.getChildren().add(esfera);
            esferas.add(esfera);
        });
    }

    public void cambiarColorPunto(double x, double y, double z, Color nuevoColor) {
        Platform.runLater(() -> {
            for (Sphere esfera : esferas) {
                if (Math.abs(esfera.getTranslateX() - x) < 0.1 &&
                        Math.abs(esfera.getTranslateY() - (-y)) < 0.1 &&
                        Math.abs(esfera.getTranslateZ() - z) < 0.1) {
                    esfera.setMaterial(new PhongMaterial(nuevoColor));
                    break;
                }
            }
        });
    }

    /** Restablece tamaños y aumenta visualmente las esferas correspondientes a los vecinos. */
    public void resaltarVecinos(List<double[]> coordenadasVecinos) {
        Platform.runLater(() -> {
            // PASO 1: Restablecer tamaños de todos los puntos de datos (no manuales)
            for (Sphere esfera : esferas) {
                if (esfera.getRadius() != 4.0 && esfera.getRadius() != 8.0) {
                    esfera.setRadius(4.0);
                }
            }

            // PASO 2: Agrandar solo los nuevos vecinos
            for (double[] coords : coordenadasVecinos) {
                for (Sphere esfera : esferas) {
                    if (Math.abs(esfera.getTranslateX() - coords[0]) < 0.1 &&
                            Math.abs(esfera.getTranslateY() - (-coords[1])) < 0.1 &&
                            Math.abs(esfera.getTranslateZ() - coords[2]) < 0.1) {
                        esfera.setRadius(6.0); // Tamaño estático para resaltado
                        break;
                    }
                }
            }
        });
    }

    public void limpiarPuntos3D() {
        Platform.runLater(() -> {
            raiz.getChildren().removeIf(nodo -> nodo instanceof Sphere);
            esferas.clear();
            crearPuntoTemporal();
        });
    }

    public void activarModoManual(BiConsumer<Double, Double> alAgregar) {
        this.alAgregarPunto = alAgregar;
        this.modoManualActivo = true;
    }

    public void desactivarModoManual() {
        this.modoManualActivo = false;
        Platform.runLater(() -> {
            if(puntoTemporal != null) puntoTemporal.setVisible(false);
        });
    }

    public void actualizarPuntoTemporalZ(double z) {
        Platform.runLater(() -> {
            if(puntoTemporal != null) puntoTemporal.setTranslateZ(z);
        });
    }

    public void mostrarLeyendaClases(List<Color> colores) {
        Platform.runLater(() -> {
            raiz.getChildren().removeIf(nodo -> "leyenda".equals(nodo.getUserData()));

            if (colores == null || colores.isEmpty()) {
                return; // No hay nada que mostrar
            }

            // Posición inicial para la leyenda en el espacio 3D
            double xBase = -(TAMANO_EJES / 2) - 120;
            double yBase = (TAMANO_EJES / 2) - 20;

            for (int i = 0; i < colores.size(); i++) {
                // Caja de color
                Box cuadroColor = new Box(15, 15, 2);
                cuadroColor.setMaterial(new PhongMaterial(colores.get(i)));
                cuadroColor.setTranslateX(xBase);
                cuadroColor.setTranslateY(-(yBase - (i * 25))); // Invertir Y y apilar
                cuadroColor.setUserData("leyenda");

                // Texto de la clase
                Text etiqueta = crearTexto3D("Clase " + (i + 1), Color.BLACK, xBase + 20, -(yBase - (i * 25) - 5), 0);
                etiqueta.setUserData("leyenda");

                raiz.getChildren().addAll(cuadroColor, etiqueta);
            }
        });
    }

    public JFXPanel obtenerPanel() {
        return panelFX;
    }
}