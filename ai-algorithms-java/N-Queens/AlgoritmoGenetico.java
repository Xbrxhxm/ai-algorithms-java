package Nreinas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;

public class AlgoritmoGenetico {
    private int n;
    private int tamanoPoblacion;
    private int maxGeneraciones;
    private double probCruce = 0.8; 
    private double probMutacion = 0.05;

    private BiConsumer<Integer, List<Individuo>> generationCallback;

    public AlgoritmoGenetico(int n, int tamanoPoblacion, int maxGeneraciones) {
        this.n = n;
        this.tamanoPoblacion = tamanoPoblacion;
        this.maxGeneraciones = maxGeneraciones;
    }

    
    public void setGenerationCallback(BiConsumer<Integer, List<Individuo>> callback) {
        this.generationCallback = callback;
    }

    public Individuo resolver() {
        List<Individuo> poblacion = new ArrayList<>();
        for (int i = 0; i < tamanoPoblacion; i++) {
            poblacion.add(new Individuo(n));
        }

        int generacion = 0;
        Individuo mejorIndividuo = null;
        int aptitudMeta = n * (n - 1) / 2;

        while (generacion < maxGeneraciones) {
            // Ordenar por aptitud
            Collections.sort(poblacion, Comparator.comparingInt(Individuo::getAptitud).reversed());
            mejorIndividuo = poblacion.get(0);

            if (generationCallback != null) {
                List<Individuo> top10 = new ArrayList<>(
                    poblacion.subList(0, Math.min(10, poblacion.size()))
                );
                // Enviar datos de generación y lista del top 10
                generationCallback.accept(generacion, top10); 
            }

            // Criterio de parada
            if (mejorIndividuo.getAptitud() == aptitudMeta) {
                System.out.println("Solución encontrada en Generación: " + generacion);
                break;
            }

            // Elitismo simple (mantener los 2 mejores)
            List<Individuo> nuevaPoblacion = new ArrayList<>();
            nuevaPoblacion.add(poblacion.get(0));
            nuevaPoblacion.add(poblacion.get(1));

            // Crear nueva generación
            while (nuevaPoblacion.size() < tamanoPoblacion) {
                Individuo padre1 = seleccion(poblacion);
                Individuo padre2 = seleccion(poblacion);
                Individuo hijo = cruce(padre1, padre2); 
                hijo.mutar(probMutacion);
                nuevaPoblacion.add(hijo);
            }
            
            poblacion = nuevaPoblacion;
            generacion++;
        }
        
        return mejorIndividuo != null ? mejorIndividuo : poblacion.get(0);
    }
    

    private Individuo seleccion(List<Individuo> poblacion) {
        Individuo i1 = poblacion.get((int) (Math.random() * tamanoPoblacion));
        Individuo i2 = poblacion.get((int) (Math.random() * tamanoPoblacion));
        Individuo i3 = poblacion.get((int) (Math.random() * tamanoPoblacion));

        if (i1.getAptitud() >= i2.getAptitud() && i1.getAptitud() >= i3.getAptitud()) return i1;
        if (i2.getAptitud() >= i1.getAptitud() && i2.getAptitud() >= i3.getAptitud()) return i2;
        return i3;
    }
    
    private Individuo cruce(Individuo padre1, Individuo padre2) {
        int[] pos1 = padre1.getPosiciones();
        int[] pos2 = padre2.getPosiciones();
        int[] hijoPosiciones = new int[n];
        
        if (Math.random() < probCruce) {
             int puntoCruce = 1 + (int) (Math.random() * (n - 2)); 
             
             for (int i = 0; i < puntoCruce; i++) {
                 hijoPosiciones[i] = pos1[i];
             }
             
             int k = puntoCruce;
             for (int val : pos2) {
                 boolean existe = false;
                 for (int i = 0; i < puntoCruce; i++) {
                     if (hijoPosiciones[i] == val) {
                         existe = true;
                         break;
                     }
                 }
                 if (!existe) {
                     hijoPosiciones[k++] = val;
                 }
             }
             return new Individuo(n, hijoPosiciones);
        }
        
        // Si no hay cruce, clonar al padre más apto
        if (padre1.getAptitud() >= padre2.getAptitud()) {
            return new Individuo(n, padre1.getPosiciones().clone());
        } else {
            return new Individuo(n, padre2.getPosiciones().clone());
        }
    }
}