package aex.aula3;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Carrega as imagens dos personagens (pacman e fantasmas) e gira
 * conforme a direcao em que cada um esta andando.
 *
 * As imagens estao em src/main/resources/sprites/. Se alguma nao for
 * encontrada, devolve null e o CaracterDoMapa desenha o vetor de antes.
 *
 * O Pac-Man e os fantasmas vermelho, azul e rosa olham para a direita
 * nos PNGs originais. O laranja olha para a esquerda.
 */
public class Sprites {

    private static final BufferedImage[][] MORDIDA = criarMordida();
    public static final BufferedImage PACMAN = MORDIDA[0][6];



    public static final BufferedImage LARANJA = carregarFantasmaBase();
    public static final BufferedImage VERMELHO = fantasmaColorido(0xff2222);
    public static final BufferedImage AZUL = fantasmaColorido(0x32caff);
    public static final BufferedImage ROSA = fantasmaColorido(0xff95ca);
    static final int INTERVALO_MORDIDA_MS = 20;
    public static final BufferedImage ASSUSTADO = carregar("assustado.png");
    private static final BufferedImage ASSUSTADO_BRANCO = criarAvisoDePoder();
    public static final BufferedImage PASTILHA = carregar("pastilha.png");
    public static final BufferedImage PODER = carregar("poder.png");

    private static final BufferedImage VERMELHO_ESQUERDA = espelhar(VERMELHO);
    private static final BufferedImage AZUL_ESQUERDA = espelhar(AZUL);
    private static final BufferedImage ROSA_ESQUERDA = espelhar(ROSA);
    private static final BufferedImage LARANJA_DIREITA = espelhar(LARANJA);

    private static BufferedImage carregar(String nome) {
        try {
            InputStream entrada = Sprites.class.getResourceAsStream("/sprites/" + nome);

            if (entrada == null) {
                System.err.println("[sprites] nao achei /sprites/" + nome);
                return null;
            }

            BufferedImage imagem = ImageIO.read(entrada);
            entrada.close();
            return imagem;
        } catch (Exception ex) {
            System.err.println("[sprites] erro lendo " + nome + ": " + ex);
            return null;
        }
    }

    private static BufferedImage carregarFantasmaBase() {
        BufferedImage imagem = carregar("laranja.png");
        if (imagem == null) return null;
        // Os quatro fantasmas usam esta arte de 24 x 24, com um corpo de 14 x 14.
        // Duas linhas transparentes em cada borda dão folga dentro do corredor.
        return imagem.getSubimage(3, 3, 18, 18);
    }

    // Cada linha guarda uma direcao. A sequencia fecha, abre e fecha a boca.
    private static BufferedImage[][] criarMordida() {
        int[] aberturas = {0, 8, 22, 40, 58, 72, 80, 72, 58, 40, 22, 8};
        BufferedImage[][] quadros = new BufferedImage[4][aberturas.length];
        for (int lado = 0; lado < 4; lado++) {
            for (int i = 0; i < aberturas.length; i++) {
                BufferedImage imagem = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D g = imagem.createGraphics();
                g.setColor(new java.awt.Color(0xFFDC00));
                g.fillArc(2, 2, 28, 28, lado * 90 + aberturas[i] / 2, 360 - aberturas[i]);
                g.dispose();
                quadros[lado][i] = imagem;
            }
        }
        return quadros;
    }

    public static BufferedImage pacman(char direcao) {
        return pacman(direcao, System.nanoTime());
    }

    private static BufferedImage pacman(char direcao, long instante) {
        int lado = switch (direcao) {
            case 'w' -> 1;
            case 'a' -> 2;
            case 's' -> 3;
            default -> 0;
        };
        return MORDIDA[lado][Math.floorMod(instante / (INTERVALO_MORDIDA_MS * 1_000_000L), MORDIDA[lado].length)];
    }

    // Troca apenas a cor do corpo, preservando os olhos e a transparencia.
    private static BufferedImage fantasmaColorido(int cor) {
        if (LARANJA == null) return null;
        BufferedImage imagem = espelhar(LARANJA);
        for (int y = 0; y < imagem.getHeight(); y++) {
            for (int x = 0; x < imagem.getWidth(); x++) {
                int pixel = imagem.getRGB(x, y);
                int vermelho = (pixel >>> 16) & 255;
                int azul = pixel & 255;
                if ((pixel >>> 24) != 0 && vermelho - azul > 100) {
                    imagem.setRGB(x, y, (pixel & 0xff000000) | cor);
                }
            }
        }
        return imagem;
    }

    // FANTASMA conforme o tipo ('v', 'a', 'r', 'l', 'x') e a direcao.
    // O corpo e igual para todo lado; so os olhos mudam de lado.
    private static BufferedImage criarAvisoDePoder() {
        if (ASSUSTADO == null) return null;
        BufferedImage imagem = new BufferedImage(ASSUSTADO.getWidth(), ASSUSTADO.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < imagem.getHeight(); y++) {
            for (int x = 0; x < imagem.getWidth(); x++) {
                int pixel = ASSUSTADO.getRGB(x, y);
                int azul = pixel & 255, vermelho = (pixel >>> 16) & 255;
                int cor = azul > vermelho ? 0xFFF8EA : 0x842638;
                imagem.setRGB(x, y, (pixel & 0xFF000000) | cor);
            }
        }
        return imagem;
    }

