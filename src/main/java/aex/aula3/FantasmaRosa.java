package aex.aula3;

import java.awt.Point;

/** Pinky prepara uma emboscada no corredor para onde o Pac-Man esta indo. */
public class FantasmaRosa extends Fantasma {
    private static final int ANTECIPACAO = 4;

    public FantasmaRosa(int x, int y) {
        super(x, y, 'r');
    }

    @Override
    public void andar(char[][] mapa, Pacman pacman) {
        if (assustado) {
            fugir(mapa, pacman.getX(), pacman.getY());
            return;
        }
        Point alvo = new Point(pacman.getX(), pacman.getY());
        for (int i = 0; i < ANTECIPACAO; i++) {
            Point proximo = Labirinto.destino(mapa, alvo.x, alvo.y, pacman.getDirecao());
            if (proximo == null) break;
            alvo = proximo;
        }
        andarPelasDistancias(mapa, Labirinto.distanciasAte(mapa, alvo.x, alvo.y), false);
    }

    @Override
    public void andar(char[][] mapa, int pacmanX, int pacmanY) {
        // Sem direcao informada, vale a direcao inicial do Pac-Man (esquerda).
        andar(mapa, new Pacman(pacmanX, pacmanY));
    }
}
