import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class kmeans extends JFrame {
    private int xMouse, yMouse;
    private PlanoCartesiano plano;
    private JPanel panelResultados, panelPuntos;
    private JTextArea areaResultados;
    
    public kmeans(){
        setSize(1400,700);
        setResizable(false);
        setUndecorated(true);
        setLocationRelativeTo(null);

        JPanel panelSuperior = new JPanel();
        panelSuperior.setBackground(new Color(30,30,30));
        panelSuperior.setPreferredSize(new Dimension(this.getWidth(), 45));
        panelSuperior.setLayout(new BorderLayout());

        panelSuperior.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e){
                xMouse = e.getXOnScreen();
                yMouse = e.getYOnScreen();
            }
        });

        panelSuperior.addMouseListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e){
                int x = e.getXOnScreen();
                int y = e.getYOnScreen();
                setLocation(x - xMouse, y - yMouse);
            }
        });

        JLabel tituloLabel = new JLabel("K MEANS");
        tituloLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tituloLabel.setForeground(new Color(150,30,50));
        tituloLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panelSuperior.add(tituloLabel, BorderLayout.CENTER);

        JButton btnSalir = new JButton("EXIT");
        btnSalir.setBackground(new Color(50, 50,50));
        btnSalir.setFont(new Font("Arial", 1,15));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalir.setFocusPainted(false);
        btnSalir.setBorderPainted(false);
        btnSalir.setContentAreaFilled(false);
        btnSalir.setOpaque(true);
        btnSalir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                System.exit(0);
            }
        });

        btnSalir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt){
                btnSalir.setBackground(Color.BLACK);
            }

            public void mouseExited(java.awt.event.MouseEvent evt){
                btnSalir.setBackground(new Color(30,30,0));
            }
        });

        panelSuperior.add(btnSalir, BorderLayout.EAST);
        this.add(panelSuperior, BorderLayout.NORTH);
        
        //SEGUNDO PANEL (Pun, Atrac, ETC)
        panelPuntos = new JPanel();
        panelPuntos.setLayout(null);
        panelPuntos.setBackground(new Color(86, 7, 12));
        panelPuntos.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        panelPuntos.setPreferredSize(new Dimension(300, this.getHeight()));

        //ETIQUETA DE NUMERO DE PUNTOS
        JLabel labelPuntos = new JLabel("NÚMERO DE PUNTOS");
        labelPuntos.setForeground(Color.WHITE);
        labelPuntos.setFont(new Font("Arial", Font.BOLD, 15));
        labelPuntos.setBounds(20, 20, 170, 30);

        JSpinner spinnerPuntos = new JSpinner(new SpinnerNumberModel(1, 1, 1000000,1));
        JSpinner.DefaultEditor editorPuntos = (JSpinner.DefaultEditor) spinnerPuntos.getEditor();
        editorPuntos.getTextField().setPreferredSize(new Dimension(100,30));
        spinnerPuntos.setBounds(20, 50,210,30);

        //BOTON ALEATORIOS
        JButton btnAgregarPuntosAleatorios = new JButton("ALEATORIO");
        btnAgregarPuntosAleatorios.setBackground(new Color(114,47,55));
        btnAgregarPuntosAleatorios.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregarPuntosAleatorios.setForeground(Color.WHITE);
        btnAgregarPuntosAleatorios.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregarPuntosAleatorios.setFocusPainted(false);
        btnAgregarPuntosAleatorios.setContentAreaFilled(false);
        btnAgregarPuntosAleatorios.setOpaque(true);
        btnAgregarPuntosAleatorios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt){
                btnAgregarPuntosAleatorios.setBackground(new Color(114, 47,50));
            }

            public void mouseExited(java.awt.event.MouseEvent evt){
                btnAgregarPuntosAleatorios.setBackground(new Color(100, 47, 50)); 
            }
        });
        btnAgregarPuntosAleatorios.setBounds(20, 100, 120, 37);

        //EVENTO DE ALEATORIO
        btnAgregarPuntosAleatorios.addActionListener(new ActionListener() {
            
            public void actionPerformed(ActionEvent e){
                int numPuntos = (int) spinnerPuntos.getValue();
                plano.agregarPuntosAleatorios(numPuntos);
            }
        });

        JButton btnAgregarPuntosManual = new JButton("MANUAL");
        btnAgregarPuntosManual.setBackground(new Color(114,47,55));
        btnAgregarPuntosManual.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregarPuntosManual.setForeground(Color.WHITE);
        btnAgregarPuntosManual.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregarPuntosManual.setFocusPainted(false);
        btnAgregarPuntosManual.setContentAreaFilled(false);
        btnAgregarPuntosManual.setOpaque(true);
        btnAgregarPuntosManual.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt){
                btnAgregarPuntosManual.setBackground(new Color(114, 47,50));
            }
            public void mouseExited(java.awt.event.MouseEvent evt){
                btnAgregarPuntosManual.setBackground(new Color(100, 47, 50));
            }
        });
        btnAgregarPuntosManual.setBounds(150, 100, 120, 37);
        
        //EVENTO PUNTOS MANUAL
        btnAgregarPuntosManual.addActionListener(new ActionListener() {
            
            public void actionPerformed(ActionEvent e) {
                plano.activarModoAgregarPuntosManual(!plano.isModoAgregarPuntosManual());
                String mensaje = plano.isModoAgregarPuntosManual() ? "Modo de agregar puntos manualmente activado (presione de nuevo para desactivar).\n\n" : "Modo de agregar puntos manualmente desactivado (presione de nuevo para activar).\n\n";
                areaResultados.append(mensaje);
            }
        });

        //EETIQUETA DE CLUSTERS 
        JLabel labelClusters = new JLabel("NÚMERO DE CLUSTERS");
        labelClusters.setForeground(Color.WHITE);
        labelClusters.setFont(new Font("Arial", Font.BOLD, 15));
        labelClusters.setBounds(20, 165, 180, 35);

        JSpinner spinnerClusters = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
        JSpinner.DefaultEditor editorClusters = (JSpinner.DefaultEditor) spinnerClusters.getEditor();
        editorClusters.getTextField().setPreferredSize(new Dimension(100, 35));
        spinnerClusters.setBounds(20, 190, 210, 30);

        ///AGREGAR BOTON CLUSTERS
        JButton btnAgregarClusters = new JButton("AGREGAR CLUSTERS");
        btnAgregarClusters.setBackground(new Color(114,47,55));
        btnAgregarClusters.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregarClusters.setForeground(Color.WHITE);
        btnAgregarClusters.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregarClusters.setFocusPainted(false);
        btnAgregarClusters.setContentAreaFilled(false);
        btnAgregarClusters.setOpaque(true);
        btnAgregarClusters.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAgregarClusters.setBackground(new Color(110, 47,50));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAgregarClusters.setBackground(new Color(110, 47,50));
            }
        });
        btnAgregarClusters.setBounds(20, 240, 170, 37);
        
        //EVENTO DE NUMERO DE CLUSTERS
        btnAgregarClusters.addActionListener(new ActionListener() {
            
            public void actionPerformed(ActionEvent e) {
                int numClusters = (int) spinnerClusters.getValue();
                plano.activarModoAgregarClusters(true, Color.BLACK, numClusters);
                areaResultados.append("HAZ CLIC PARA AGREGAR " + numClusters + " CLUSTER/S. \n\n");
            }
        });

        //PANEL DE ELEMENTOS
        panelPuntos.add(labelPuntos);
        panelPuntos.add(spinnerPuntos);
        panelPuntos.add(btnAgregarPuntosAleatorios);
        panelPuntos.add(btnAgregarPuntosManual);
        panelPuntos.add(labelClusters);
        panelPuntos.add(spinnerClusters);
        panelPuntos.add(btnAgregarClusters);
        this.add(panelPuntos, BorderLayout.WEST);

        //PANEL RESULTADOS
        panelResultados = new JPanel();
        panelResultados.setLayout(new BorderLayout());
        areaResultados = new JTextArea();
        areaResultados.setText("---------RESULTADOS---------\n");
        areaResultados.setBackground(new Color(86, 7, 12));
        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        areaResultados.setFont(new Font("Arial", Font.BOLD, 19));
        areaResultados.setForeground(Color.WHITE);

        JScrollPane scrollArea = new JScrollPane(areaResultados);
        scrollArea.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollArea.setPreferredSize(new Dimension(250, this.getHeight()));
        scrollArea.setBorder(BorderFactory.createEmptyBorder());

        panelResultados.add(scrollArea, BorderLayout.CENTER);
        panelResultados.setPreferredSize(new Dimension(250, this.getHeight()));
        this.add(panelResultados, BorderLayout.EAST);

        //INSTANCIA PLANO
        plano = new PlanoCartesiano(areaResultados);
        this.add(plano, BorderLayout.CENTER);

        //PANEL DE CONTROL
        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(new Color(86, 7, 12));

        //BOTON EJECUTAR
        JButton btnEjecutarKMeans = new JButton("Clasificar");
        btnEjecutarKMeans.setBackground(new Color(0, 0, 255));
        btnEjecutarKMeans.setFont(new Font("Arial", Font.BOLD, 15));
        btnEjecutarKMeans.setForeground(Color.WHITE);
        btnEjecutarKMeans.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEjecutarKMeans.setFocusPainted(false);
        btnEjecutarKMeans.setContentAreaFilled(false);
        btnEjecutarKMeans.setOpaque(true);
        btnEjecutarKMeans.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnEjecutarKMeans.setBackground(new Color(10, 10, 255));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnEjecutarKMeans.setBackground(new Color(0, 0, 255));
            }
        });

        //EVENTO EJECUTAR
        btnEjecutarKMeans.addActionListener(new ActionListener() {
            
            public void actionPerformed(ActionEvent e) {
                plano.ejecutarKMeans();
            }
        });

        //BOTON LIMPIAR
        JButton btnLimpiar = new JButton("LIMPIAR");
        btnLimpiar.setBackground(new Color(55, 255, 0));
        btnLimpiar.setFont(new Font("Arial", Font.BOLD, 16));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setContentAreaFilled(false);
        btnLimpiar.setOpaque(true);
        btnLimpiar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLimpiar.setBackground(new Color(50, 250, 0));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLimpiar.setBackground(new Color(55, 255, 10));
            }
        });

        //EVENTO LIMPIAR
        btnLimpiar.addActionListener(new ActionListener() {
            
            public void actionPerformed(ActionEvent e) {
                plano.limpiarPlano();
            }
        });

       
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnEjecutarKMeans);
        this.add(panelBotones, BorderLayout.SOUTH);
        setVisible(true);
    }

    public static void main(String[] args) {
        kmeans kMeans = new kmeans();
    }
}