    public static BufferedImage fantasma(char tipo, char direcao) {
        return switch (tipo) {
            case 'v' -> direcao == 'a' ? VERMELHO_ESQUERDA : VERMELHO;
            case 'a' -> direcao == 'a' ? AZUL_ESQUERDA : AZUL;
            case 'r' -> direcao == 'a' ? ROSA_ESQUERDA : ROSA;
            case 'l' -> direcao == 'd' ? LARANJA_DIREITA : LARANJA;
            case 'b' -> ASSUSTADO_BRANCO;
            default -> ASSUSTADO;
        };
    }

    static void desenharPersonagem(Graphics2D g2, char tipo, char direcao, int largura, int altura, long instante) {
        BufferedImage imagem = tipo == 'c' ? pacman(direcao, instante) : fantasma(tipo, direcao);
        if (pintarSprite(g2, imagem, largura, altura)) return;
        if (tipo == 'c') {
            pintarPacman(g2, largura, altura);
        } else {
            Color cor = switch (tipo) {
                case 'v' -> CaracterDoMapa.COR_VERMELHO;
                case 'a' -> CaracterDoMapa.COR_AZUL;
                case 'r' -> CaracterDoMapa.COR_ROSA;
                case 'l' -> CaracterDoMapa.COR_LARANJA;
                case 'b' -> Color.WHITE;
                default -> CaracterDoMapa.COR_ASSUSTADO;
            };
            pintarFantasma(g2, cor, largura, altura);
        }
    }

    // Sprite (imagem): desenha cobrindo a celula inteira, SEM distorcer.
    // Mantem a proporcao original e centraliza: se a imagem for mais larga
    // que a celula, sobra faixa em cima/embaixo (e vice-versa).
    private static boolean pintarSprite(Graphics2D g2, BufferedImage sprite, int larguraCelula, int alturaCelula) {
        if (sprite == null) {
            return false;
        }

        int imgLarg = sprite.getWidth();
        int imgAlt = sprite.getHeight();

        double escala = Math.min((double) larguraCelula / imgLarg,
                                (double) alturaCelula / imgAlt);

        int destLarg = Math.max(1, (int) Math.round(imgLarg * escala));
        int destAlt = Math.max(1, (int) Math.round(imgAlt * escala));

        int dx = (larguraCelula - destLarg) / 2;
        int dy = (alturaCelula - destAlt) / 2;

        g2.drawImage(sprite, dx, dy, destLarg, destAlt, null);
        return true;
    }

    // PACMAN: um circulo amarelo com a boca aberta
    private static void pintarPacman(Graphics2D g2, int larguraCelula, int alturaCelula) {
        int margem = Math.max(1, larguraCelula / 8);

        g2.setColor(CaracterDoMapa.COR_PACMAN);
        g2.fillOval(margem, margem, larguraCelula - margem * 2, alturaCelula - margem * 2);

        // Boca: um triangulo preto apontando para a direita
        g2.setColor(CaracterDoMapa.COR_FUNDO);

        int meioY = alturaCelula / 2;
        int pontaX = larguraCelula - margem;
        int meioX = larguraCelula / 2;

        g2.fillPolygon(
            new int[]{meioX, pontaX, meioX},
            new int[]{meioY - alturaCelula / 4, meioY, meioY + alturaCelula / 4},
            3);
    }

    // FANTASMA: corpo arredondado em cima, ondulado embaixo, com dois olhos
    private static void pintarFantasma(Graphics2D g2, Color cor, int larguraCelula, int alturaCelula) {
        int margem = Math.max(1, larguraCelula / 8);
        int larg = larguraCelula - margem * 2;
        int alt = alturaCelula - margem * 2;

        g2.setColor(cor);

        // Cabeca: metade de cima arredondada
        g2.fillArc(margem, margem, larg, alt, 0, 180);
        g2.fillRect(margem, margem + alt / 2, larg, alt / 2 + (alturaCelula - margem * 2 - alt));

        // Saia ondulada: 3 pontas embaixo
        int baseY = alturaCelula - margem;
        int onda = larg / 3;

        for (int i = 0; i < 3; ++i) {
            int x0 = margem + i * onda;
            g2.fillPolygon(
                new int[]{x0, x0 + onda / 2, x0 + onda},
                new int[]{baseY, baseY - alturaCelula / 6, baseY},
                3);
        }

        // Olhos: dois brancos com a pupila azul
        g2.setColor(Color.WHITE);

        int olhoLarg = Math.max(2, larg / 5);
        int olhoAlt = Math.max(2, alt / 4);
        int olhoY = margem + alt / 4;

        int olhoEsqX = margem + larg / 4 - olhoLarg / 2;
        int olhoDirX = margem + larg * 3 / 4 - olhoLarg / 2;

        g2.fillOval(olhoEsqX, olhoY, olhoLarg, olhoAlt);
        g2.fillOval(olhoDirX, olhoY, olhoLarg, olhoAlt);

        g2.setColor(new Color(0x2244AA));
        g2.fillOval(olhoEsqX + olhoLarg / 3, olhoY + olhoAlt / 3, olhoLarg / 3, olhoAlt / 3);
        g2.fillOval(olhoDirX + olhoLarg / 3, olhoY + olhoAlt / 3, olhoLarg / 3, olhoAlt / 3);
    }

    // Espelha na horizontal (esquerda vira direita)
    private static BufferedImage espelhar(BufferedImage original) {
        if (original == null) return null;
        AffineTransform espelho = AffineTransform.getScaleInstance(-1, 1);
        espelho.translate(-original.getWidth(), 0);

        AffineTransformOp operacao = new AffineTransformOp(espelho, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);

        return operacao.filter(original, null);
    }
}
