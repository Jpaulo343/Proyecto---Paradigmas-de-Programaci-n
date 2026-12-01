package cemestre.vista;

import cemestre.modelo.Bloque;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

// Panel que muestra de forma visual el horario semanal de la combinación seleccionada
public class PanelHorario extends JPanel {

    //---------------------------------------------Atributos----------------------------------------------------------------------

    private static final int HORA_INICIO = 7;
    private static final int HORA_FIN = 21;
    private static final int MINUTO_INICIO = HORA_INICIO * 60; // 420
    private static final int PIXELS_POR_HORA = 60;             // 1 pixel = 1 minuto

    // Paleta de colores para diferenciar cada curso (todos los bloques del mismo curso comparten color)
    private static final Color[] COLORES_CURSOS = {
        new Color(52, 110, 165),  // azul acero
        new Color(58, 134, 102),  // verde bosque
        new Color(196, 112, 54),  // terracota
        new Color(122, 90, 165),  // morado pizarra
        new Color(45, 136, 148),  // turquesa oscuro
        new Color(172, 74, 106),  // vino suave
        new Color(115, 125, 135)  // gris pizarra
    };

    // Medidas del panel de horario
    private static final int ANCHO_HORAS = 60;
    private static final int ALTO_ENCABEZADO_DIAS = 32;
    private static final int MARGEN_VERTICAL = 12; // aire arriba de 07:00 y abajo de 21:00

    private static final Color COLOR_LINEA_HORA = new Color(200, 200, 200);
    private static final Color COLOR_LINEA_MEDIA = new Color(230, 230, 230);
    private static final Color COLOR_TEXTO_GRIS = new Color(70, 70, 70);

    private static final String[] NOMBRES_DIAS = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado"};
    private static final int NUM_DIAS = NOMBRES_DIAS.length; // 6 días

    // Diccionario que traduce el código del día a su número de columna (0..5)
    private static final Map<String, Integer> INDICE_DIA = Map.of(
        "LUN", 0,
        "MAR", 1,
        "MIE", 2,
        "JUE", 3,
        "VIE", 4,
        "SAB", 5
    );

    // Colores del banner superior (azul para válidas, rojo suave para rechazadas)
    private static final Color COLOR_AZUL = new Color(0, 58, 112);
    private static final Color COLOR_ROJO_RECHAZO = new Color(165, 38, 38);

    private Combinacion combinacion;

    private final JLabel bannerEstado = new JLabel("Seleccione una combinación", SwingConstants.CENTER);
    private final EncabezadoDias encabezadoDias = new EncabezadoDias();
    private final CuadriculaPanel cuadricula = new CuadriculaPanel();

    //---------------------------------------------Constructor----------------------------------------------------------------------

