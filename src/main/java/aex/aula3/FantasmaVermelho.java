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
    public void andar(char[][] mapa){
      if (y > 0 && x < mapa[0].length - 1){
        if (mapa[y][x] != '|'){ 
            x += 1;
            y -= 1;
        }
      }
    }
}
