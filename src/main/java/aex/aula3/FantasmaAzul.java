package aex.aula3;

import java.awt.Point;

/**
 * Guarda a direção bloqueada e conta as visitas às células. Quando fica preso,
 * usa essa memória para experimentar outras saídas antes de retomar a perseguição.
 * Até fantasma precisa lembrar que já tentou aquela porta.
 */
public class FantasmaAzul extends Fantasma {

    // Para onde ele esta indo: 'w', 's', 'a' ou 'd'
    private char direcao = 'd';
    
    // Onde ele tentou ir e nao conseguiu. serve para nao ficar alternando
    // entre duas direcoes dentro da casa dos fantasmas.
    private char direcaoBloqueada = ' ';
    
    // Celulas seguidas sem conseguir andar
    private int travado = 0;
    
    // Passos restantes de "saida de aperto" (0 = perseguindo normalmente)
    private int fugindoDoAperto = 0;
    
    // Quantas vezes ja passou em cada celula durante a saida de aperto.
    // Sem isso ele dava a volta dentro da casa dos fantasmas e nunca
    // chegava na saida do topo (13,9).
    private int[][] visitas;
    
    // Corredores seguidos fora da casa/corredores pequenos
    private static final int PASSOS_SAINDO = 24;
    
    // true enquanto ele esta tentando achar a saida da casa dos fantasmas
    private boolean procuraSaida = false;

    public FantasmaAzul(int x, int y) {
        super(x, y, 'a');
        this.visitas = new int[1][1];
    }

    @Override
    public void voltarAoInicio() {
        super.voltarAoInicio();
        esquecerCaminho();
        direcao = 'd';
        direcaoBloqueada = ' ';
        procuraSaida = false;
    }

    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        if (visitas.length != mapa.length || visitas[0].length != mapa[0].length) {
            visitas = new int[mapa.length][mapa[0].length];
        }
        
        // Assustado, ele foge em vez de perseguir
        if (assustado) {
            fugir(mapa, pacmanX, pacmanY);
            return;
        }
        
        // Saindo de um aperto: segue para a saida, ignorando a perseguicao
        if (fugindoDoAperto > 0) {
            fugindoDoAperto--;
            sairDoAperto(mapa, pacmanX, pacmanY);
            return;
        }
        
        // Sai da casa dos fantasmas primeiro.
        // Enquanto ele estiver no bloco 11..13 x 11..13 (o lugar fechado
        // onde ele nasce), vai procurando a celula livre menos visitada.
        // Sem isso ele andava em circulo dentro da casa para sempre.
        if (procuraSaida || (x >= 11 && x <= 13 && y >= 11 && y <= 13)) {
            procuraSaida = true;
            
            if (sairDoAperto(mapa, pacmanX, pacmanY)) {
                if (!(x >= 11 && x <= 13 && y >= 11 && y <= 13)) {
                    procuraSaida = false;
                }
                return;
            }
        }
        
        // Segue em frente enquanto o corredor permite
        marcarVisita();
        
        Point frente = Labirinto.destino(mapa, x, y, direcao);
        
        if (frente != null) {
            moverPara(frente, direcao);
            travado = 0;
            return;
        }
        
        // Guarda que a direcao atual nao serve mais
        direcaoBloqueada = direcao;

        // Bateu na parede: escolhe uma nova direcao, sem voltar pelo mesmo caminho
        if (escolherDirecao(mapa, pacmanX, pacmanY)) {
            moverPara(Labirinto.destino(mapa, x, y, direcao), direcao);
            travado = 0;
        } else {
            travado++;
        }
        
        // Ficou muito tempo parado: comeca a sair do aperto de verdade
        if (travado > 2) {
            for (int y = 0; y < visitas.length; ++y) {
                for (int x = 0; x < visitas[y].length; ++x) {
                    visitas[y][x] = 0;
                }
            }
            
            visitas[this.y][this.x] = 1;
            fugindoDoAperto = PASSOS_SAINDO;
            travado = 0;
            
            sairDoAperto(mapa, pacmanX, pacmanY);
        }
    }
    
    // Anda para a celula livre menos visitada: sai do lugar fechado
    // (casa dos fantasmas) sem dar voltas no mesmo caminho.
    private boolean sairDoAperto(char[][] mapa, int pacmanX, int pacmanY) {
        char[] opcoes = {'w', 's', 'a', 'd'};
        char volta = direcao == ' ' ? ' ' : oposta(direcao);
        
        char melhor = ' ';
        int menosVisitas = Integer.MAX_VALUE;
        
        for (int i = 0; i < opcoes.length; ++i) {
            char opcao = opcoes[i];
            
            if (opcao == volta || opcao == direcaoBloqueada) {
                continue;
            }
            
            Point destino = Labirinto.destino(mapa, x, y, opcao);
            if (destino == null) {
                continue;
            }
            
            if (visitas[destino.y][destino.x] < menosVisitas) {
                menosVisitas = visitas[destino.y][destino.x];
                melhor = opcao;
            }
        }
        
        if (melhor == ' ') {
            // So sobrou a volta: aceita
            for (int i = 0; i < opcoes.length; ++i) {
                if (Labirinto.destino(mapa, x, y, opcoes[i]) != null) {
                    melhor = opcoes[i];
                    break;
                }
            }
        }
        
        if (melhor == ' ') {
            fugindoDoAperto = 0;
            return false;
        }
        
        direcao = melhor;
        moverPara(Labirinto.destino(mapa, x, y, melhor), melhor);
        direcaoBloqueada = ' ';
        travado = 0;
        visitas[y][x]++;
        
        return true;
    }
    
    // Tenta as direcoes livres, preferindo a que chega mais perto do pacman
    private boolean escolherDirecao(char[][] mapa, int pacmanX, int pacmanY) {
        char[] opcoes = {'d', 'a', 's', 'w'};
        char oposta = oposta(direcao);

        char melhor = ' ';
        int melhorDistancia = Integer.MAX_VALUE;

        for (int i = 0; i < opcoes.length; ++i) {
            char opcao = opcoes[i];

            if (opcao == oposta || opcao == direcaoBloqueada) {
                continue;
            }

            Point destino = Labirinto.destino(mapa, x, y, opcao);
            if (destino == null) {
                continue;
            }

            int distancia = Math.abs(destino.x - pacmanX) + Math.abs(destino.y - pacmanY);

            if (distancia < melhorDistancia) {
                melhorDistancia = distancia;
                melhor = opcao;
            }
        }

        // Beco sem saida: volta mesmo pelo caminho de onde veio
        if (melhor == ' ') {
            if (Labirinto.destino(mapa, x, y, oposta) != null) {
                melhor = oposta;
            }
        }

        if (melhor == ' ') {
            return false;
        }

        this.direcao = melhor;
        ultimaDirecao = melhor;
        return true;
    }

    // Anota que ele esta nesta celula
    private void marcarVisita() {
        visitas[this.y][this.x]++;
    }
    
    // Zera a memoria de caminho (chamado quando ele volta para casa)
    public void esquecerCaminho() {
        for (int y = 0; y < visitas.length; ++y) {
            for (int x = 0; x < visitas[y].length; ++x) {
                visitas[y][x] = 0;
            }
        }
        
        fugindoDoAperto = 0;
        travado = 0;
    }
    
    private static char oposta(char direcao) {
        if (direcao == 'd') {
            return 'a';
        }
        if (direcao == 'a') {
            return 'd';
        }
        if (direcao == 's') {
            return 'w';
        }
        return 's';
    }

}
