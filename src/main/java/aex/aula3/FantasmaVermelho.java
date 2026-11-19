/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

import java.awt.Point;

/**
 *
 * @author leobo
 *
 * O vermelho persegue o pacman direto: tenta andar na horizontal e, se nao
 * der, na vertical.
 *
 * O problema era o cenario da casa dos fantasmas: com o pacman logo abaixo,
 * o passo vertical sempre acerta a parede, e o passo horizontal leva ele de
 * um lado para o outro dentro da casa (12,13 -> 13,13 -> 12,13...). Ele nunca
 * achava a saida que fica no topo (13,9).
 *
 * Solucao: quando ele fica travado, passa a "contornar" - anda pela saida
 * livre que ainda nao visitou - e continua contornando por alguns passos,
 * em vez de voltar a perseguir no meio do caminho.
 */
public class FantasmaVermelho extends Fantasma {

    // Para onde ele esta indo: 'w', 's', 'a' ou 'd'
    private char direcao = ' ';

    // A direcao que NAO deu certo. Evita ele voltar para a mesma parede
    // logo depois de contornar.
    private char bloqueada = ' ';

    // Passos restantes de contorno (0 = esta perseguindo normalmente)
    private int contornando = 0;

    // Quantos passos ele continua contornando depois de se perder.
    // Menos que 8 ele volta para dentro da casa antes de sair.
    private static final int PASSOS_CONTORNANDO = 20;

    // Quantas vezes ele ja passou em cada celula, desde que ficou travado.
    // Usado para nao repetir o mesmo caminho.
    private int[][] visitas;

    public FantasmaVermelho(int x, int y) {
        super(x, y, 'v');
        this.visitas = new int[1][1];
    }

    @Override
    public void voltarAoInicio() {
        super.voltarAoInicio();
        direcao = ' ';
        bloqueada = ' ';
        contornando = 0;
    }

    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        // A memoria de visitas acompanha o tamanho do mapa
        if (visitas.length != mapa.length || visitas[0].length != mapa[0].length) {
            visitas = new int[mapa.length][mapa[0].length];
        }

        // Assustado, ele foge em vez de perseguir
        if (assustado) {
            fugir(mapa, pacmanX, pacmanY);
            return;
        }

        // 1. Continuando um contorno: segue a saida ate sair do aperto
        if (contornando > 0) {
            contornando--;
            contornar(mapa);
            return;
        }

        // 2. Perseguicao
        if (perseguir(mapa, pacmanX, pacmanY)) {
            return;
        }

        // Ao encontrar uma parede, escolhe o contorno já neste passo.
        limparVisitas(mapa);
        contornar(mapa);
        contornando = PASSOS_CONTORNANDO;
    }

    // Tenta se aproximar do pacman. Devolve true se conseguiu andar.
    private boolean perseguir(char[][] mapa, int pacmanX, int pacmanY) {
        // Horizontal
        if (x != pacmanX) {
            char lado = x < pacmanX ? 'd' : 'a';
            if (pacmanY == y && Labirinto.temTunel(mapa[y]) && Math.abs(x - pacmanX) > mapa[y].length / 2) {
                lado = oposta(lado);
            }
            Point destino = Labirinto.destino(mapa, x, y, lado);

            if (lado != bloqueada && destino != null) {
                direcao = lado;
                moverPara(destino, lado);
                bloqueada = ' ';
                return true;
            }
        }

        // Vertical
        if (y != pacmanY) {
            char lado = y < pacmanY ? 's' : 'w';
            Point destino = Labirinto.destino(mapa, x, y, lado);

            if (lado != bloqueada && destino != null) {
                direcao = lado;
                moverPara(destino, lado);
                bloqueada = ' ';
                return true;
            }
        }

        return false;
    }

    // Anda para a saida livre menos visitada, sem voltar para a direcao
    // que falhou. Assim ele nao fica alternando entre duas celulas.
    private boolean contornar(char[][] mapa) {
        char[] opcoes = {'w', 's', 'a', 'd'};
        char volta = oposta(direcao);

        char melhor = ' ';
        int menosVisitas = Integer.MAX_VALUE;

        for (int i = 0; i < opcoes.length; ++i) {
            char opcao = opcoes[i];

            if (opcao == volta || opcao == bloqueada) {
                continue;
            }

            Point destino = Labirinto.destino(mapa, x, y, opcao);
            if (destino == null) {
                continue;
            }

            int vistas = visitas[destino.y][destino.x];

            if (vistas < menosVisitas) {
                menosVisitas = vistas;
                melhor = opcao;
            }
        }

        // So sobrou a direcao de volta: aceita ela
        if (melhor == ' ') {
            for (int i = 0; i < opcoes.length; ++i) {
                if (Labirinto.destino(mapa, x, y, opcoes[i]) != null) {
                    melhor = opcoes[i];
                    break;
                }
            }
        }

        if (melhor == ' ') {
            contornando = 0;
            return false;
        }

        moverPara(Labirinto.destino(mapa, x, y, melhor), melhor);
        direcao = melhor;
        bloqueada = ' ';

        // Registra a passagem, para nao repetir o caminho
        visitas[y][x]++;

        return true;
    }

    private void limparVisitas(char[][] mapa) {
        for (int y = 0; y < visitas.length; ++y) {
            for (int x = 0; x < visitas[y].length; ++x) {
                visitas[y][x] = 0;
            }
        }

        visitas[this.y][this.x] = 1;
        contornando = 0;
        bloqueada = ' ';
    }

    private static char oposta(char d) {
        if (d == 'd') {
            return 'a';
        }
        if (d == 'a') {
            return 'd';
        }
        if (d == 's') {
            return 'w';
        }
        return 's';
    }

}
