import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;

public class Main {
    public static void main(String[] args) {
        // Asegurar que la aplicación se ejecute en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            new SemaforoApp();
        });
    }
}

class LuzRedonda extends JComponent {
    private Color colorLuz;
    private boolean encendida;
    
    public LuzRedonda(Color colorInicial) {
        this.colorLuz = colorInicial;
        this.encendida = !colorInicial.equals(Color.GRAY);
        setPreferredSize(new Dimension(80, 80));
        setMinimumSize(new Dimension(80, 80));
        setMaximumSize(new Dimension(80, 80));
        setAlignmentX(Component.CENTER_ALIGNMENT);
    }
    
    public void setColor(Color color) {
        this.colorLuz = color;
        this.encendida = !color.equals(Color.GRAY);
        repaint();
    }
    
    public Color getColor() {
        return colorLuz;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        
        // Activar antialiasing para bordes suaves
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height) - 10; // Dejar espacio para el borde
        int x = (width - size) / 2;
        int y = (height - size) / 2;
        
        // Crear forma circular
        Ellipse2D.Double circulo = new Ellipse2D.Double(x, y, size, size);
        
        // Dibujar el círculo con el color de la luz
        g2d.setColor(colorLuz);
        g2d.fill(circulo);
        
        // Dibujar borde oscuro
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.draw(circulo);
        
        // Si está encendida, agregar un efecto de brillo
        if (encendida) {
            g2d.setColor(new Color(255, 255, 255, 50));
            Ellipse2D.Double brillo = new Ellipse2D.Double(x + size/4, y + size/4, size/2, size/2);
            g2d.fill(brillo);
        }
        
        g2d.dispose();
    }
}

class SemaforoApp extends JFrame {
    private JPanel panelSemaforo;
    private LuzRedonda luzRoja, luzAmarilla, luzVerde;
    private JLabel labelEstado;
    private JLabel labelMensaje;
    private Timer timer;
    private int estadoActual = 0; // 0: Rojo, 1: Amarillo, 2: Verde
    private int contadorParpadeo = 0;
    private boolean parpadeando = false;
    private int contadorTiempo = 0;
    
    // Controles de tiempo
    private JSpinner spinnerRojo, spinnerVerde, spinnerAmarillo;
    private JSpinner spinnerVelocidad;
    private JButton btnAplicarTiempos;
    private int tiempoRojo = 5;
    private int tiempoVerde = 5;
    private int tiempoAmarillo = 3;
    private double multiplicadorVelocidad = 1.0;
    
    // Estados del semáforo
    private static final int ROJO = 0;
    private static final int AMARILLO = 1;
    private static final int VERDE = 2;
    
    public SemaforoApp() {
        inicializarComponentes();
        configurarVentana();
        iniciarTimer();
    }
    
    private void inicializarComponentes() {
        setTitle("Semaforo con Animacion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Panel principal del semaforo
        panelSemaforo = new JPanel();
        panelSemaforo.setLayout(new BoxLayout(panelSemaforo, BoxLayout.Y_AXIS));
        panelSemaforo.setBackground(Color.WHITE);
        panelSemaforo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Crear las luces del semaforo
        luzRoja = new LuzRedonda(Color.RED);
        luzAmarilla = new LuzRedonda(Color.GRAY);
        luzVerde = new LuzRedonda(Color.GRAY);
        
        // Agregar las luces al panel
        panelSemaforo.add(luzRoja);
        panelSemaforo.add(Box.createVerticalStrut(10));
        panelSemaforo.add(luzAmarilla);
        panelSemaforo.add(Box.createVerticalStrut(10));
        panelSemaforo.add(luzVerde);
        
        // Label para mostrar el estado actual
        labelEstado = new JLabel("ESTADO: ROJO", SwingConstants.CENTER);
        labelEstado.setFont(new Font("Arial", Font.BOLD, 14));
        labelEstado.setForeground(Color.BLACK);
        labelEstado.setBackground(Color.WHITE);
        labelEstado.setOpaque(true);
        
        // Label para mostrar el mensaje de accion
        labelMensaje = new JLabel("¡ALTO!", SwingConstants.CENTER);
        labelMensaje.setFont(new Font("Arial", Font.BOLD, 18));
        labelMensaje.setForeground(Color.RED);
        labelMensaje.setBackground(Color.WHITE);
        labelMensaje.setOpaque(true);
        labelMensaje.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Panel para los labels
        JPanel panelLabels = new JPanel();
        panelLabels.setLayout(new BorderLayout());
        panelLabels.setBackground(Color.WHITE);
        panelLabels.add(labelEstado, BorderLayout.NORTH);
        panelLabels.add(labelMensaje, BorderLayout.SOUTH);
        
        // Panel de controles de tiempo
        JPanel panelControles = crearPanelControles();
        
        add(panelSemaforo, BorderLayout.CENTER);
        add(panelLabels, BorderLayout.SOUTH);
        add(panelControles, BorderLayout.EAST);
    }
    
    
    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.LIGHT_GRAY);
        panel.setBorder(BorderFactory.createTitledBorder("Controles del Semaforo"));
        panel.setPreferredSize(new Dimension(180, 400));
        
