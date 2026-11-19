/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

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

    // Celulas seguidas sem conseguir andar
    private int travado = 0;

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

        // 3. Nao conseguiu andar: esta preso. Espera um passo para nao
        //    gastar a chance de contornar no mesmo lugar.
        travado++;

        if (travado < 2) {
            return;
        }

        // Zera a memoria e comeca a contornar
        limparVisitas(mapa);
        contornar(mapa);
        contornando = PASSOS_CONTORNANDO;
    }

    // Tenta se aproximar do pacman. Devolve true se conseguiu andar.
    private boolean perseguir(char[][] mapa, int pacmanX, int pacmanY) {
        // Horizontal
        if (x != pacmanX) {
            char lado = x < pacmanX ? 'd' : 'a';
            int novoX = x + deltaX(lado);

            if (lado != bloqueada && podeAndar(mapa, novoX, y)) {
                direcao = lado;
                ultimaDirecao = lado;
                x = novoX;
                travado = 0;
                bloqueada = ' ';
                return true;
            }
        }

        // Vertical
        if (y != pacmanY) {
            char lado = y < pacmanY ? 's' : 'w';
            int novoY = y + deltaY(lado);

            if (lado != bloqueada && podeAndar(mapa, x, novoY)) {
                direcao = lado;
                ultimaDirecao = lado;
                y = novoY;
                travado = 0;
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

            int nx = x + deltaX(opcao);
            int ny = y + deltaY(opcao);

            if (!podeAndar(mapa, nx, ny)) {
                continue;
            }

            int vistas = visitas[ny][nx];

            if (vistas < menosVisitas) {
                menosVisitas = vistas;
                melhor = opcao;
            }
        }

        // So sobrou a direcao de volta: aceita ela
        if (melhor == ' ') {
            for (int i = 0; i < opcoes.length; ++i) {
                if (podeAndar(mapa, x + deltaX(opcoes[i]), y + deltaY(opcoes[i]))) {
                    melhor = opcoes[i];
                    break;
                }
            }
        }

        if (melhor == ' ') {
            contornando = 0;
            return false;
        }

        x += deltaX(melhor);
        y += deltaY(melhor);
        direcao = melhor;
        ultimaDirecao = melhor;
        travado = 0;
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

    // Anda na direcao que deixa ele mais longe do pacman (quando assustado)
    private void fugir(char[][] mapa, int pacmanX, int pacmanY) {
        char[] opcoes = {'w', 's', 'a', 'd'};

        char melhor = ' ';
        int melhorDistancia = -1;

        for (int i = 0; i < opcoes.length; ++i) {
            int nx = x + deltaX(opcoes[i]);
            int ny = y + deltaY(opcoes[i]);

            if (!podeAndar(mapa, nx, ny)) {
                continue;
            }

            int distancia = Math.abs(nx - pacmanX) + Math.abs(ny - pacmanY);

            if (distancia > melhorDistancia) {
                melhorDistancia = distancia;
                melhor = opcoes[i];
            }
        }

        x += deltaX(melhor);
        y += deltaY(melhor);
        direcao = melhor;
        ultimaDirecao = melhor;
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

    private static int deltaX(char direcao) {
        if (direcao == 'a') {
            return -1;
        }
        if (direcao == 'd') {
            return 1;
        }
        return 0;
    }

    private static int deltaY(char direcao) {
        if (direcao == 'w') {
            return -1;
        }
        if (direcao == 's') {
            return 1;
        }
        return 0;
    }
}
