package plataforma.services;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import plataforma.domain.Aluno;
import plataforma.exceptions.AutenticacaoException;
import plataforma.repository.IRepositorioDados;

public class ServicoAutenticacaoImpl implements IServicoAutenticacao {
    private static final List<String> DOMINIOS_BLOQUEADOS = Arrays.asList(
        "tempmail.com", "10minutemail.com", "mailinator.com", "spam.com", "guerrillamail.com"
    );

    private void validarEmail(String email, IRepositorioDados repo) throws AutenticacaoException {
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new AutenticacaoException("E1: Formato de e-mail inválido.");
        }
        String limpo = email.trim().toLowerCase();
        String dominio = limpo.substring(limpo.indexOf('@') + 1);
        if (DOMINIOS_BLOQUEADOS.contains(dominio)) {
            throw new AutenticacaoException("E1: E-mails temporários ou de spam não são aceitos.");
        }
        if (repo.buscarUsuarioPorEmail(limpo) != null) {
            throw new AutenticacaoException("E2: E-mail já cadastrado. Deseja realizar login?");
        }
    }

    private void validarSenha(String senha) throws AutenticacaoException {
        if (senha == null || senha.length() <= 8) {
            throw new AutenticacaoException("E3 / RN01: A senha deve ter MAIS de 8 caracteres.");
        }
        boolean temLetra = false, temNumero = false, temSimbolo = false;
        for (char c : senha.toCharArray()) {
            if (Character.isLetter(c)) temLetra = true;
            else if (Character.isDigit(c)) temNumero = true;
            else temSimbolo = true;
        }
        if (!(temLetra && temNumero && temSimbolo)) {
            throw new AutenticacaoException("E3 / RN01: A senha deve conter letra, número e símbolo.");
        }
    }

    @Override
    public Aluno cadastrar(String nome, String email, String senha, int idade, IRepositorioDados repo)
            throws AutenticacaoException {
        validarEmail(email, repo);
        validarSenha(senha);
        int novoId = repo.listarUsuarios().size() + 1;
        Aluno novo = new Aluno(novoId, nome.trim(), email.trim().toLowerCase(), senha, LocalDate.now(), idade);
        repo.salvarUsuario(novo);
        return novo;
    }

    @Override
    public Aluno login(String email, String senha, IRepositorioDados repo) throws AutenticacaoException {
        Aluno usuario = repo.buscarUsuarioPorEmail(email);
        if (usuario == null) {
            throw new AutenticacaoException("E1: E-mail não cadastrado.");
        }
        if (!usuario.validarSenha(senha)) {
            throw new AutenticacaoException("E2: Senha incorreta.");
        }
        return usuario;
    }
}
