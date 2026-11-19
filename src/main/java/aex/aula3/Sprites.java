package aex.aula3;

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
 * O pacman da imagem olha para a direita; os fantasmas olham para a
 * esquerda. A rotacao acerta isso para cada direcao ('w', 's', 'a', 'd').
 */
public class Sprites {

    public static final BufferedImage PACMAN = carregar("pacman.png");
    public static final BufferedImage VERMELHO = carregar("vermelho.png");
    public static final BufferedImage AZUL = carregar("azul.png");
    public static final BufferedImage ROSA = carregar("rosa.png");
    public static final BufferedImage ASSUSTADO = carregar("assustado.png");

    // Pacman ja girado para cada direcao (calculado uma vez so)
    private static BufferedImage pacmanCima;
    private static BufferedImage pacmanBaixo;
    private static BufferedImage pacmanEsquerda;

    // Fantasmas espelhados (original olha para a esquerda)
    private static BufferedImage vermelhoDir;
    private static BufferedImage azulDir;
    private static BufferedImage rosaDir;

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

    // PACMAN conforme a direcao ('d' e o original, boca para a direita)
    public static BufferedImage pacman(char direcao) {
        if (PACMAN == null) {
            return null;
        }

        if (direcao == 'a') {
            if (pacmanEsquerda == null) {
                pacmanEsquerda = girar(PACMAN, 180);
            }
            return pacmanEsquerda;
        }

        if (direcao == 'w') {
            if (pacmanCima == null) {
                pacmanCima = girar(PACMAN, 270);
            }
            return pacmanCima;
        }

        if (direcao == 's') {
            if (pacmanBaixo == null) {
                pacmanBaixo = girar(PACMAN, 90);
            }
            return pacmanBaixo;
        }

        return PACMAN;
    }

    // FANTASMA conforme o tipo ('v', 'a', 'r', 'x') e a direcao.
    // O corpo e igual para todo lado; so os olhos mudam de lado.
    // Como a imagem olha para a esquerda, espelha quando vai para a direita.
    public static BufferedImage fantasma(char tipo, char direcao) {
        BufferedImage original;
        boolean paraDireita = (direcao == 'd');

        if (tipo == 'v') {
            original = VERMELHO;

            if (paraDireita && original != null && vermelhoDir == null) {
                vermelhoDir = espelhar(original);
            }
            return paraDireita ? vermelhoDir : original;
        }

        if (tipo == 'a') {
            original = AZUL;

            if (paraDireita && original != null && azulDir == null) {
                azulDir = espelhar(original);
            }
            return paraDireita ? azulDir : original;
        }

        if (tipo == 'r') {
            original = ROSA;

            if (paraDireita && original != null && rosaDir == null) {
                rosaDir = espelhar(original);
            }
            return paraDireita ? rosaDir : original;
        }

        // 'x' = assustado, nao gira
        return ASSUSTADO;
    }

    // Gira a imagem em graus (90, 180 ou 270)
    private static BufferedImage girar(BufferedImage original, int graus) {
        double radianos = Math.toRadians(graus);
        double seno = Math.abs(Math.sin(radianos));
        double cosseno = Math.abs(Math.cos(radianos));

        int novaLargura = (int) Math.round(original.getWidth() * cosseno + original.getHeight() * seno);
        int novaAltura = (int) Math.round(original.getWidth() * seno + original.getHeight() * cosseno);

        BufferedImage saida = new BufferedImage(novaLargura, novaAltura, BufferedImage.TYPE_INT_ARGB);
        AffineTransform giro = new AffineTransform();

        giro.translate(novaLargura / 2.0, novaAltura / 2.0);
        giro.rotate(radianos);
        giro.translate(-original.getWidth() / 2.0, -original.getHeight() / 2.0);

        AffineTransformOp operacao = new AffineTransformOp(giro, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        operacao.filter(original, saida);

        return saida;
    }

    // Espelha na horizontal (esquerda vira direita)
    private static BufferedImage espelhar(BufferedImage original) {
        AffineTransform espelho = AffineTransform.getScaleInstance(-1, 1);
        espelho.translate(-original.getWidth(), 0);

        AffineTransformOp operacao = new AffineTransformOp(espelho, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);

        return operacao.filter(original, null);
    }
}