    public PanelHorario() {
        setLayout(new BorderLayout()); // forma en que se organizan los componentes dentro del panel

        // Franja superior con el título y estado de la combinación
        bannerEstado.setOpaque(true);
        bannerEstado.setBackground(COLOR_AZUL);
        bannerEstado.setForeground(Color.WHITE);
        bannerEstado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        bannerEstado.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        // Cuadrícula con scroll y encabezado de días fijo arriba
        JScrollPane scroll = new JScrollPane(cuadricula);
        scroll.setColumnHeaderView(encabezadoDias);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(null);

        add(bannerEstado, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    //---------------------------------------------Métodos----------------------------------------------------------------------

    // Cambia la combinación actual y actualiza lo que se muestra
    public void setCombinacion(Combinacion combinacion) {
        this.combinacion = combinacion;
        actualizarBanner();
        encabezadoDias.repaint();
        cuadricula.repaint();
    }

    // Actualiza el texto y color del banner superior según si la combinación es válida o rechazada
    private void actualizarBanner() {
        if (combinacion == null) {
            bannerEstado.setBackground(COLOR_AZUL);
            bannerEstado.setText("Seleccione una combinación");
            return;
        }
        bannerEstado.setBackground(combinacion.esValida() ? COLOR_AZUL : COLOR_ROJO_RECHAZO);
        bannerEstado.setText("Combinación " + combinacion.getId()
                + "  ·  " + combinacion.getCreditosTotales() + " créditos  ·  "
                + combinacion.getEstado());
    }

    // Devuelve el índice de columna (0..5) correspondiente al código de día, o -1 si no existe
    private int indiceDia(String dia) {
        if (dia == null) {
            return -1;
        }
        return INDICE_DIA.getOrDefault(dia.trim().toUpperCase(), -1);
    }

    //---------------------------------------------Subclases----------------------------------------------------------------------

    //--------------------------------------------------------------------------
    // Subclase 1: EncabezadoDias
    // Barra fija de arriba que dibuja "Lunes", "Martes", "Miércoles"...
    // No se mueve al hacer scroll vertical, pero se estira igual que la cuadrícula.
    private class EncabezadoDias extends JPanel {

        EncabezadoDias() {
            setBackground(Color.WHITE);
            // Ancho mínimo 540 px para los 6 días (si la ventana es más ancha, Swing lo estira solo)
            // Alto fijo de 32 px (ALTO_ENCABEZADO_DIAS)
            setPreferredSize(new Dimension(540, ALTO_ENCABEZADO_DIAS));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Limpia el panel pintando el fondo blanco
            Graphics2D g2 = (Graphics2D) g; // Convierte el pincel básico a Graphics2D

            // Suaviza los bordes de las letras para que no se vean pixeladas
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Ancho de cada columna de día: ancho total menos los 60 px de la columna de horas, dividido entre 6
            int anchoCol = (getWidth() - ANCHO_HORAS) / NUM_DIAS;

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g2.setColor(COLOR_TEXTO_GRIS);

            // FontMetrics permite medir cuántos píxeles ocupa un texto en pantalla
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < NUM_DIAS; i++) {
                String nombre = NOMBRES_DIAS[i];

                // Coordenada X donde empieza la columna del día i
                int xCol = ANCHO_HORAS + i * anchoCol;

                // Centra el nombre horizontalmente dentro de su columna
                int xTexto = xCol + (anchoCol - fm.stringWidth(nombre)) / 2;

                // Centra el nombre verticalmente; drawString usa la línea base del texto, por eso se suma getAscent()
                int yTexto = (getHeight() + fm.getAscent()) / 2;

                g2.drawString(nombre, xTexto, yTexto);
            }

            // Línea gris en el borde inferior para separar los días de la cuadrícula
            g2.setColor(COLOR_LINEA_HORA);
            g2.drawLine(ANCHO_HORAS, getHeight() - 1, ANCHO_HORAS + anchoCol * NUM_DIAS, getHeight() - 1);
        }
    }

    //--------------------------------------------------------------------------
    // Subclase 2: CuadriculaPanel
    // Lienzo principal con scroll: dibuja la columna de horas (07:00 a 21:00),
    // las líneas horizontales (horas y medias horas), las verticales (días)
    // y los bloques de cada curso encima.

    private class CuadriculaPanel extends JPanel {

        CuadriculaPanel() {
            setBackground(Color.WHITE);

            // Altura total del lienzo: 12 px arriba + (14 horas * 60 px) + 12 px abajo = 864 px
            // Como supera el alto de la ventana, JScrollPane activa la barra de scroll automáticamente
            int altoTotal = MARGEN_VERTICAL * 2 + (HORA_FIN - HORA_INICIO) * PIXELS_POR_HORA;
            setPreferredSize(new Dimension(540, altoTotal));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Limpia el panel pintando el fondo blanco
            Graphics2D g2 = (Graphics2D) g;

            // Suaviza figuras (esquinas redondeadas) y letras
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Primero se dibuja el fondo de la cuadrícula y luego los bloques encima
            dibujarCuadricula(g2);
            dibujarBloques(g2);
        }

        // Recorre los cursos de la combinación y dibuja cada bloque en su día y franja horaria
        private void dibujarBloques(Graphics2D g2) {
            if (combinacion == null) {
                return;
            }

            int anchoCol = (getWidth() - ANCHO_HORAS) / NUM_DIAS;
            List<Curso> cursos = combinacion.getCursos();

            for (int i = 0; i < cursos.size(); i++) {
                Curso curso = cursos.get(i);
                // El módulo (%) evita salirse del arreglo si hay más cursos que colores
                Color colorCurso = COLORES_CURSOS[i % COLORES_CURSOS.length];

                for (Bloque b : curso.getGrupo().getHorarios()) {
                    int col = indiceDia(b.getDia());
                    if (col == -1) {
                        continue; // Día desconocido, se omite por seguridad
                    }

                    // Coordenadas del rectángulo del bloque (3 px de margen a cada lado)
                    int x = ANCHO_HORAS + col * anchoCol + 3;
                    int ancho = anchoCol - 6;

                    // Se convierten los minutos a píxeles con PIXELS_POR_HORA / 60
                    int y = MARGEN_VERTICAL + (b.getInicioMinutos() - MINUTO_INICIO) * PIXELS_POR_HORA / 60;
                    int duracionMin = b.getFinMinutos() - b.getInicioMinutos();
                    int alto = Math.max(20, duracionMin * PIXELS_POR_HORA / 60);

                    dibujarTarjetaBloque(g2, curso, b, colorCurso, x, y, ancho, alto);
                }
            }
        }

        // Dibuja un rectángulo redondeado con horario, código + grupo y nombre del curso
        private void dibujarTarjetaBloque(Graphics2D g2, Curso curso, Bloque b, Color color,
                                          int x, int y, int ancho, int alto) {
            // Fondo redondeado con esquinas de 10 px
            g2.setColor(color);
            g2.fillRoundRect(x, y, ancho, alto, 10, 10);

            // Borde un poco más oscuro alrededor de la tarjeta
            g2.setColor(color.darker());
            g2.drawRoundRect(x, y, ancho, alto, 10, 10);

            // Recorte (clip): impide que el texto se salga de la tarjeta si la ventana es angosta
            Shape recorteAnterior = g2.getClip();
            g2.clipRect(x + 4, y + 2, Math.max(0, ancho - 8), Math.max(0, alto - 4));

            int anchoTexto = ancho - 12; // ancho disponible para texto (6 px de margen a cada lado)
            int yCursor = y + 14;        // posición vertical actual donde se escribe cada línea

            g2.setColor(Color.WHITE);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));

            // Franja horaria (ej. "07:30-09:20")
            dibujarLineaCentrada(g2, b.getInicio() + "-" + b.getFin(), x, ancho, yCursor);
            yCursor += 13;

            // Código del curso y número de grupo
            String codigoYGrupo = curso.getCodigo() + " · G" + curso.getGrupo().getNumero();
            dibujarLineaCentrada(g2, codigoYGrupo, x, ancho, yCursor);
            yCursor += 13;

            // Nombre del curso con salto de línea automático y centrado
            dibujarTextoConSalto(g2, curso.getNombre(), x, ancho, yCursor, anchoTexto, y + alto - 4);

            // Se restaura el recorte para no afectar el dibujo de las demás tarjetas
            g2.setClip(recorteAnterior);
        }

