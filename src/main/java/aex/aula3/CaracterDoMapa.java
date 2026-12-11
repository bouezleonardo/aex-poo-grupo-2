package aex.aula3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/**
 * Pinta uma célula do tabuleiro a partir do símbolo recebido da fase.
 * Cada célula ocupa um retângulo fixo: assim, uma pastilha estreita e uma parede
 * larga continuam alinhadas, independentemente da fonte escolhida.
 */
public class CaracterDoMapa extends JComponent {

    public static final Color COR_TEXTO = Color.WHITE;
    public static final Color COR_PAREDE = new Color(0x2255DD);
    public static final Color COR_FUNDO = Color.BLACK;

    // Cores dos personagens
    public static final Color COR_PACMAN = new Color(0xFFCC00);
    public static final Color COR_VERMELHO = new Color(0xFF2222);
    public static final Color COR_AZUL = new Color(0x33AAFF);
    public static final Color COR_ROSA = new Color(0xFF99CC);
    public static final Color COR_LARANJA = new Color(0xFF9900);
    public static final Color COR_ASSUSTADO = new Color(0x4444FF);
    public static final Color COR_PASTILHA = new Color(0xFFDDAA);
    public static final Color COR_ESPECIAL = new Color(0xFFFF88);

    private char caracter;
    // Direcao do personagem que ocupa esta celula.
    private char direcao = ' ';
    private final Font fonte;
    private final int larguraCelula;
    private final int alturaCelula;
    private boolean parede;
    private Tema tema = Tema.CLASSICO;
    private int bordas;

    void setTema(Tema tema) {
        this.tema = tema;
        repaint();
    }

    void setBordas(int bordas) {
        if (this.bordas != bordas) {
            this.bordas = bordas;
            repaint();
        }
    }

    public CaracterDoMapa(char caracter, Font fonte, int larguraCelula, int alturaCelula) {
        this.caracter = caracter;
        this.fonte = fonte;
        this.larguraCelula = larguraCelula;
        this.alturaCelula = alturaCelula;
        this.parede = false;

        // As medidas de referencia sao usadas para desenhar em qualquer escala.
        setPreferredSize(new Dimension(larguraCelula, alturaCelula));
        setOpaque(true);
    }

    /** Troca o caracter desta celula e pede para redesenhar. */
    public void setTexto(char caracter) {
        setTexto(caracter, ' ');
    }

    /** Troca o caracter e a direcao (para girar o sprite). */
    public void setTexto(char caracter, char direcao) {
        if (this.caracter != caracter || this.direcao != direcao || caracter == 'c') {
            this.caracter = caracter;
            this.direcao = direcao;
            repaint();
        }
    }

    public char getTexto() {
        return caracter;
    }

    /** Marca a celula como parede (desenhada como retangulo). */
    public void setParede(boolean parede) {
        if (this.parede != parede) {
            this.parede = parede;
            repaint();
        }
    }

    public boolean isParede() {
        return parede;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.scale((double) getWidth() / larguraCelula, (double) getHeight() / alturaCelula);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // O fundo acompanha a paleta escolhida no menu.
        g2.setColor(tema.fundo);
        g2.fillRect(0, 0, larguraCelula, alturaCelula);

        if (parede) {
            pintarParede(g2);
            g2.dispose();
            return;
        }

        switch (caracter) {
            case 'c': case 'v': case 'a': case 'r': case 'l': case 'x':
                Sprites.desenharPersonagem(g2, caracter, direcao, larguraCelula, alturaCelula, System.nanoTime());
                break;
            case '.':
            case 'o':
            case 'O':
                pintarPastilha(g2);
                break;
            case 'C':
                g2.scale(larguraCelula / 20.0, alturaCelula / 20.0);
                g2.setColor(new Color(0x61C854));
                g2.drawLine(6, 12, 12, 3);
                g2.drawLine(14, 13, 12, 3);
                g2.setColor(new Color(0xFF3452));
                g2.fillOval(2, 10, 8, 8);
                g2.fillOval(10, 11, 8, 8);
                break;
            case '-':
                pintarPorta(g2);
                break;
            default:
                pintarTexto(g2);
        }

        g2.dispose();
    }

    // Parede: um retangulo, opcionalmente com uma faixa escura em volta
    private void pintarParede(Graphics2D g2) {
        double espaco = Aula3Application.ESPACO_ENTRE_BLOCOS;

        int sobraX = (int) Math.round(larguraCelula * espaco);
        int sobraY = (int) Math.round(alturaCelula * espaco);

        g2.setColor(tema.parede);
        g2.fillRect(sobraX, sobraY,
                Math.max(1, larguraCelula - sobraX * 2),
                Math.max(1, alturaCelula - sobraY * 2));

        int tracado = Math.max(1, Math.min(larguraCelula, alturaCelula) / 12);
        g2.setColor(tema.contorno);
        if ((bordas & 1) != 0) g2.fillRect(0, 0, larguraCelula, tracado);
        if ((bordas & 2) != 0) g2.fillRect(0, alturaCelula - tracado, larguraCelula, tracado);
        if ((bordas & 4) != 0) g2.fillRect(0, 0, tracado, alturaCelula);
        if ((bordas & 8) != 0) g2.fillRect(larguraCelula - tracado, 0, tracado, alturaCelula);
    }

    // A estrela pulsa entre dois tamanhos e continua visivel nos dois quadros.
    private void pintarPastilha(Graphics2D g2) {
        boolean especial = caracter != '.';
        int menor = Math.min(larguraCelula, alturaCelula);
        int diametro = switch (caracter) {
            case 'o' -> Math.max(8, menor * 2 / 3);
            case 'O' -> Math.max(6, menor / 2);
            default -> Math.max(4, menor / 3);
        };
        int x = (larguraCelula - diametro) / 2;
        int y = (alturaCelula - diametro) / 2;
        BufferedImage sprite = especial ? Sprites.PODER : Sprites.PASTILHA;
        if (sprite != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(sprite, x, y, diametro, diametro, null);
        } else {
            g2.setColor(especial ? COR_ESPECIAL : COR_PASTILHA);
            g2.fillOval(x, y, diametro, diametro);
        }
    }

    // PORTA DA CASA: uma linha branca fina no meio da celula
    private void pintarPorta(Graphics2D g2) {
        g2.setColor(Color.WHITE);

        int y = alturaCelula / 2;
        g2.fillRect(0, y - 1, larguraCelula, 2);
    }

    // Qualquer outro caracter: texto centralizado
    private void pintarTexto(Graphics2D g2) {
        g2.setFont(fonte);
        g2.setColor(COR_TEXTO);

        FontMetrics medidas = g2.getFontMetrics();

        int x = (larguraCelula - medidas.charWidth(caracter)) / 2;
        int y = (alturaCelula - medidas.getHeight()) / 2 + medidas.getAscent();

        g2.drawString(String.valueOf(caracter), x, y);
    }
}
