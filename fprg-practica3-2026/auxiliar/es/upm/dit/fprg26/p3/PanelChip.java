package es.upm.dit.fprg26.p3;

import module java.base;
import module java.desktop;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Panel que dibuja la cuadrícula de un chip con la intensidad de cada punto: cuantas más
 * secuencias reconoce su reconocedor, más brilla (un <em>mapa de calor</em>).
 * <p>
 * Cada punto muestra el nombre de su reconocedor y su recuento; al dejar el ratón sobre él,
 * aparecen también su patrón (si se conoce) y el porcentaje de secuencias que reconoce.
 * </p>
 * <p>
 * Forma parte de la interfaz gráfica auxiliar: <strong>no es necesario entender su código, ni
 * mucho menos modificarlo</strong>.
 * </p>
 */
final class PanelChip extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int ANCHO_CELDA = 150;
    private static final int ALTO_CELDA = 92;
    private static final int MARGEN = 12;
    private static final Color FONDO = Color.WHITE;
    private static final Color BORDE = new Color(0xc9ced6);
    private static final Color TEXTO = new Color(0x1f2328);
    private static final Color TEXTO_SECUNDARIO = new Color(0x57606a);
    private static final Color APAGADO = new Color(0x3b4048);
    private static final Color ENCENDIDO = new Color(0xffd600);
    private static final Color SELECCION = new Color(0x58a6ff);

    private transient List<String> nombres = List.of();
    private transient List<String> patrones = List.of();
    private transient List<Integer> recuentos;
    private int columnas = 1;
    private int secuencias;
    private transient Point celdaBajoRaton;

    /**
     * Crea un panel vacío.
     */
    PanelChip() {
        setBackground(FONDO);
        setToolTipText("");
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent evento) {
                marcar(celdaEn(evento.getX(), evento.getY()));
            }

            @Override
            public void mouseExited(MouseEvent evento) {
                marcar(null);
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    /**
     * Cambia el chip que se dibuja.
     *
     * @param nombres nombres de los reconocedores, fila a fila
     * @param patrones patrones de los reconocedores, en el mismo orden (o null si no se conocen)
     * @param recuentos número de secuencias que reconoce cada uno (o null si aún no se ha
     *                  analizado nada)
     * @param columnas número de columnas de la cuadrícula
     * @param secuencias número de secuencias analizadas
     */
    void mostrar(List<String> nombres, List<String> patrones, List<Integer> recuentos, int columnas, int secuencias) {
        this.nombres = new ArrayList<String>(nombres);
        this.patrones = patrones == null ? null : new ArrayList<String>(patrones);
        this.recuentos = recuentos == null ? null : new ArrayList<Integer>(recuentos);
        this.columnas = Math.max(1, columnas);
        this.secuencias = secuencias;
        this.celdaBajoRaton = null;
        revalidate();
        repaint();
    }

    private int filas() {
        return (nombres.size() + columnas - 1) / columnas;
    }

    private int maximo() {
        int maximo = 0;
        if (recuentos != null) {
            for (int recuento : recuentos) {
                maximo = Math.max(maximo, recuento);
            }
        }
        return maximo;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(2 * MARGEN + Math.max(3, columnas) * ANCHO_CELDA, 2 * MARGEN + Math.max(1, filas()) * ALTO_CELDA);
    }

    @Override
    public String getToolTipText(MouseEvent evento) {
        Point celda = celdaEn(evento.getX(), evento.getY());
        if (celda == null) {
            return null;
        }
        int indice = celda.y * columnas + celda.x;
        String texto = "<html><b>" + html(nombres.get(indice)) + "</b>";
        if (patrones != null) {
            texto += "<br><tt>" + html(patrones.get(indice)) + "</tt>";
        }
        texto += "<br>fila " + celda.y + ", columna " + celda.x;
        if (recuentos != null) {
            int recuento = recuentos.get(indice);
            texto += "<br>" + recuento + " de " + secuencias + " secuencias";
            if (secuencias > 0) {
                texto += String.format(" (%.1f %%)", 100.0 * recuento / secuencias);
            }
        }
        return texto + "</html>";
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int maximo = maximo();
        for (int indice = 0; indice < nombres.size(); indice++) {
            int x = MARGEN + (indice % columnas) * ANCHO_CELDA;
            int y = MARGEN + (indice / columnas) * ALTO_CELDA;
            dibujarCelda(g, x, y, indice, maximo);
        }
        if (celdaBajoRaton != null) {
            g.setColor(SELECCION);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(MARGEN + celdaBajoRaton.x * ANCHO_CELDA + 2, MARGEN + celdaBajoRaton.y * ALTO_CELDA + 2,
                    ANCHO_CELDA - 4, ALTO_CELDA - 4, 12, 12);
        }
        g.dispose();
    }

    private void dibujarCelda(Graphics2D g, int x, int y, int indice, int maximo) {
        g.setColor(FONDO);
        g.fillRoundRect(x + 4, y + 4, ANCHO_CELDA - 8, ALTO_CELDA - 8, 12, 12);
        g.setColor(BORDE);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x + 4, y + 4, ANCHO_CELDA - 8, ALTO_CELDA - 8, 12, 12);

        int recuento = recuentos == null ? 0 : recuentos.get(indice);
        float intensidad = maximo == 0 ? 0f : (float) recuento / maximo;
        int cx = x + 30;
        int cy = y + ALTO_CELDA / 2;
        if (intensidad > 0) {
            float[] fracciones = { 0f, 0.55f, 1f };
            Color[] colores = { new Color(0xfff59d), new Color(255, 214, 0, (int) (80 + 140 * intensidad)),
                new Color(255, 214, 0, 0) };
            g.setPaint(new RadialGradientPaint(cx, cy, 10 + 12 * intensidad, fracciones, colores));
            g.fillOval(cx - 22, cy - 22, 44, 44);
        }
        g.setColor(mezclar(APAGADO, ENCENDIDO, intensidad));
        g.fillOval(cx - 10, cy - 10, 20, 20);

        g.setColor(TEXTO);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g.drawString(recortar(g, nombres.get(indice), ANCHO_CELDA - 70), x + 52, cy - 4);
        g.setColor(TEXTO_SECUNDARIO);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.drawString(recuentos == null ? "sin analizar" : recuento + (recuento == 1 ? " secuencia" : " secuencias"),
                x + 52, cy + 14);
    }

    private static Color mezclar(Color desde, Color hasta, float fraccion) {
        return new Color(Math.round(desde.getRed() + (hasta.getRed() - desde.getRed()) * fraccion),
                Math.round(desde.getGreen() + (hasta.getGreen() - desde.getGreen()) * fraccion),
                Math.round(desde.getBlue() + (hasta.getBlue() - desde.getBlue()) * fraccion));
    }

    private static String recortar(Graphics2D g, String texto, int ancho) {
        FontMetrics medidas = g.getFontMetrics();
        if (medidas.stringWidth(texto) <= ancho) {
            return texto;
        }
        String recortado = texto;
        while (!recortado.isEmpty() && medidas.stringWidth(recortado + "…") > ancho) {
            recortado = recortado.substring(0, recortado.length() - 1);
        }
        return recortado + "…";
    }

    private Point celdaEn(int x, int y) {
        int columna = Math.floorDiv(x - MARGEN, ANCHO_CELDA);
        int fila = Math.floorDiv(y - MARGEN, ALTO_CELDA);
        if (columna < 0 || columna >= columnas || fila < 0 || fila * columnas + columna >= nombres.size()) {
            return null;
        }
        return new Point(columna, fila);
    }

    private void marcar(Point celda) {
        if (!Objects.equals(celda, celdaBajoRaton)) {
            celdaBajoRaton = celda;
            repaint();
        }
    }

    private static String html(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
