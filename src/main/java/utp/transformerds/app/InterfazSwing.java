package utp.transformerds.app;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Interfaz gráfica Swing para el clasificador de intenciones.
 * Fondo blanco, barra de búsqueda redondeada y barras de probabilidad animadas.
 */
public final class InterfazSwing {

    // ── Colores ──────────────────────────────────────────────────────────
    private static final Color BLANCO       = Color.WHITE;
    private static final Color FONDO        = new Color(0xF8FAFC);
    private static final Color BORDE_CAMPO  = new Color(0xE2E8F0);
    private static final Color BORDE_FOCUS  = new Color(0x6366F1);
    private static final Color AZUL_1       = new Color(0x6366F1);
    private static final Color AZUL_2       = new Color(0x3B82F6);
    private static final Color TEXTO_OSCURO = new Color(0x1E293B);
    private static final Color TEXTO_GRIS   = new Color(0x64748B);
    private static final Color BARRA_BG     = new Color(0xF1F5F9);
    private static final Color BADGE_BG     = new Color(0xEDE9FE);
    private static final Color BADGE_TEXTO  = new Color(0x6366F1);
    private static final Color AMARILLO_BG  = new Color(0xFEFCE8);
    private static final Color AMARILLO_BRD = new Color(0xFDE68A);

    // ── Descripciones y emojis por clase ─────────────────────────────────
    private static final String[][] INFO = {
        {"alarm_set",       "⏰", "Configurar una alarma o temporizador"},
        {"calendar_set",    "📅", "Crear un evento, cita o recordatorio"},
        {"cooking_recipe",  "🍳", "Buscar o pedir una receta de cocina"},
        {"email_sendemail", "📧", "Redactar y enviar un correo electrónico"},
        {"play_music",      "🎵", "Reproducir música, canciones o listas"},
        {"weather_query",   "🌤", "Consultar el clima o la previsión del tiempo"},
    };

    private static String emoji(String clase) {
        for (String[] row : INFO) if (row[0].equals(clase)) return row[1];
        return "🤖";
    }
    private static String desc(String clase) {
        for (String[] row : INFO) if (row[0].equals(clase)) return row[2];
        return clase;
    }

    // ── Sugerencias ──────────────────────────────────────────────────────
    private static final String[] SUGERENCIAS = {
        "pon una alarma a las 7",
        "qué tiempo hará mañana",
        "pon una canción de jazz",
        "recuerda que tengo reunión el lunes",
        "envía un correo a mamá",
        "cómo hago pasta carbonara",
    };

    private InterfazSwing() {}

    public static void abrir(Clasificador modelo) {
        SwingUtilities.invokeLater(() -> construir(modelo));
    }

    // ── Construcción de la ventana ────────────────────────────────────────
    private static void construir(Clasificador modelo) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        JFrame ventana = new JFrame("Lunae · Clasificador de intenciones");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setMinimumSize(new Dimension(700, 540));
        ventana.setSize(800, 660);
        ventana.setLocationRelativeTo(null);

        // ── Panel de fondo con imagen ──
        PanelFondo fondo = new PanelFondo();
        fondo.setLayout(new BorderLayout());

        // ── Panel central: resultados con scroll ──
        PanelResultados panelResultados = new PanelResultados();
        JScrollPane scroll = new JScrollPane(panelResultados);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBackground(new Color(0, 0, 0, 0));
        scroll.getViewport().setBackground(new Color(0, 0, 0, 0));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // ── Panel inferior: sugerencias + barra de búsqueda ──
        JPanel panelInferior = new JPanel();
        panelInferior.setLayout(new BoxLayout(panelInferior, BoxLayout.Y_AXIS));
        panelInferior.setOpaque(false);
        panelInferior.setBorder(new EmptyBorder(0, 40, 28, 40));

        // Sugerencias
        JPanel panelSug = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        panelSug.setOpaque(false);
        panelSug.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campo de texto
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campo.setForeground(TEXTO_OSCURO);
        campo.setBorder(new EmptyBorder(0, 8, 0, 8));
        campo.setBackground(BLANCO);

