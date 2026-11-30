package plataforma.services;

public class ResultadoExecucao {
    private final boolean sucesso;
    private final String saida;
    private final String mensagemErro;

    public ResultadoExecucao(boolean sucesso, String saida, String mensagemErro) {
        this.sucesso = sucesso;
        this.saida = saida;
        this.mensagemErro = mensagemErro;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public String getSaida() {
        return saida;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }
}
