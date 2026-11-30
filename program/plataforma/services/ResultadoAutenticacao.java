package plataforma.services;

import plataforma.domain.Aluno;

public class ResultadoAutenticacao {
    private final SituacaoLogin situacao;
    private final Aluno usuario;

    public ResultadoAutenticacao(SituacaoLogin situacao, Aluno usuario) {
        this.situacao = situacao;
        this.usuario = usuario;
    }

    public SituacaoLogin getSituacao() {
        return situacao;
    }

    public Aluno getUsuario() {
        return usuario;
    }
}
