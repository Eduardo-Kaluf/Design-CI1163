package plataforma.exceptions;

/** Falha de cadastro ou login; indica o passo do caso de uso para o qual o fluxo retorna. */
public class AutenticacaoException extends Exception {
    private static final long serialVersionUID = 1L;

    private final int passoRetorno;

    public AutenticacaoException(String mensagem, int passoRetorno) {
        super(mensagem);
        this.passoRetorno = passoRetorno;
    }

    public int getPassoRetorno() {
        return passoRetorno;
    }
}
