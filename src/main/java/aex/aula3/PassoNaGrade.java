package aex.aula3;

/**
 * Representa o avanço entre os centros de duas casas. O Pac-Man completa o trecho
 * em quatro pulsos e um fantasma em cinco. As posições intermediárias permitem
 * detectar um encontro no corredor mesmo antes de alguém chegar à próxima casa.
 */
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
