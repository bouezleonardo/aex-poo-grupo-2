package aex.aula3;

/**
 *
 * @author leobo
 */
public class Pacman {
    final PassoNaGrade passo = new PassoNaGrade();
    // LOCALIZACAO NA TELA:
    private int x = 0; // HORIZONTAL DO PACMAN
    private int y = 0; // ALTURA DO PACMAN

    // DIRECAO ATUAL (pode ser 'w', 's', 'a' ou 'd')
    private char direcao = 'a';

    // CONSTRUTOR:
    public Pacman(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // GUARDA A DIRECAO PEDIDA PELO JOGADOR
    public void setDirecao(char direcao) {
        if (direcao == 'w' || direcao == 's' || direcao == 'a' || direcao == 'd') {
            this.direcao = direcao;
        }
    }

    public char getDirecao() {
        return direcao;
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
