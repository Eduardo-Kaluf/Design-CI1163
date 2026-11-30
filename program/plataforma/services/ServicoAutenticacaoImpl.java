package plataforma.services;

import plataforma.domain.Aluno;
import plataforma.repository.IRepositorioDados;

public class ServicoAutenticacaoImpl implements IServicoAutenticacao {
    private final IRepositorioDados repositorio;

    public ServicoAutenticacaoImpl(IRepositorioDados repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public SituacaoEmail validarEmail(String email) {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return SituacaoEmail.INVALIDO;
        }
        if (repositorio.buscarUsuarioPorEmail(normalizar(email)) != null) {
            return SituacaoEmail.JA_CADASTRADO;
        }
        return SituacaoEmail.VALIDO;
    }

    /** RN01: mais de 8 caracteres, com ao menos uma letra, um número e um símbolo. */
    @Override
    public boolean validarSenha(String senha) {
        if (senha == null || senha.length() <= 8) {
            return false;
        }
        boolean letra = false, numero = false, simbolo = false;
        for (char c : senha.toCharArray()) {
            if (Character.isLetter(c)) letra = true;
            else if (Character.isDigit(c)) numero = true;
            else if (!Character.isWhitespace(c)) simbolo = true;
        }
        return letra && numero && simbolo;
    }

    @Override
    public Aluno salvarCredenciais(String nome, String email, String senha) {
        Aluno novo = new Aluno(nome.trim(), normalizar(email), senha);
        repositorio.salvarUsuario(novo);
        return novo;
    }

    @Override
    public ResultadoAutenticacao login(String email, String senha) {
        Aluno usuario = repositorio.buscarUsuarioPorEmail(normalizar(email));
        if (usuario == null) {
            return new ResultadoAutenticacao(SituacaoLogin.EMAIL_NAO_CADASTRADO, null);
        }
        if (!usuario.conferirSenha(senha)) {
            return new ResultadoAutenticacao(SituacaoLogin.SENHA_INCORRETA, null);
        }
        return new ResultadoAutenticacao(SituacaoLogin.AUTENTICADO, usuario);
    }

    private static String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
