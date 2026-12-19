import java.util.Random;

import java.util.HashMap;
import java.util.Map;

public class Individuo {

    private String cromosoma;
    private int aptitud;
    private static final String CARACTERES_PERMITIDOS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789:) ";
    private static final Random rand = new Random();

    // Constructor para crear un individuo aleatorio
    public Individuo(int longitud) {
        this.cromosoma = generarCromosomaAleatorio(longitud);
        this.aptitud = 0;
    }

    public Individuo(String cromosoma) {
        this.cromosoma = cromosoma;
        this.aptitud = 0;
    }

    
    // Calcula la aptitud de este individuo basándose en la cadena objetivo.
    
    public void calcularAptitud(String objetivo) {
        int aptitudActual = 0;
        char[] objetivoChars = objetivo.toCharArray();
        char[] cromosomaChars = this.cromosoma.toCharArray();

        Map<Character, Integer> conteoObjetivo = new HashMap<>();
        for (char c : objetivoChars) {
            conteoObjetivo.put(c, conteoObjetivo.getOrDefault(c, 0) + 1);
        }

        Map<Character, Integer> conteoCromosoma = new HashMap<>();
        for (char c : cromosomaChars) {
            conteoCromosoma.put(c, conteoCromosoma.getOrDefault(c, 0) + 1);
        }

        for (Map.Entry<Character, Integer> entry : conteoCromosoma.entrySet()) {
            char caracter = entry.getKey();
            int conteoEnCromosoma = entry.getValue();
            if (conteoObjetivo.containsKey(caracter)) {
                int conteoEnObjetivo = conteoObjetivo.get(caracter);
                aptitudActual += Math.min(conteoEnCromosoma, conteoEnObjetivo);
            }
        }

        for (int i = 0; i < objetivo.length(); i++) {
            if (cromosomaChars[i] == objetivoChars[i]) {
                aptitudActual++;
            }
        }
        
        this.aptitud = aptitudActual;
    }

    // Genera una cadena aleatoria con la longitud dada
    private String generarCromosomaAleatorio(int longitud) {
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            int indice = rand.nextInt(CARACTERES_PERMITIDOS.length());
            sb.append(CARACTERES_PERMITIDOS.charAt(indice));
        }
        return sb.toString();
    }
    
    // Método estático para obtener un caracter aleatorio para la mutación
    public static char getCaracterAleatorio() {
        return CARACTERES_PERMITIDOS.charAt(rand.nextInt(CARACTERES_PERMITIDOS.length()));
    }

    public String getCromosoma() {
        return cromosoma;
    }

    public int getAptitud() {
        return aptitud;
    }
}