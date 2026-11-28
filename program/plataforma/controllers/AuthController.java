package plataforma.controllers;

import plataforma.domain.Aluno;
import plataforma.exceptions.AutenticacaoException;
import plataforma.repository.IRepositorioDados;
import plataforma.services.IServicoAutenticacao;

public class AuthController {
    private final IRepositorioDados repo;
    private final IServicoAutenticacao servicoAuth;

    public AuthController(IRepositorioDados repo, IServicoAutenticacao servicoAuth) {
        this.repo = repo;
        this.servicoAuth = servicoAuth;
    }

    public Aluno registrarUsuario(String nome, String email, String senha, int idade) throws AutenticacaoException {
        return servicoAuth.cadastrar(nome, email, senha, idade, repo);
    }

    public Aluno autenticarUsuario(String email, String senha) throws AutenticacaoException {
        return servicoAuth.login(email, senha, repo);
    }
}
