package plataforma.services;

import plataforma.domain.Aluno;
import plataforma.exceptions.AutenticacaoException;
import plataforma.repository.IRepositorioDados;

public interface IServicoAutenticacao {
    Aluno cadastrar(String nome, String email, String senha, int idade, IRepositorioDados repo) throws AutenticacaoException;
    Aluno login(String email, String senha, IRepositorioDados repo) throws AutenticacaoException;
}
