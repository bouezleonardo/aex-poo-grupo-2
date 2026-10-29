/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

/**
 *
 * @author leobo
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
        
        int frenteX = x + dx();
        int frenteY = y + dy();
        
        if (podeAndar(mapa, frenteX, frenteY)) {
            x = frenteX;
            y = frenteY;
            travado = 0;
            return;
        }
        
        // Guarda que a direcao atual nao serve mais
        direcaoBloqueada = direcao;

        // Bateu na parede: escolhe uma nova direcao, sem voltar pelo mesmo caminho
        if (escolherDirecao(mapa, pacmanX, pacmanY)) {
            x += dx();
            y += dy();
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
            
            int nx = x + deltaX(opcao);
            int ny = y + deltaY(opcao);
            
            if (!podeAndar(mapa, nx, ny)) {
                continue;
            }
            
            if (visitas[ny][nx] < menosVisitas) {
                menosVisitas = visitas[ny][nx];
                melhor = opcao;
            }
        }
        
        if (melhor == ' ') {
            // So sobrou a volta: aceita
            for (int i = 0; i < opcoes.length; ++i) {
                if (podeAndar(mapa, x + deltaX(opcoes[i]), y + deltaY(opcoes[i]))) {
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
        x += deltaX(melhor);
        y += deltaY(melhor);
        direcaoBloqueada = ' ';
        travado = 0;
        visitas[y][x]++;
        
        return true;
    }
    
    // Escolhe qualquer direcao livre, preferindo a que nao foi tentada ainda
    private void sairDeQualquerJeito(char[][] mapa, int pacmanX, int pacmanY) {
        char[] opcoes = {'w', 's', 'a', 'd'};
        
        for (int i = 0; i < opcoes.length; ++i) {
            char opcao = opcoes[i];
            
            if (opcao == direcaoBloqueada) {
                continue;
            }
            
            int nx = x + deltaX(opcao);
            int ny = y + deltaY(opcao);
            
            if (!podeAndar(mapa, nx, ny)) {
                continue;
            }
            
            direcao = opcao;
            x = nx;
            y = ny;
            direcaoBloqueada = ' ';
            travado = 0;
            return;
        }
        
        // Ultimo recurso: aceita ate a direcao bloqueada
        direcaoBloqueada = ' ';
        travado = 0;
    }

    private int dx() {
        if (direcao == 'a') {
            return -1;
        }
        if (direcao == 'd') {
            return 1;
        }
        return 0;
    }

    private int dy() {
        if (direcao == 'w') {
            return -1;
        }
        if (direcao == 's') {
            return 1;
        }
        return 0;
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

            int nx = x + deltaX(opcao);
            int ny = y + deltaY(opcao);

            if (!podeAndar(mapa, nx, ny)) {
                continue;
            }

            int distancia = Math.abs(nx - pacmanX) + Math.abs(ny - pacmanY);

            if (distancia < melhorDistancia) {
                melhorDistancia = distancia;
                melhor = opcao;
            }
        }

        // Beco sem saida: volta mesmo pelo caminho de onde veio
        if (melhor == ' ') {
            if (podeAndar(mapa, x + deltaX(oposta), y + deltaY(oposta))) {
                melhor = oposta;
            }
        }

        if (melhor == ' ') {
            return false;
        }

        this.direcao = melhor;
        return true;
    }

    // Anda na direcao que deixa ele mais longe do pacman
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
        
        if (melhor != ' ') {
            x += deltaX(melhor);
            y += deltaY(melhor);
        }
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
