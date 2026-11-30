package plataforma.services;

import plataforma.domain.Aluno;

/** Serviço de Autenticação (ator secundário): armazena e valida as credenciais. */
public interface IServicoAutenticacao {
    SituacaoEmail validarEmail(String email);

    boolean validarSenha(String senha);

    Aluno salvarCredenciais(String nome, String email, String senha);

    ResultadoAutenticacao login(String email, String senha);
}
