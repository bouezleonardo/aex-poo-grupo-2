/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

/**
 *
 * @author leobo
 */
public class FantasmaVermelho extends Fantasma {
    public FantasmaVermelho(int x, int y) {
        super(x, y, 'v');
    }
    
    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        int novoX = x;
        int novoY = y;

        // Tenta andar na horizontal
        if (x < pacmanX) {
            novoX++;
        } else if (x > pacmanX) {
            novoX--;
        }

        if (novoX != x && mapa[y][novoX] != '#') {
            x = novoX;
            return;
        }

        // Tenta andar na vertical
        if (y < pacmanY) {
            novoY++;
        } else if (y > pacmanY) {
            novoY--;
        }

        if (novoY != y && mapa[novoY][x] != '|') {
            y = novoY;
        }
    }
}
