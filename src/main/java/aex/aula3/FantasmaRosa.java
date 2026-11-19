/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

/**
 * Fantasma rosa: persegue um ponto um pouco ATRAS do pacman.
 *
 * Ele usa a mesma logica do vermelho (perseguir + contornar), mas mira
 * 4 celulas a esquerda do pacman. Na pratica ele tenta cortar o caminho
 * por tras, em vez de ir direto em cima.
 */
public class FantasmaRosa extends FantasmaVermelho {

    // Quantas celulas atras do pacman ele mira
    private static final int ATRASO = 4;

    public FantasmaRosa(int x, int y) {
        super(x, y);
        this.cor = 'r';
    }

    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        super.andar(mapa, pacmanX - ATRASO, pacmanY);
    }
}
