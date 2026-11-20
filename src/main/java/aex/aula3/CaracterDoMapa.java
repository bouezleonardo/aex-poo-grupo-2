package aex.aula3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

public class CaracterDoMapa extends JComponent {

    public static final Color COR_TEXTO = Color.WHITE;
    public static final Color COR_PAREDE = new Color(0x4488FF);

    private char caracter;
    private final Font fonte;
    private final int larguraCelula;
    private final int alturaCelula;
    private boolean parede;

    public CaracterDoMapa(char caracter, Font fonte,
            int larguraCelula, int alturaCelula) {

        this.caracter = caracter;
        this.fonte = fonte;
        this.larguraCelula = larguraCelula;
        this.alturaCelula = alturaCelula;
        this.parede = false;

        setPreferredSize(new Dimension(larguraCelula, alturaCelula));
        setMinimumSize(new Dimension(larguraCelula, alturaCelula));
    }

    public void setTexto(char caracter) {

        if (this.caracter != caracter) {
            this.caracter = caracter;
            repaint();
        }
    }

    public char getTexto() {
        return caracter;
    }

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

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (parede) {

            pintarParede(g2);

        } else if (caracter == 'c') {

            pintarPacman(g2);

        } else if (caracter == 'a' || caracter == 'v'
                || caracter == 'x') {

            pintarFantasma(g2);

        } else {

            pintarTexto(g2);
        }

        g2.dispose();
    }

    // DESENHO DO PAC-MAN
    private void pintarPacman(Graphics2D g2) {

        int margem = 2;

        int tamanho = Math.min(larguraCelula, alturaCelula)
                - margem * 2;

        int x = (larguraCelula - tamanho) / 2;
        int y = (alturaCelula - tamanho) / 2;

        g2.setColor(Color.YELLOW);

        if (!Aula3Application.bocaPacmanAberta) {

            g2.fillOval(x, y, tamanho, tamanho);

        } else {

            int angulo = 180;

            switch (Aula3Application.direcaoPacman) {

                case 'd':
                    angulo = 0;
                    break;

                case 'w':
                    angulo = 90;
                    break;

                case 'a':
                    angulo = 180;
                    break;

                case 's':
                    angulo = 270;
                    break;
            }

            g2.fillArc(x, y, tamanho, tamanho,
                    angulo + 28, 304);
        }

        pintarOlho(g2, x, y, tamanho);
    }

    private void pintarOlho(Graphics2D g2,
            int x, int y, int tamanho) {

        int olhoX;
        int olhoY;

        switch (Aula3Application.direcaoPacman) {

            case 'd':
                olhoX = x + tamanho * 5 / 7;
                olhoY = y + tamanho / 5;
                break;

            case 'a':
                olhoX = x + tamanho / 7;
                olhoY = y + tamanho / 5;
                break;

            case 'w':
                olhoX = x + tamanho * 5 / 7;
                olhoY = y + tamanho / 7;
                break;

            case 's':
                olhoX = x + tamanho * 5 / 7;
                olhoY = y + tamanho * 5 / 7;
                break;

            default:
                olhoX = x + tamanho / 7;
                olhoY = y + tamanho / 5;
                break;
        }

        int tamanhoOlho = Math.max(2, tamanho / 9);

        g2.setColor(Color.BLACK);

        g2.fillOval(olhoX, olhoY,
                tamanhoOlho, tamanhoOlho);
    }

    // DESENHO DOS FANTASMAS
    private void pintarFantasma(Graphics2D g2) {

        int tamanho = Math.min(larguraCelula, alturaCelula) - 3;

        int x = (larguraCelula - tamanho) / 2;
        int y = (alturaCelula - tamanho) / 2;

        boolean assustado = caracter == 'x';

        Color cor;

        if (assustado) {

            cor = new Color(70, 160, 255);

        } else if (caracter == 'a') {

            cor = new Color(30, 52, 255);

        } else {

            cor = new Color(255, 40, 40);
        }

        // Alterna as perninhas para dar movimento.
        boolean passo = Aula3Application.animacaoFantasma;

        Path2D corpo = new Path2D.Double();

        corpo.moveTo(x, y + tamanho * 0.95);

        corpo.lineTo(x, y + tamanho * 0.43);

        corpo.curveTo(
                x, y + tamanho * 0.18,
                x + tamanho * 0.20, y,
                x + tamanho * 0.50, y
        );

        corpo.curveTo(
                x + tamanho * 0.80, y,
                x + tamanho, y + tamanho * 0.18,
                x + tamanho, y + tamanho * 0.43
        );

        corpo.lineTo(x + tamanho, y + tamanho * 0.95);

        double alturaPe = passo ? 1.04 : 0.88;

        for (int i = 0; i < 3; i++) {

            double direita = x + tamanho - i * tamanho / 3.0;
            double esquerda = x + tamanho - (i + 1) * tamanho / 3.0;
            double meio = (direita + esquerda) / 2.0;

            corpo.quadTo(
                    meio, y + tamanho * alturaPe,
                    esquerda, y + tamanho * 0.95
            );
        }

        corpo.closePath();

        g2.setColor(cor);
        g2.fill(corpo);

        // OLHOS
        int olhoTamanho = Math.max(3, tamanho / 4);
        int pupilaTamanho = Math.max(2, tamanho / 9);

        int olhoY = y + tamanho / 3;

        g2.setColor(Color.WHITE);

        g2.fillOval(x + tamanho / 5, olhoY,
                olhoTamanho, olhoTamanho);

        g2.fillOval(x + tamanho * 3 / 5, olhoY,
                olhoTamanho, olhoTamanho);

        // PUPILAS
        g2.setColor(new Color(20, 50, 150));

        g2.fillOval(x + tamanho / 5 + olhoTamanho / 2,
                olhoY + olhoTamanho / 3,
                pupilaTamanho, pupilaTamanho);

        g2.fillOval(x + tamanho * 3 / 5 + olhoTamanho / 2,
                olhoY + olhoTamanho / 3,
                pupilaTamanho, pupilaTamanho);

        // BOCA DO FANTASMA ASSUSTADO
        if (assustado) {

            g2.setColor(Color.WHITE);

            int bocaY = y + tamanho * 3 / 4;

            for (int i = 0; i < 3; i++) {

                int bocaX = x + tamanho / 4 + i * tamanho / 6;

                g2.fillOval(bocaX, bocaY,
                        Math.max(2, tamanho / 10),
                        Math.max(2, tamanho / 10));
            }
        }
    }

    // DESENHO DAS PAREDES
    private void pintarParede(Graphics2D g2) {

        double espaco = Aula3Application.ESPACO_ENTRE_BLOCOS;

        int sobraX = (int) Math.round(larguraCelula * espaco);
        int sobraY = (int) Math.round(alturaCelula * espaco);

        g2.setColor(COR_PAREDE);

        g2.fillRect(sobraX, sobraY,
                Math.max(1, larguraCelula - sobraX * 2),
                Math.max(1, alturaCelula - sobraY * 2));
    }

    // DESENHO DOS OUTROS CARACTERES
    private void pintarTexto(Graphics2D g2) {

        g2.setFont(fonte);
        g2.setColor(COR_TEXTO);

        FontMetrics medidas = g2.getFontMetrics();

        int x = (larguraCelula - medidas.charWidth(caracter)) / 2;

        int y = (alturaCelula - medidas.getHeight()) / 2
                + medidas.getAscent();

        g2.drawString(String.valueOf(caracter), x, y);
    }
}