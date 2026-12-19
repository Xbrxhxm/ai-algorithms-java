package Nreinas;


import javax.swing.*;
import java.awt.*;

class TableroPanel extends JPanel {
    private int n = 8;
    private int[] posiciones = new int[8]; // Posiciones iniciales
    
    public TableroPanel() {
        setPreferredSize(new Dimension(500, 500));
        setBackground(Color.WHITE);
        
    }

    public void setTablero(int n, int[] posiciones) {
        this.n = n;
        this.posiciones = posiciones != null ? posiciones : new int[n];
        repaint();
    }

    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int size = Math.min(getWidth(), getHeight());
        int cellSize = size / n;

        // Dibujar el tablero de ajedrez
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if ((i + j) % 2 == 0) {
                    g2d.setColor(new Color(240, 217, 181)); 
                } else {
                    g2d.setColor(new Color(181, 136, 99)); 
                }
                g2d.fillRect(j * cellSize, i * cellSize, cellSize, cellSize);
            }
        }

       
        g2d.setColor(Color.RED.darker());
        g2d.setFont(new Font("Serif", Font.BOLD, (int) (cellSize * 0.8)));

        for (int i = 0; i < n; i++) {
            if (i < posiciones.length) {
                int col = posiciones[i];
                String queen = "♕"; 
                FontMetrics fm = g2d.getFontMetrics();
                int x = col * cellSize + (cellSize - fm.stringWidth(queen)) / 2;
                int y = i * cellSize + (cellSize - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(queen, x, y);
            }
        }
        
        // Dibujar el borde del tablero
        g2d.setColor(Color.BLACK);
        g2d.drawRect(0, 0, n * cellSize, n * cellSize);
    }
}