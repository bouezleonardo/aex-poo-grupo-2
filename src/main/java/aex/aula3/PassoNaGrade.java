package aex.aula3;

/** Progresso entre dois centros de célula. Uma casa leva 4 pulsos para o Pac-Man,
 * 5 para um fantasma, inclusive durante o poder da pastilha. */
final class PassoNaGrade {
    private static final int CASA = 80;
    static final int PULSOS_PACMAN = 4;
    static final int RITMO_PACMAN = CASA / PULSOS_PACMAN;
    static final int RITMO_FANTASMA = CASA / 5;
    private int progresso = CASA;
    private int dx, dy;

    void iniciar(int origemX, int origemY, int destinoX, int destinoY, int colunas) {
        dx = destinoX - origemX;
        if (Math.abs(dx) > colunas / 2) dx -= Integer.signum(dx) * colunas;
        dy = destinoY - origemY;
        progresso = 0;
    }

    boolean chegou() { return progresso == CASA; }
    void concluir() { progresso = CASA; }
    void avancar(int ritmo) { progresso = Math.min(CASA, progresso + ritmo); }

    double x(int destino) { return destino - dx * (CASA - progresso) / (double) CASA; }
    double y(int destino) { return destino - dy * (CASA - progresso) / (double) CASA; }
}
