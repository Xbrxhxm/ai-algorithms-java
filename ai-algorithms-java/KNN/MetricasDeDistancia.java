/**
 * Implementaciones de las métricas utilizadas por el clasificador KNN.
 *
 * Todas las métricas reciben dos puntos tridimensionales del modelo y
 * devuelven un valor numérico que permite ordenar los puntos por cercanía.
 * La interfaz MetricaDeDistancia permite intercambiar la fórmula utilizada
 * sin modificar el procedimiento principal de clasificación.
 */


import javax.swing.JOptionPane;


public final class MetricasDeDistancia {

    private MetricasDeDistancia() {} // Constructor privado


    // Contrato común: cada métrica calcula la distancia entre dos puntos 3D.
    public interface MetricaDeDistancia {
        double calcular(PlanoKnn.Punto punto1, PlanoKnn.Punto punto2);
    }


    /** Distancia en línea recta: raíz cuadrada de la suma de diferencias al cuadrado. */
    public static class DistanciaEuclidiana implements MetricaDeDistancia {

        public double calcular(PlanoKnn.Punto p1, PlanoKnn.Punto p2) {
            double difX = p1.x - p2.x;
            double difY = p1.y - p2.y;
            double difZ = p1.z - p2.z;
            return Math.sqrt(Math.pow(difX, 2) + Math.pow(difY, 2) + Math.pow(difZ, 2));
        }
        public String toString() { return "Euclidiana"; }
    }

    /** Distancia Manhattan: suma de los valores absolutos de las diferencias por eje. */
    public static class DistanciaManhattan implements MetricaDeDistancia {
        public double calcular(PlanoKnn.Punto p1, PlanoKnn.Punto p2) {
            double difX = Math.abs(p1.x - p2.x);
            double difY = Math.abs(p1.y - p2.y);
            double difZ = Math.abs(p1.z - p2.z);
            return difX + difY + difZ;
        }
        public String toString() { return "Manhattan"; }
    }


    /** Distancia Chebyshev: toma la mayor diferencia absoluta entre los ejes. */
    public static class DistanciaChebyshev implements MetricaDeDistancia {
        public double calcular(PlanoKnn.Punto p1, PlanoKnn.Punto p2) {
            double difX = Math.abs(p1.x - p2.x);
            double difY = Math.abs(p1.y - p2.y);
            double difZ = Math.abs(p1.z - p2.z);
            return Math.max(difX, Math.max(difY, difZ));
        }
        public String toString() { return "Chebyshev"; }
    }


    /** Distancia de Minkowski: generaliza varias métricas mediante el parámetro p. */
    public static class DistanciaMinkowski implements MetricaDeDistancia {
        private final int p;
        public DistanciaMinkowski(int p) {
            if (p < 1) throw new IllegalArgumentException("El parámetro p debe ser mayor o igual a 1.");
            this.p = p;
        }
        public double calcular(PlanoKnn.Punto p1, PlanoKnn.Punto p2) {
            double suma = Math.pow(Math.abs(p1.x - p2.x), p) +
                    Math.pow(Math.abs(p1.y - p2.y), p) +
                    Math.pow(Math.abs(p1.z - p2.z), p);
            return Math.pow(suma, 1.0 / p);
        }
        public String toString() { return "Minkowski (p=" + p + ")"; }
    }


    /** Distancia coseno: uno menos la similitud coseno entre los vectores. */
    public static class DistanciaCoseno implements MetricaDeDistancia {
        public double calcular(PlanoKnn.Punto p1, PlanoKnn.Punto p2) {
            double productoPunto = p1.x * p2.x + p1.y * p2.y + p1.z * p2.z;
            double magnitudP1 = Math.sqrt(p1.x * p1.x + p1.y * p1.y + p1.z * p1.z);
            double magnitudP2 = Math.sqrt(p2.x * p2.x + p2.y * p2.y + p2.z * p2.z);

            if (magnitudP1 == 0 || magnitudP2 == 0) return 1.0; // Distancia máxima si un vector es nulo

            double similitudCoseno = productoPunto / (magnitudP1 * magnitudP2);
            return 1.0 - similitudCoseno; // Distancia = 1 - Similitud
        }
        public String toString() { return "Coseno"; }
    }
}