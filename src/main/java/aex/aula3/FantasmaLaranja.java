package aex.aula3;

import java.awt.Point;

/** Clyde persegue de longe e recua para o canto inferior esquerdo quando chega perto. */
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
