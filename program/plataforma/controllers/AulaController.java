package plataforma.controllers;

import java.util.List;

import plataforma.domain.*;
import plataforma.exceptions.AulaIndisponivelException;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;
import plataforma.services.ICompiladorIntegrado;
import plataforma.services.ResultadoExecucao;
import plataforma.services.ResultadoExercicio;

public class AulaController {
    private final IRepositorioDados repo;
    private final ICompiladorIntegrado compilador;

    public AulaController(IRepositorioDados repo, ICompiladorIntegrado compilador) {
        this.repo = repo;
        this.compilador = compilador;
    }

    public List<Curso> listarCursosDisponiveis() {
        return repo.listarCursos();
    }

    public Curso selecionarCurso(int idCurso) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        if (curso == null) {
            throw new RegraNegocioException("Curso não encontrado.");
        }
        return curso;
    }

    public Aula selecionarAula(Aluno aluno, int idCurso, int idAula)
            throws RegraNegocioException, AulaIndisponivelException {
        Curso curso = selecionarCurso(idCurso);
        Aula aula = curso.buscarAula(idAula);
        if (aula == null) {
            throw new RegraNegocioException("Aula não encontrada.");
        }
        if (!aula.isDisponivel()) {
            throw new AulaIndisponivelException("E2: A aula '" + aula.getTitulo() + "' está indisponível.");
        }

        Progresso prog = aluno.obterOuCriarProgresso(idCurso);
        prog.registrarAcesso(idAula); // Habilita RN02
        repo.salvarUsuario(aluno);    // Persistência automática (RN01)
        return aula;
    }

    public double ajustarVelocidadeVideo(int idCurso, int idAula, double velocidade) throws RegraNegocioException {
        Curso curso = selecionarCurso(idCurso);
        Aula aula = curso.buscarAula(idAula);
        double nova = aula.alterarVelocidade(velocidade);
        repo.salvarCurso(curso);
        return nova;
    }

    public Favorito favoritarAula(Aluno aluno, int idCurso, int idAula) throws RegraNegocioException {
        Curso curso = selecionarCurso(idCurso);
        Aula aula = curso.buscarAula(idAula);
        Favorito fav = aluno.adicionarFavorito(aula);
        repo.salvarUsuario(aluno);
        return fav;
    }

    public Anotacao criarAnotacao(Aluno aluno, int idCurso, int idAula, String conteudo, String timestamp)
            throws RegraNegocioException {
        if (conteudo == null || conteudo.trim().isEmpty()) {
            throw new RegraNegocioException("O texto da anotação não pode ser vazio.");
        }
        Curso curso = selecionarCurso(idCurso);
        Aula aula = curso.buscarAula(idAula);
        Anotacao anot = aluno.adicionarAnotacao(aula, conteudo.trim(), timestamp.trim());
        repo.salvarUsuario(aluno);
        return anot;
    }

    public ResultadoExecucao executarCodigo(int idCurso, int idAula, String codigoFonte, String linguagem)
            throws RegraNegocioException, AulaIndisponivelException {
        Curso curso = selecionarCurso(idCurso);
        Aula aula = curso.buscarAula(idAula);
        if (aula == null || !aula.isDisponivel()) {
            throw new AulaIndisponivelException("Aula indisponível para execução.");
        }
        return compilador.compilarEExecutar(codigoFonte, linguagem);
    }

    public ResultadoExercicio submeterExercicio(Aluno aluno, int idCurso, int idExercicio,
                                                String codigoSolucao, String linguagem) throws RegraNegocioException {
        Curso curso = selecionarCurso(idCurso);
        Exercicio ex = curso.buscarExercicio(idExercicio);
        if (ex == null) {
            throw new RegraNegocioException("Exercício não encontrado.");
        }
        ResultadoExercicio res = compilador.validarSolucao(
            codigoSolucao, linguagem, ex.getEntradaTeste(), ex.getSaidaEsperada()
        );
        if (res.isAprovado()) {
            Progresso prog = aluno.obterOuCriarProgresso(idCurso);
            prog.registrarExercicioResolvido(idExercicio, curso.getTotalItensAvaliaveis());
            repo.salvarUsuario(aluno);
        }
        return res;
    }

    public StatusConclusao concluirAula(Aluno aluno, int idCurso, int idAula) throws RegraNegocioException {
        Curso curso = selecionarCurso(idCurso);
        Progresso prog = aluno.obterOuCriarProgresso(idCurso);

        if (!prog.foiAcessada(idAula)) {
            throw new RegraNegocioException("RN02: O aluno só pode concluir uma aula após acessá-la.");
        }
        double pct = prog.registrarConclusaoAula(idAula, curso.getTotalItensAvaliaveis());
        repo.salvarUsuario(aluno);
        return new StatusConclusao(pct, pct >= 100.0);
    }
}
