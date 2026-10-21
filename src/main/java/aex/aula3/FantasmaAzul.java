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
    public FantasmaAzul(int x, int y) {
        super(x, y, 'a');
    }
    
    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY){
        if (y < mapa.length - 1 && x < mapa[0].length - 1){
            if (mapa[y][x] != '|'){ 
                x += 1;
                y += 1;
            }
        }
    }
}
