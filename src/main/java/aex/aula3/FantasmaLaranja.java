package aex.aula3;

import java.awt.Point;

/**
 * Muda de alvo conforme a distância pelos corredores. A menos de oito casas
 * do Pac-Man, procura um canto acessível à esquerda, na parte inferior do mapa.
 * Quando está assustado, usa as distâncias ao jogador para se afastar.
 */
public class FantasmaLaranja extends Fantasma {
    private static final int DISTANCIA_DE_RECUO = 8;

    public FantasmaLaranja(int x, int y) {
        super(x, y, 'l');
    }

    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        int[][] distancias = Labirinto.distanciasAte(mapa, pacmanX, pacmanY);
        if (!assustado && distancias[y][x] < DISTANCIA_DE_RECUO) {
            Point canto = cantoInferiorEsquerdo(distancias);
            distancias = Labirinto.distanciasAte(mapa, canto.x, canto.y);
        }
        andarPelasDistancias(mapa, distancias, assustado);
    }

    private Point cantoInferiorEsquerdo(int[][] distancias) {
        for (int linha = distancias.length - 1; linha >= 0; linha--) {
            for (int coluna = 0; coluna < distancias[linha].length; coluna++) {
                if (distancias[linha][coluna] >= 0) return new Point(coluna, linha);
            }
        }
        return new Point(x, y);
    }
}
