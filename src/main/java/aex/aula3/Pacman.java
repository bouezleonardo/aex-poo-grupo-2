package aex.aula3;

import java.awt.Point;

/**
 * Guarda a posição, a direção atual e a próxima curva pedida pelo jogador.
 * Se você apertar para cima um pouco antes da esquina, o pedido fica guardado:
 * o Pac-Man segue em frente e vira na primeira casa que permite a curva.
 * @author leobo
 */
public class Pacman {
    final PassoNaGrade passo = new PassoNaGrade();
    // LOCALIZACAO NA TELA:
    private int x = 0; // HORIZONTAL DO PACMAN
    private int y = 0; // ALTURA DO PACMAN

    // DIRECAO ATUAL (pode ser 'w', 's', 'a' ou 'd')
    private char direcao = 'a';
    private char direcaoPedida = ' ';

    // CONSTRUTOR:
    public Pacman(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Define a direção atual e descarta a curva pendente, inclusive no renascimento.
    public void setDirecao(char direcao) {
        if (direcao == 'w' || direcao == 's' || direcao == 'a' || direcao == 'd') {
            this.direcao = direcao;
            direcaoPedida = ' ';
        }
    }

    public char getDirecao() {
        return direcao;
    }

    void pedirDirecao(char pedido) {
        if (pedido != ' ') direcaoPedida = pedido;
    }

    Point proximoDestino(char[][] mapa) {
        Point curva = Labirinto.destino(mapa, x, y, direcaoPedida);
        if (curva != null) {
            setDirecao(direcaoPedida);
            return curva;
        }
        return Labirinto.destino(mapa, x, y, direcao);
    }

    // COLOCA O PACMAN DIRETO NA POSICAO PEDIDA
    // (usado para atravessar o tunel de um lado para o outro)
    public void setPosicao(int x, int y) {
        passo.concluir();
        this.x = x;
        this.y = y;
    }

    // ANDAR PARA CIMA:
    public void andarCima() {
        y-=1;
    }

    // ANDAR PARA BAIXO:
    public void andarBaixo() {
        y+=1;
    }

    // ANDAR PARA ESQUERDA:
    public void andarEsquerda() {
        x-=1;
    }

    // ANDAR PARA DIREITA:
    public void andarDireita() {
        x+=1;
    }

    public int getY(){
        return y;
    }

    public int getX(){
        return x;
    }
}