        // Control de Velocidad
        JPanel panelVelocidad = new JPanel();
        panelVelocidad.setLayout(new FlowLayout());
        panelVelocidad.setBackground(Color.LIGHT_GRAY);
        panelVelocidad.add(new JLabel("Velocidad:"));
        spinnerVelocidad = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 5.0, 0.1));
        spinnerVelocidad.setPreferredSize(new Dimension(60, 25));
        panelVelocidad.add(spinnerVelocidad);
        panelVelocidad.add(new JLabel("x"));
        
        // Tiempo Rojo
        JPanel panelRojo = new JPanel();
        panelRojo.setLayout(new FlowLayout());
        panelRojo.setBackground(Color.LIGHT_GRAY);
        panelRojo.add(new JLabel("Rojo (s):"));
        spinnerRojo = new JSpinner(new SpinnerNumberModel(tiempoRojo, 1, 30, 1));
        spinnerRojo.setPreferredSize(new Dimension(60, 25));
        panelRojo.add(spinnerRojo);
        
        // Tiempo Verde
        JPanel panelVerde = new JPanel();
        panelVerde.setLayout(new FlowLayout());
        panelVerde.setBackground(Color.LIGHT_GRAY);
        panelVerde.add(new JLabel("Verde (s):"));
        spinnerVerde = new JSpinner(new SpinnerNumberModel(tiempoVerde, 1, 30, 1));
        spinnerVerde.setPreferredSize(new Dimension(60, 25));
        panelVerde.add(spinnerVerde);
        
        // Tiempo Amarillo
        JPanel panelAmarillo = new JPanel();
        panelAmarillo.setLayout(new FlowLayout());
        panelAmarillo.setBackground(Color.LIGHT_GRAY);
        panelAmarillo.add(new JLabel("Amarillo (s):"));
        spinnerAmarillo = new JSpinner(new SpinnerNumberModel(tiempoAmarillo, 1, 10, 1));
        spinnerAmarillo.setPreferredSize(new Dimension(60, 25));
        panelAmarillo.add(spinnerAmarillo);
        
        // Boton aplicar
        btnAplicarTiempos = new JButton("Aplicar Configuracion");
        btnAplicarTiempos.addActionListener(e -> aplicarNuevosTiempos());
        btnAplicarTiempos.setPreferredSize(new Dimension(160, 30));
        
        // Agregar componentes al panel
        panel.add(Box.createVerticalStrut(10));
        panel.add(panelVelocidad);
        panel.add(Box.createVerticalStrut(15));
        panel.add(panelRojo);
        panel.add(Box.createVerticalStrut(10));
        panel.add(panelVerde);
        panel.add(Box.createVerticalStrut(10));
        panel.add(panelAmarillo);
        panel.add(Box.createVerticalStrut(20));
        panel.add(btnAplicarTiempos);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private void aplicarNuevosTiempos() {
        tiempoRojo = (Integer) spinnerRojo.getValue();
        tiempoVerde = (Integer) spinnerVerde.getValue();
        tiempoAmarillo = (Integer) spinnerAmarillo.getValue();
        multiplicadorVelocidad = (Double) spinnerVelocidad.getValue();
        
        // Reiniciar el semaforo con los nuevos tiempos
        reiniciarSemaforo();
    }
    
    private void reiniciarSemaforo() {
        timer.stop();
        estadoActual = ROJO;
        contadorTiempo = 0;
        contadorParpadeo = 0;
        parpadeando = false;
        
        // Encender luz roja
        luzRoja.setColor(Color.RED);
        luzAmarilla.setColor(Color.GRAY);
        luzVerde.setColor(Color.GRAY);
        
        // Actualizar mensajes
        labelEstado.setText("ESTADO: ROJO");
        labelMensaje.setText("¡ALTO!");
        labelMensaje.setForeground(Color.RED);
        
        // Reiniciar timer con velocidad aplicada
        timer.setDelay((int)(1000 / multiplicadorVelocidad));
        timer.start();
    }
    
    private void configurarVentana() {
        setSize(380, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);
        
        // Asegurar que la ventana sea visible
        setVisible(true);
        
        // Centrar la ventana en la pantalla
        setLocationRelativeTo(null);
        
        // Configurar el comportamiento de cierre
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    
    private void iniciarTimer() {
        timer = new Timer((int)(1000 / multiplicadorVelocidad), new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarEstado();
            }
        });
        timer.start();
    }
    
    private void cambiarEstado() {
        contadorTiempo++;
        
        switch (estadoActual) {
            case ROJO:
                // Rojo por tiempo configurado, luego ir a VERDE
                if (contadorTiempo >= tiempoRojo) {
                    cambiarAVerde();
                }
                break;
                
            case VERDE:
                // Verde por tiempo configurado, luego ir a AMARILLO
                if (contadorTiempo >= tiempoVerde) {
                    cambiarAAmarillo();
                }
                break;
                
            case AMARILLO:
                if (parpadeando) {
                    // Parpadeo por tiempo configurado (ciclos de 100ms)
                    contadorParpadeo++;
                    if (contadorParpadeo >= (tiempoAmarillo * 10)) { // tiempoAmarillo segundos
                        // Despues del amarillo siempre va al ROJO
                        cambiarARojo();
                    } else {
                        // Alternar entre amarillo y gris
                        if (luzAmarilla.getColor() == Color.YELLOW) {
                            luzAmarilla.setColor(Color.GRAY);
                        } else {
                            luzAmarilla.setColor(Color.YELLOW);
                        }
                    }
                }
                break;
        }
    }
    
    private void cambiarAVerde() {
        parpadeando = false;
        timer.setDelay((int)(1000 / multiplicadorVelocidad));
        contadorTiempo = 0;
        estadoActual = VERDE;
        
        // Apagar otras luces y encender verde
        luzAmarilla.setColor(Color.GRAY);
        luzVerde.setColor(Color.GREEN);
        luzRoja.setColor(Color.GRAY);
        
        // Actualizar mensajes
        labelEstado.setText("ESTADO: VERDE");
        labelMensaje.setText("¡SIGA ADELANTE!");
        labelMensaje.setForeground(Color.GREEN);
    }
    
    private void cambiarAAmarillo() {
        timer.setDelay((int)(100 / multiplicadorVelocidad)); // Cambiar a parpadeo rápido
        parpadeando = true;
        contadorParpadeo = 0;
        contadorTiempo = 0;
        estadoActual = AMARILLO;
        
        // Apagar otras luces y encender amarilla
        luzRoja.setColor(Color.GRAY);
        luzVerde.setColor(Color.GRAY);
        luzAmarilla.setColor(Color.YELLOW);
        
        // Actualizar mensajes
        labelEstado.setText("ESTADO: AMARILLO (ADVERTENCIA)");
        labelMensaje.setText("¡TOME PRECAUCIÓN!");
        labelMensaje.setForeground(Color.YELLOW);
    }
    
    private void cambiarARojo() {
        timer.setDelay((int)(1000 / multiplicadorVelocidad));
        contadorTiempo = 0;
        estadoActual = ROJO;
        
        // Apagar otras luces y encender roja
        luzAmarilla.setColor(Color.GRAY);
        luzVerde.setColor(Color.GRAY);
        luzRoja.setColor(Color.RED);
        
        // Actualizar mensajes
        labelEstado.setText("ESTADO: ROJO");
        labelMensaje.setText("¡ALTO!");
        labelMensaje.setForeground(Color.RED);
    }
}