package plataforma.controllers;

import plataforma.domain.Aluno;
import plataforma.exceptions.AutenticacaoException;
import plataforma.services.IServicoAutenticacao;
import plataforma.services.ResultadoAutenticacao;
import plataforma.services.SituacaoEmail;

/** Controlador dos casos de uso Realizar cadastro e Realizar login. */
public class AuthController {
    private final IServicoAutenticacao servicoAutenticacao;
    private String nomeInformado;
    private String emailInformado;
    private Aluno usuarioLogado;

    public AuthController(IServicoAutenticacao servicoAutenticacao) {
        this.servicoAutenticacao = servicoAutenticacao;
    }

    // ------------------------------------------------------------ Realizar cadastro

    /** CO1 (passo 1). */
    public void informarNome(String nome) {
        guardarNome(nome);
    }

    /** CO2 (passo 2, E1 e E2). */
    public void informarEmail(String email) throws AutenticacaoException {
        SituacaoEmail situacao = servicoAutenticacao.validarEmail(email);
        switch (situacao) {
            case INVALIDO -> throw new AutenticacaoException("E1: e-mail inválido.", 2);
            case JA_CADASTRADO -> throw new AutenticacaoException("E2: e-mail já cadastrado.", 2);
            case VALIDO -> guardarEmail(email);
        }
    }

    /** CO3 (passos 3 a 5, E3 e RN01). */
    public void informarSenha(String senha) throws AutenticacaoException {
        boolean valida = servicoAutenticacao.validarSenha(senha);
        if (!valida) {
            throw new AutenticacaoException(
                "E3: a senha deve ter mais de 8 caracteres, com ao menos uma letra, um número e um símbolo (RN01).", 3);
        }
        servicoAutenticacao.salvarCredenciais(nomeInformado, emailInformado, senha);
    }

    // ------------------------------------------------------------ Realizar login

    /** CO4 (passo 1). */
    public void informarEmailLogin(String email) {
        guardarEmail(email);
    }

    /** CO5 (passos 2 a 4, E1 e E2). */
    public Aluno autenticar(String senha) throws AutenticacaoException {
        ResultadoAutenticacao res = servicoAutenticacao.login(emailInformado, senha);
        switch (res.getSituacao()) {
            case EMAIL_NAO_CADASTRADO -> {
                descartarEmail();
                throw new AutenticacaoException("E1: e-mail não cadastrado.", 1);
            }
            case SENHA_INCORRETA -> throw new AutenticacaoException("E2: senha incorreta.", 2);
            case AUTENTICADO -> iniciarSessao(res.getUsuario());
        }
        return usuarioLogado;
    }

    private void guardarNome(String nome) {
        this.nomeInformado = nome;
    }

    private void guardarEmail(String email) {
        this.emailInformado = email;
    }

    private void descartarEmail() {
        this.emailInformado = null;
    }

    private void iniciarSessao(Aluno usuario) {
        this.usuarioLogado = usuario;
    }
}