        // Dibuja una línea centrada horizontalmente dentro de la tarjeta [x, x + ancho]
        private void dibujarLineaCentrada(Graphics2D g2, String texto, int x, int ancho, int y) {
            FontMetrics fm = g2.getFontMetrics();
            int xCentrado = x + (ancho - fm.stringWidth(texto)) / 2;
            g2.drawString(texto, xCentrado, y);
        }

        // Escribe un texto largo en varias líneas centradas dentro de anchoMax, sin pasarse de yMax
        private void dibujarTextoConSalto(Graphics2D g2, String texto, int xTarjeta, int anchoTarjeta,
                                          int yInicial, int anchoMax, int yMax) {
            FontMetrics fm = g2.getFontMetrics();
            int salto = fm.getHeight();
            int y = yInicial;

            StringBuilder linea = new StringBuilder();
            for (String palabra : texto.split(" ")) {
                String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
                if (fm.stringWidth(prueba) <= anchoMax) {
                    linea.setLength(0);
                    linea.append(prueba);
                } else {
                    if (linea.length() > 0) {
                        if (y > yMax) {
                            return;
                        }
                        dibujarLineaCentrada(g2, linea.toString(), xTarjeta, anchoTarjeta, y);
                        y += salto;
                    }
                    linea.setLength(0);
                    linea.append(palabra);
                }
            }
            if (linea.length() > 0 && y <= yMax) {
                dibujarLineaCentrada(g2, linea.toString(), xTarjeta, anchoTarjeta, y);
            }
        }