        JButton btnBuscar = new BotonGradiente("Clasificar", AZUL_1, AZUL_2);

        PanelRedondeado panelCampo = new PanelRedondeado(16, BLANCO, BORDE_CAMPO);
        panelCampo.setLayout(new BorderLayout(6, 0));
        panelCampo.setBorder(new EmptyBorder(6, 14, 6, 10));
        panelCampo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        panelCampo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCampo.add(campo, BorderLayout.CENTER);
        panelCampo.add(btnBuscar, BorderLayout.EAST);

        campo.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { panelCampo.setBorderColor(BORDE_FOCUS); panelCampo.repaint(); }
            public void focusLost(FocusEvent e)   { panelCampo.setBorderColor(BORDE_CAMPO); panelCampo.repaint(); }
        });

        for (String sug : SUGERENCIAS) {
            JButton b = new BotonSugerencia(sug);
            b.addActionListener(e -> {
                campo.setText(sug);
                campo.requestFocusInWindow();
            });
            panelSug.add(b);
        }

        panelInferior.add(panelSug);
        panelInferior.add(Box.createVerticalStrut(8));
        panelInferior.add(panelCampo);

        // ── Acción clasificar ──
        Runnable accionClasificar = () -> {
            String texto = campo.getText().trim();
            if (texto.isEmpty()) { campo.requestFocusInWindow(); return; }
            btnBuscar.setEnabled(false);
            btnBuscar.setText("...");
            SwingWorker<Resultado, Void> worker = new SwingWorker<>() {
                protected Resultado doInBackground() {
                    return ServicioInferencia.predecir(modelo, new Solicitud(System.currentTimeMillis(), texto));
                }
                protected void done() {
                    try {
                        panelResultados.mostrar(get(), texto);
                        scroll.getVerticalScrollBar().setValue(0);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ventana,
                                "Error al clasificar: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                    } finally {
                        btnBuscar.setEnabled(true);
                        btnBuscar.setText("Clasificar");
                    }
                }
            };
            worker.execute();
        };

        btnBuscar.addActionListener(e -> accionClasificar.run());
        campo.addActionListener(e -> accionClasificar.run());

        fondo.add(scroll,        BorderLayout.CENTER);
        fondo.add(panelInferior, BorderLayout.SOUTH);

        ventana.setContentPane(fondo);
        ventana.setVisible(true);
        campo.requestFocusInWindow();
    }

    // ══════════════════════════════════════════════════════════════════════
    // Panel con imagen de fondo escalada — carga assets/fondo.png/jpg/jpeg
    // ══════════════════════════════════════════════════════════════════════
    private static final class PanelFondo extends JPanel {
        private Image imagen = null;

        PanelFondo() {
            setBackground(FONDO);
            for (String ext : new String[]{"png", "jpg", "jpeg"}) {
                java.io.File f = new java.io.File("assets/fondo." + ext);
                if (f.exists()) {
                    imagen = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (imagen != null) {
                int pw = getWidth(), ph = getHeight();
                int iw = imagen.getWidth(null), ih = imagen.getHeight(null);
                if (iw > 0 && ih > 0) {
                    double escala = Math.max((double) pw / iw, (double) ph / ih);
                    int nw = (int) (iw * escala), nh = (int) (ih * escala);
                    int ox = (pw - nw) / 2, oy = (ph - nh) / 2;
                    g.drawImage(imagen, ox, oy, nw, nh, this);
                    // Capa blanca semitransparente para que el texto se lea bien
                    g.setColor(new Color(255, 255, 255, 90));
                    g.fillRect(0, 0, pw, ph);
                }
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Panel de resultados
    // ══════════════════════════════════════════════════════════════════════
    private static final class PanelResultados extends JPanel {
        // Morado medio blanco: RGB(230, 220, 255) con transparencia
        private static final Color FONDO_RESULTADO = new Color(230, 220, 255, 200);

        PanelResultados() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(16, 32, 16, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(FONDO_RESULTADO);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }

        void mostrar(Resultado resultado, String textoOriginal) {
            removeAll();

            String[] clases = resultado.clases();
            double[] probs  = resultado.probabilidades();

            // Ordenar de mayor a menor probabilidad
            Integer[] orden = IntStream.range(0, probs.length).boxed().toArray(Integer[]::new);
            Arrays.sort(orden, (a, b) -> Double.compare(probs[b], probs[a]));

            String claseTop = clases[orden[0]];
            double probTop  = probs[orden[0]];

            // ── Cabecera del resultado ──
            JPanel cabRes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            cabRes.setBackground(FONDO);
            cabRes.setAlignmentX(LEFT_ALIGNMENT);
            cabRes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

            JLabel lblEmoji = new JLabel(emoji(claseTop));
            lblEmoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

            JLabel lblClase = new JLabel(claseTop);
            lblClase.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblClase.setForeground(TEXTO_OSCURO);

            JLabel lblBadge = new BadgeLabel(String.format("%.1f%%", probTop * 100));

            cabRes.add(lblEmoji);
            cabRes.add(lblClase);
            cabRes.add(lblBadge);

            JLabel lblDesc = new JLabel(desc(claseTop));
            lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblDesc.setForeground(TEXTO_GRIS);
            lblDesc.setAlignmentX(LEFT_ALIGNMENT);
            lblDesc.setBorder(new EmptyBorder(2, 4, 14, 0));

            add(cabRes);
            add(lblDesc);

            // ── Barras por clase ──
            for (int i = 0; i < orden.length; i++) {
                int idx = orden[i];
                FilaBarra fila = new FilaBarra(clases[idx], probs[idx], i == 0);
                fila.setAlignmentX(LEFT_ALIGNMENT);
                add(fila);
                add(Box.createVerticalStrut(6));
            }

            // ── Texto analizado ──
            JPanel cajaTxt = new PanelRedondeado(10, new Color(0xF8FAFC), BORDE_CAMPO);
            cajaTxt.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
            cajaTxt.setAlignmentX(LEFT_ALIGNMENT);
            cajaTxt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            cajaTxt.setBorder(new EmptyBorder(0, 10, 0, 10));

            JLabel lblTxtPre = new JLabel("Texto analizado: ");
            lblTxtPre.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblTxtPre.setForeground(TEXTO_GRIS);

            JLabel lblTxt = new JLabel("\"" + textoOriginal + "\"");
            lblTxt.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            lblTxt.setForeground(TEXTO_OSCURO);

            cajaTxt.add(lblTxtPre);
            cajaTxt.add(lblTxt);

            add(Box.createVerticalStrut(14));
            add(cajaTxt);

            revalidate();
            repaint();

            // Animar barras con un pequeño retardo para que se vea la animación
            Timer timer = new Timer(60, null);
            timer.addActionListener(e -> {
                for (Component c : getComponents()) {
                    if (c instanceof FilaBarra fb) fb.animar();
                }
                timer.stop();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Fila con barra de probabilidad animada
    // ══════════════════════════════════════════════════════════════════════
    private static final class FilaBarra extends JPanel {
        private final double probFinal;
        private double probActual = 0;
        private final boolean esTop;
        private Timer animTimer;

        FilaBarra(String nombreClase, double prob, boolean esTop) {
            this.probFinal = prob;
            this.esTop = esTop;
            setLayout(new GridBagLayout());
            setBackground(FONDO);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 2, 0, 2);

            // Nombre clase
            JLabel lblNombre = new JLabel(nombreClase);
            lblNombre.setFont(new Font("Cascadia Code", esTop ? Font.BOLD : Font.PLAIN, 12));
            lblNombre.setForeground(esTop ? TEXTO_OSCURO : TEXTO_GRIS);
            lblNombre.setPreferredSize(new Dimension(170, 20));
            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
            add(lblNombre, gbc);

            // Barra
            BarraProgreso barra = new BarraProgreso(esTop);
            barra.setPreferredSize(new Dimension(300, 10));
            gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
            add(barra, gbc);

            // Porcentaje
            JLabel lblPct = new JLabel(String.format("%.1f%%", prob * 100));
            lblPct.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblPct.setForeground(TEXTO_OSCURO);
            lblPct.setPreferredSize(new Dimension(50, 20));
            lblPct.setHorizontalAlignment(SwingConstants.RIGHT);
            gbc.gridx = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            add(lblPct, gbc);

            // Guardamos referencia a la barra para animar
            putClientProperty("barra", barra);
        }

        void animar() {
            BarraProgreso barra = (BarraProgreso) getClientProperty("barra");
            if (barra == null) return;
            if (animTimer != null) animTimer.stop();
            animTimer = new Timer(16, null);
            animTimer.addActionListener(e -> {
                probActual += (probFinal - probActual) * 0.18;
                barra.setValor(probActual);
                if (Math.abs(probFinal - probActual) < 0.001) {
                    barra.setValor(probFinal);
                    animTimer.stop();
                }
            });
            animTimer.start();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Barra de progreso pintada a mano con gradiente
    // ══════════════════════════════════════════════════════════════════════
    private static final class BarraProgreso extends JPanel {
        private double valor = 0;
        private final boolean esTop;

        BarraProgreso(boolean esTop) {
            this.esTop = esTop;
            setBackground(BARRA_BG);
            setOpaque(false);
        }

        void setValor(double v) { this.valor = v; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), r = h / 2;
            // Fondo
            g2.setColor(BARRA_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, r, r));
            // Relleno con gradiente
            int relleno = (int) (w * valor);
            if (relleno > 0) {
                Color c1 = esTop ? AZUL_1 : new Color(0x93C5FD);
                Color c2 = esTop ? AZUL_2 : new Color(0xC7D2FE);
                g2.setPaint(new GradientPaint(0, 0, c1, relleno, 0, c2));
                g2.fill(new RoundRectangle2D.Float(0, 0, relleno, h, r, r));
            }
            g2.dispose();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Panel con bordes redondeados y borde pintado
    // ══════════════════════════════════════════════════════════════════════
    static final class PanelRedondeado extends JPanel {
        private final int radio;
        private Color colorBorde;

        PanelRedondeado(int radio, Color fondo, Color borde) {
            this.radio = radio;
            this.colorBorde = borde;
            setBackground(fondo);
            setOpaque(false);
        }

        void setBorderColor(Color c) { this.colorBorde = c; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, radio, radio));
            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, radio, radio));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Botón con gradiente azul redondeado
    // ══════════════════════════════════════════════════════════════════════
    private static final class BotonGradiente extends JButton {
        private final Color c1, c2;

        BotonGradiente(String texto, Color c1, Color c2) {
            super(texto);
            this.c1 = c1; this.c2 = c2;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 20, 8, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Color ca = isEnabled() ? c1 : c1.darker();
            Color cb = isEnabled() ? c2 : c2.darker();
            if (getModel().isPressed()) { ca = ca.darker(); cb = cb.darker(); }
            g2.setPaint(new GradientPaint(0, 0, ca, w, 0, cb));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Botón sugerencia (píldora gris claro)
    // ══════════════════════════════════════════════════════════════════════
    private static final class BotonSugerencia extends JButton {
        BotonSugerencia(String texto) {
            super(texto);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(TEXTO_GRIS);
            setBackground(BLANCO);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(5, 13, 5, 13));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fondo = getModel().isRollover() ? BADGE_BG : BLANCO;
            Color borde = getModel().isRollover() ? AZUL_1    : BORDE_CAMPO;
            g2.setColor(fondo);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, getHeight() - 1.2f, getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // Badge de porcentaje (píldora morada)
    // ══════════════════════════════════════════════════════════════════════
    private static final class BadgeLabel extends JLabel {
        BadgeLabel(String texto) {
            super(texto);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(BADGE_TEXTO);
            setBackground(BADGE_BG);
            setOpaque(false);
            setBorder(new EmptyBorder(3, 10, 3, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BADGE_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
