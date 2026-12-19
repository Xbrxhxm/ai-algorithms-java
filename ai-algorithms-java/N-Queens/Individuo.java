package Nreinas;


public class Individuo {
    private int[] posiciones;
    private int aptitud;     
    private int n;            

    public Individuo(int n) {
        this.n = n;
        this.posiciones = new int[n];
        java.util.List<Integer> cols = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) {
            cols.add(i);
        }
        java.util.Collections.shuffle(cols);
        for (int i = 0; i < n; i++) {
            this.posiciones[i] = cols.get(i);
        }
        calcularAptitud();
    }
    
    // Constructor para cruce y mutación
    public Individuo(int n, int[] posiciones) {
        this.n = n;
        this.posiciones = posiciones;
        calcularAptitud();
    }

    
    public void calcularAptitud() {
        int conflictos = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(i - j) == Math.abs(posiciones[i] - posiciones[j])) {
                    conflictos++;
                }
            }
        }
     
        this.aptitud = (n * (n - 1) / 2) - conflictos; 
    }
    
    // Mutación
    public void mutar(double probMutacion) {
        if (Math.random() < probMutacion) {
            int pos1 = (int) (Math.random() * n);
            int pos2 = (int) (Math.random() * n);
            int temp = posiciones[pos1];
            posiciones[pos1] = posiciones[pos2];
            posiciones[pos2] = temp;
            calcularAptitud();
        }
    }
    
    public int getAptitud() { return aptitud; }
    public int[] getPosiciones() { return posiciones; }
    public int getN() { return n; }
}