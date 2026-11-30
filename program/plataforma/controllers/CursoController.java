package plataforma.controllers;

import java.util.List;

import plataforma.domain.Aluno;
import plataforma.domain.Conteudo;
import plataforma.domain.Curso;
import plataforma.domain.Dados;
import plataforma.domain.Modulo;
import plataforma.domain.Professor;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;
import plataforma.services.ValidadorConteudo;

/** Controlador dos casos de uso Criação de Curso e Gerenciar Conteúdo do Curso. */
public class CursoController {
    private final IRepositorioDados repositorio;
    private final ValidadorConteudo validador;
    private final Aluno alunoLogado;
    private Curso cursoAtual;
    private Conteudo conteudoAtual;

    public CursoController(IRepositorioDados repositorio, ValidadorConteudo validador, Aluno alunoLogado) {
        this.repositorio = repositorio;
        this.validador = validador;
        this.alunoLogado = alunoLogado;
    }

    // ------------------------------------------------------------ Criação de Curso

    /** CO6 (passos 1 e 2 e E1). */
    public Curso criarCurso(String titulo, String descricao, String[] linguagens, int nivelDificuldade)
            throws RegraNegocioException {
        boolean valido = validarDados(titulo, descricao, linguagens, nivelDificuldade);
        if (!valido) {
            throw new RegraNegocioException("E1: dados do curso inválidos ou ausentes "
                + "(título, descrição e linguagens são obrigatórios; nível de 1 a 5).");
        }
        Professor p = alunoLogado.ativarPerfilProfessor();
        Curso c = p.criarCurso(titulo.trim(), descricao.trim(), linguagens, nivelDificuldade);
        repositorio.salvarCurso(c);
        repositorio.salvarUsuario(alunoLogado);
        return c;
    }

    private boolean validarDados(String titulo, String descricao, String[] linguagens, int nivelDificuldade) {
        if (titulo == null || titulo.isBlank() || descricao == null || descricao.isBlank()) return false;
        if (linguagens == null || linguagens.length == 0) return false;
        for (String l : linguagens) {
            if (l == null || l.isBlank()) return false;
        }
        return nivelDificuldade >= 1 && nivelDificuldade <= 5;
    }

    // ------------------------------------------------------------ Gerenciar Conteúdo do Curso

    /** CO7 (passo 1). Pré-condição: o curso foi criado pelo aluno logado. */
    public List<Modulo> acessarPainelCurso(int idCurso) {
        Curso c = exigir(repositorio.buscarCursoPorId(idCurso), "Curso não encontrado.");
        cursoAtual = c;
        return c.getModulos();
    }

    /** CO8 (passo 2). */
    public Conteudo selecionarConteudo(int idConteudo, String tipo) {
        Conteudo x = exigir(cursoAtual().buscarConteudo(idConteudo, tipo), "Conteúdo não encontrado.");
        conteudoAtual = x;
        return x;
    }

    /** CO9 (passos 3 e 4, E1 e RN01). */
    public void editarConteudo(Dados novosDados) throws RegraNegocioException {
        exigir(conteudoAtual, "Nenhum conteúdo selecionado.");
        boolean aprovado = validador.validar(novosDados);
        if (!aprovado) {
            throw new RegraNegocioException("E1: conteúdo reprovado na validação automática (RN01).");
        }
        conteudoAtual.atualizar(novosDados);
        repositorio.salvarCurso(cursoAtual);
    }

    /** CO10 (A1). */
    public void removerConteudo(int idConteudo, String tipo) {
        Conteudo x = exigir(cursoAtual().buscarConteudo(idConteudo, tipo), "Conteúdo não encontrado.");
        cursoAtual.removerConteudo(x);
        repositorio.salvarCurso(cursoAtual);
    }

    /** CO11 (A2). */
    public Modulo criarModulo(String titulo, String descricao) {
        Modulo m = cursoAtual().criarModulo(titulo, descricao);
        repositorio.salvarCurso(cursoAtual);
        return m;
    }

    /** CO12 (A2, passo 4, E1 e RN01). */
    public Conteudo adicionarConteudo(int idModulo, String tipo, Dados dados) throws RegraNegocioException {
        boolean aprovado = validador.validar(dados);
        if (!aprovado) {
            throw new RegraNegocioException("E1: conteúdo reprovado na validação automática (RN01).");
        }
        Modulo m = exigir(cursoAtual().buscarModulo(idModulo), "Módulo não encontrado.");
        Conteudo x = m.criarConteudo(tipo, dados);
        repositorio.salvarCurso(cursoAtual);
        return x;
    }

    private Curso cursoAtual() {
        return exigir(cursoAtual, "Nenhum curso selecionado.");
    }

    private static <T> T exigir(T valor, String mensagem) {
        if (valor == null) throw new IllegalArgumentException(mensagem);
        return valor;
    }
}
