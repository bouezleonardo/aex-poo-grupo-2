package aex.aula3;

/**
 * Interpola as posições enviadas pelo jogo para desenhar o personagem entre dois
 * instantes. No túnel, considera a continuidade entre as bordas para que o desenho
 * atravesse pela lateral em vez de passear pelo meio das paredes.
 */
final class MovimentoVisual {
    private double origemX, origemY, destinoX, destinoY;
    private long inicio, duracao;
    char tipo, direcao;
    boolean visivel;

    void atualizar(double x, double y, char tipo, char direcao, int colunas, long agora, long intervalo) {
        this.tipo = tipo;
        this.direcao = direcao;
        if (visivel && destinoX == x && destinoY == y) return;

        origemX = destinoX;
        origemY = destinoY;
        destinoX = x;
        destinoY = y;
        if (visivel && origemY == y && Math.abs(origemX - x) > colunas / 2.0) {
            origemX += Math.signum(x - origemX) * colunas;
        }
        duracao = visivel && Math.abs(origemX - x) + Math.abs(origemY - y) <= 1 ? intervalo : 0;
        inicio = agora;
        visivel = true;
    }

    void concluir() {
        duracao = 0;
    }

    private double progresso(long agora) {
        return duracao == 0 ? 1 : Math.min(1, Math.max(0, (double) (agora - inicio) / duracao));
    }

    double x(long agora) {
        return origemX + (destinoX - origemX) * progresso(agora);
    }

    double y(long agora) {
        return origemY + (destinoY - origemY) * progresso(agora);
    }
}
