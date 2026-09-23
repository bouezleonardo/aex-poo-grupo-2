/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aex.aula3;

/**
 *
 * @author leobo
 */
public class Pacman {
    // LOCALIZACAO NA TELA:
    private int x = 0; // HORIZONTAL DO PACMAN
    private int y = 0; // ALTURA DO PACMAN
    
    // CONSTRUTOR:
    public Pacman(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    // ANDAR PARA CIMA:
    public void andarCima() {
        y+=1;
    }
    
    // ANDAR PARA BAIXO:
    public void andarBaixo() {
        y-=1;
    }
    
    // ANDAR PARA CIMA:
    public void andarEsquerda() {
        x-=1;
    }
    
    // ANDAR PARA BAIXO:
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
