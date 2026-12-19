import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Poblacion {

    private List<Individuo> individuos;
    private final String objetivo;
    private static final Random rand = new Random();
    private static final double PROBABILIDAD_MUTACION_GEN = 0.015; // 1.5%

    // Crea la población inicial.
    public Poblacion(String objetivo, int tamanoPoblacion) {
        this.objetivo = objetivo;
        this.individuos = new ArrayList<>(tamanoPoblacion);
        for (int i = 0; i < tamanoPoblacion; i++) {
            this.individuos.add(new Individuo(objetivo.length()));
        }
    }

    // Calcula la aptitud para toda la población.
    public void calcularAptitudPoblacion() {
        for (Individuo ind : individuos) {
            ind.calcularAptitud(objetivo);
        }
    }

    // ruleta.
    public Individuo seleccionarPadrePorRuleta() {
        int sumaAptitudTotal = individuos.stream().mapToInt(Individuo::getAptitud).sum();

        if (sumaAptitudTotal == 0) {
            return individuos.get(rand.nextInt(individuos.size()));
        }

        long puntoAleatorio = rand.nextLong(sumaAptitudTotal);
        long sumaParcial = 0;
        for (Individuo ind : individuos) {
            sumaParcial += ind.getAptitud();
            if (sumaParcial > puntoAleatorio) {
                return ind;
            }
        }
        return individuos.get(individuos.size() - 1); 
    }
    
    // Crea la siguiente generación.
    public void evolucionar() {
        calcularAptitudPoblacion();
        
        List<Individuo> nuevaGeneracion = new ArrayList<>();
        int tamanoPoblacion = individuos.size();

        // Rellena la nueva generación con hijos hasta alcanzar el tamaño original.
        while (nuevaGeneracion.size() < tamanoPoblacion) {
            Individuo padre1 = seleccionarPadrePorRuleta();
            Individuo padre2 = seleccionarPadrePorRuleta();

            // Cruce en el punto medio.
            int puntoCorte = (int) Math.ceil((double) objetivo.length() / 2.0);
            String cromosomaHijo1Str = padre1.getCromosoma().substring(0, puntoCorte) + padre2.getCromosoma().substring(puntoCorte);
            String cromosomaHijo2Str = padre2.getCromosoma().substring(0, puntoCorte) + padre1.getCromosoma().substring(puntoCorte);

            Individuo hijo1 = new Individuo(cromosomaHijo1Str);
            Individuo hijo2 = new Individuo(cromosomaHijo2Str);

            // Aplica mutación a los hijos (y reasigna el resultado).
            hijo1 = mutar(hijo1);
            hijo2 = mutar(hijo2);

            // Añade los hijos a la nueva generación.
            nuevaGeneracion.add(hijo1);
            if (nuevaGeneracion.size() < tamanoPoblacion) {
                nuevaGeneracion.add(hijo2);
            }
        }
        
        // La nueva generación reemplaza completamente a la anterior.
        this.individuos = nuevaGeneracion;
    }

    // MÉTODO DE MUTACIÓN MEJORADO.
    private Individuo mutar(Individuo individuo) {
        char[] cromosoma = individuo.getCromosoma().toCharArray();
        boolean mutado = false;
        // Cada gen tiene una pequeña probabilidad de cambiar.
        for (int i = 0; i < cromosoma.length; i++) {
            if (rand.nextDouble() < PROBABILIDAD_MUTACION_GEN) {
                cromosoma[i] = Individuo.getCaracterAleatorio();
                mutado = true;
            }
        }
        // Devuelve un nuevo individuo solo si hubo mutación.
        return mutado ? new Individuo(new String(cromosoma)) : individuo;
    }

    // Devuelve la lista de individuos ordenada por aptitud.
    public List<Individuo> getIndividuos() {
        individuos.sort(Comparator.comparingInt(Individuo::getAptitud).reversed());
        return individuos;
    }

    // Devuelve el mejor individuo de la población actual.
    public Individuo getMejorIndividuo() {
        calcularAptitudPoblacion(); 
        return individuos.stream().max(Comparator.comparingInt(Individuo::getAptitud)).orElse(null);
    }
}