package plataforma.controllers;

import java.time.Duration;
import java.util.List;

import plataforma.domain.Aluno;
import plataforma.domain.Anotacao;
import plataforma.domain.Aula;
import plataforma.domain.Curso;
import plataforma.domain.Exercicio;
import plataforma.domain.Favorito;
import plataforma.domain.Modulo;
import plataforma.domain.Progresso;
import plataforma.repository.IRepositorioDados;
import plataforma.services.ICompiladorIntegrado;
import plataforma.services.ResultadoExecucao;
import plataforma.services.ResultadoExercicio;

/** Controlador do caso de uso Realizar Aula Interativa. */
public class AulaController {
    private final IRepositorioDados repositorio;
    private final ICompiladorIntegrado compilador;
    private final Aluno alunoLogado;
    private Curso cursoAtual;
    private Aula aulaAtual;
    private Progresso progressoAtual;

    public AulaController(IRepositorioDados repositorio, ICompiladorIntegrado compilador, Aluno alunoLogado) {
        this.repositorio = repositorio;
        this.compilador = compilador;
        this.alunoLogado = alunoLogado;
    }

    /** CO13 (passo 1). */
    public List<Curso> listarCursos() {
        return repositorio.listarCursos();
    }

    /** CO14 (passos 2 e 3 e RN01). */
    public List<Modulo> selecionarCurso(int idCurso) {
        Curso c = exigir(repositorio.buscarCursoPorId(idCurso), "Curso não encontrado.");
        cursoAtual = c;
        aulaAtual = null;
        Progresso p = alunoLogado.obterOuCriarProgresso(c);
        progressoAtual = p;
        repositorio.salvarUsuario(alunoLogado);
        return c.getModulos();
    }

    /** CO15 (passos 4 e 5 e RN01). */
    public Aula selecionarAula(int idAula) {
        Aula aula = exigir(exigir(cursoAtual, "Nenhum curso selecionado.").buscarAula(idAula), "Aula não encontrada.");
        aulaAtual = aula;
        progressoAtual.registrarAcessoAula(aula);
        repositorio.salvarUsuario(alunoLogado);
        return aula;
    }

    /** CO16 (passo 6 e E1). */
    public ResultadoExecucao executarCodigo(String codigo, String linguagem) {
        return compilador.compilarEExecutar(codigo, linguagem);
    }

    /** CO17 (passo 7, E2 e RN01). */
    public ResultadoExercicio resolverExercicio(int idExercicio, String codigoSolucao, String linguagem) {
        Modulo m = cursoAtual.buscarModuloDe(aulaAtual());
        Exercicio ex = exigir(m.buscarExercicio(idExercicio), "Exercício não encontrado no módulo da aula.");
        ResultadoExercicio resEx = compilador.validarSolucao(ex, codigoSolucao, linguagem);
        if (resEx.isAprovado()) {
            progressoAtual.registrarExercicioResolvido(ex);
            repositorio.salvarUsuario(alunoLogado);
        }
        return resEx;
    }

    /** CO18 (A1). */
    public Favorito favoritarAula() {
        Favorito fav = alunoLogado.adicionarFavorito(aulaAtual());
        repositorio.salvarUsuario(alunoLogado);
        return fav;
    }

    /** CO19 (A2). */
    public Anotacao criarAnotacao(String conteudo, Duration timestampMaterial) {
        Anotacao anot = alunoLogado.adicionarAnotacao(aulaAtual(), conteudo, timestampMaterial);
        repositorio.salvarUsuario(alunoLogado);
        return anot;
    }

    /** CO20 (passos 8 e 9, A3 e RN01). */
    public StatusConclusao concluirAula() {
        float percentual = progressoAtual.registrarAulaConcluida(aulaAtual());
        boolean completo = progressoAtual.estaCompleto();
        repositorio.salvarUsuario(alunoLogado);
        return new StatusConclusao(true, completo, percentual);
    }

    private Aula aulaAtual() {
        return exigir(aulaAtual, "Nenhuma aula selecionada.");
    }

    private static <T> T exigir(T valor, String mensagem) {
        if (valor == null) throw new IllegalArgumentException(mensagem);
        return valor;
    }
}