        private void dibujarCuadricula(Graphics2D g2) {
            // Se usa la misma fórmula que EncabezadoDias para que las columnas queden alineadas
            int anchoCol = (getWidth() - ANCHO_HORAS) / NUM_DIAS;
            int xFin = ANCHO_HORAS + anchoCol * NUM_DIAS; // Coordenada X donde termina la última columna

            int yInicio = MARGEN_VERTICAL;                                           // Y de las 07:00 (12 px)
            int yFin = MARGEN_VERTICAL + (HORA_FIN - HORA_INICIO) * PIXELS_POR_HORA; // Y de las 21:00 (852 px)

            // Se guarda el trazo sólido normal y se crea uno punteado (3 px de línea, 3 px de espacio)
            Stroke trazoNormal = g2.getStroke();
            Stroke trazoPunteado = new BasicStroke(1f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 10f, new float[]{3f, 3f}, 0f);

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));

            // Se recorre cada hora desde 7 hasta 21 para dibujar filas horizontales
            for (int hora = HORA_INICIO; hora <= HORA_FIN; hora++) {
                // Posición vertical de esta hora: 07:00 -> 12, 08:00 -> 72, 09:00 -> 132...
                int y = MARGEN_VERTICAL + (hora - HORA_INICIO) * PIXELS_POR_HORA;

                // Etiqueta de hora a la izquierda ("%02d:00" convierte 7 en "07:00")
                // y + 4 baja el texto para que quede alineado al centro de la línea
                g2.setColor(COLOR_TEXTO_GRIS);
                g2.drawString(String.format("%02d:00", hora), 12, y + 4);

                // Línea sólida horizontal de la hora en punto (desde X=60 hasta el borde derecho)
                g2.setStroke(trazoNormal);
                g2.setColor(COLOR_LINEA_HORA);
                g2.drawLine(ANCHO_HORAS, y, xFin, y);

                // Línea punteada horizontal a la mitad de la hora (07:30, 08:30, ..., 20:30)
                // El if evita dibujar una media hora después de las 21:00
                if (hora < HORA_FIN) {
                    int yMedia = y + PIXELS_POR_HORA / 2; // 30 px más abajo
                    g2.setStroke(trazoPunteado);
                    g2.setColor(COLOR_LINEA_MEDIA);
                    g2.drawLine(ANCHO_HORAS, yMedia, xFin, yMedia);
                }
            }

            // Se restaura el trazo sólido y se dibujan las líneas verticales que separan los días
            // Con 6 días se dibujan 7 líneas (i = 0..6): borde izquierdo de Lunes hasta borde derecho de Sábado
            g2.setStroke(trazoNormal);
            g2.setColor(COLOR_LINEA_HORA);
            for (int i = 0; i <= NUM_DIAS; i++) {
                int x = ANCHO_HORAS + i * anchoCol;
                g2.drawLine(x, yInicio, x, yFin);
            }
        }
    }
}
