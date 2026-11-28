package plataforma.services;

public class ResultadoExecucao {
    private final boolean sucesso;
    private final String saida;
    private final String erro;
    private final double tempoMs;

    public ResultadoExecucao(boolean sucesso, String saida, String erro, double tempoMs) {
        this.sucesso = sucesso;
        this.saida = saida;
        this.erro = erro;
        this.tempoMs = tempoMs;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public String getSaida() {
        return saida;
    }

    public String getErro() {
        return erro;
    }

    public double getTempoMs() {
        return tempoMs;
    }
}
