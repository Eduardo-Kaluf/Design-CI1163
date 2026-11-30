package plataforma.controllers;

public class StatusConclusao {
    private final boolean aulaConcluida;
    private final boolean cursoConcluido;
    private final float percentualConcluido;

    public StatusConclusao(boolean aulaConcluida, boolean cursoConcluido, float percentualConcluido) {
        this.aulaConcluida = aulaConcluida;
        this.cursoConcluido = cursoConcluido;
        this.percentualConcluido = percentualConcluido;
    }

    public boolean isAulaConcluida() {
        return aulaConcluida;
    }

    public boolean isCursoConcluido() {
        return cursoConcluido;
    }

    public float getPercentualConcluido() {
        return percentualConcluido;
    }
}
