package plataforma.controllers;

public class StatusConclusao {
    private final double percentual;
    private final boolean certificadoDisponivel;

    public StatusConclusao(double percentual, boolean certificadoDisponivel) {
        this.percentual = percentual;
        this.certificadoDisponivel = certificadoDisponivel;
    }

    public double getPercentual() {
        return percentual;
    }

    public boolean isCertificadoDisponivel() {
        return certificadoDisponivel;
    }
}
