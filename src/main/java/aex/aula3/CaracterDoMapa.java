package aex.aula3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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

        } else {
            pintarTexto(g2);
        }

        g2.dispose();
    }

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

            case 'd': // DIREITA
                olhoX = x + tamanho * 5 / 7;
                olhoY = y + tamanho / 5;
                break;

            case 'a': // ESQUERDA
                olhoX = x + tamanho / 7;
                olhoY = y + tamanho / 5;
                break;

            case 'w': // CIMA
                olhoX = x + tamanho * 5 / 7;
                olhoY = y + tamanho / 7;
                break;

            case 's': // BAIXO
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

    private void pintarParede(Graphics2D g2) {

        double espaco = Aula3Application.ESPACO_ENTRE_BLOCOS;

        int sobraX = (int) Math.round(larguraCelula * espaco);
        int sobraY = (int) Math.round(alturaCelula * espaco);

        g2.setColor(COR_PAREDE);

        g2.fillRect(sobraX, sobraY,
                Math.max(1, larguraCelula - sobraX * 2),
                Math.max(1, alturaCelula - sobraY * 2));
    }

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