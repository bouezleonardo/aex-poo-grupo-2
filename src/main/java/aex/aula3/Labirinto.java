package aex.aula3;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Centraliza as regras de passagem entre casas, inclusive a travessia do túnel.
 * Para planejar uma rota, calcula as distâncias a partir do alvo por busca em largura:
 * cada corredor acessível recebe o número de passos necessários para chegar lá.
 */
final class Labirinto {
    static final char[] DIRECOES = {'w', 'a', 's', 'd'};

    private Labirinto() {}

    // Uma passagem lateral liga as duas pontas apenas quando ambas estao abertas.
    static boolean temTunel(char[] linha) {
        return linha.length > 1 && linha[0] != '#' && linha[linha.length - 1] != '#';
    }

    // Destino de um unico passo. Uma parede ou uma borda fechada bloqueia o passo.
    static Point destino(char[][] mapa, int x, int y, char direcao) {
        switch (direcao) {
            case 'a' -> x = x == 0 && temTunel(mapa[y]) ? mapa[y].length - 1 : x - 1;
            case 'd' -> x = x == mapa[y].length - 1 && temTunel(mapa[y]) ? 0 : x + 1;
            case 'w' -> y--;
            case 's' -> y++;
            default -> { return null; }
        }
        if (y < 0 || y >= mapa.length || x < 0 || x >= mapa[y].length || mapa[y][x] == '#') {
            return null;
        }
        return new Point(x, y);
    }

    // Busca em largura: quantos passos separam cada corredor do alvo, incluindo o tunel.
    static int[][] distanciasAte(char[][] mapa, int alvoX, int alvoY) {
        int[][] distancias = new int[mapa.length][];
        for (int y = 0; y < mapa.length; y++) {
            distancias[y] = new int[mapa[y].length];
            Arrays.fill(distancias[y], -1);
        }
        ArrayDeque<Point> fila = new ArrayDeque<>();
        fila.add(new Point(alvoX, alvoY));
        distancias[alvoY][alvoX] = 0;
        while (!fila.isEmpty()) {
            Point atual = fila.remove();
            for (char direcao : DIRECOES) {
                Point proximo = destino(mapa, atual.x, atual.y, direcao);
                if (proximo != null && distancias[proximo.y][proximo.x] == -1) {
                    distancias[proximo.y][proximo.x] = distancias[atual.y][atual.x] + 1;
                    fila.add(proximo);
                }
            }
        }
        return distancias;
    }
}
