package plataforma.controllers;

import java.util.List;

import plataforma.domain.*;
import plataforma.exceptions.*;
import plataforma.repository.IRepositorioDados;
import plataforma.services.*;

/**
 * Padrão GoF Facade: ponto único de acesso da camada de apresentação
 * aos controladores GRASP dos 6 casos de uso do sistema.
 */
public class PlataformaFacade {
    private final AuthController authController;
    private final CursoController cursoController;
    private final AulaController aulaController;
    private final CertificadoController certificadoController;

    public PlataformaFacade(IRepositorioDados repo, IServicoAutenticacao auth,
                            ICompiladorIntegrado compilador, String pastaCertificados) {
        this.authController = new AuthController(repo, auth);
        this.cursoController = new CursoController(repo, new ValidadorConteudo());
        this.aulaController = new AulaController(repo, compilador);
        this.certificadoController = new CertificadoController(repo, pastaCertificados);
    }

    // UC 1.2 & 1.3
    public Aluno cadastrar(String nome, String email, String senha, int idade) throws AutenticacaoException {
        return authController.registrarUsuario(nome, email, senha, idade);
    }

    public Aluno login(String email, String senha) throws AutenticacaoException {
        return authController.autenticarUsuario(email, senha);
    }

    // UC 1.4 & 1.5
    public Curso criarCurso(Aluno usuario, String titulo, String desc, List<String> langs, int nivel, String carga)
            throws RegraNegocioException {
        return cursoController.criarCurso(usuario, titulo, desc, langs, nivel, carga);
    }

    public Modulo adicionarModulo(Aluno usuario, int idCurso, String titulo, String desc) throws RegraNegocioException {
        return cursoController.adicionarModulo(usuario, idCurso, titulo, desc);
    }

    public Aula adicionarAula(Aluno usuario, int idCurso, int idModulo, String titulo, String url,
                              String duracao, String transcricao, String resumo) throws RegraNegocioException {
        return cursoController.adicionarAula(usuario, idCurso, idModulo, titulo, url, duracao, transcricao, resumo);
    }

    public Exercicio adicionarExercicio(Aluno usuario, int idCurso, int idModulo, String enunciado,
                                        String apoio, int dif, String entrada, String saida) throws RegraNegocioException {
        return cursoController.adicionarExercicio(usuario, idCurso, idModulo, enunciado, apoio, dif, entrada, saida);
    }

    public MaterialDeApoio adicionarMaterial(Aluno usuario, int idCurso, int idModulo, String arquivo, String tipo)
            throws RegraNegocioException {
        return cursoController.adicionarMaterial(usuario, idCurso, idModulo, arquivo, tipo);
    }

    public void editarAula(Aluno usuario, int idCurso, int idAula, String novoTitulo, String novoResumo)
            throws RegraNegocioException {
        cursoController.editarAula(usuario, idCurso, idAula, novoTitulo, novoResumo);
    }

    public void removerAula(Aluno usuario, int idCurso, int idAula) throws RegraNegocioException {
        cursoController.removerAula(usuario, idCurso, idAula);
    }

    // UC 1.6
    public List<Curso> listarCursosDisponiveis() {
        return aulaController.listarCursosDisponiveis();
    }

    public Curso selecionarCurso(int idCurso) throws RegraNegocioException {
        return aulaController.selecionarCurso(idCurso);
    }

    public Aula selecionarAula(Aluno aluno, int idCurso, int idAula)
            throws RegraNegocioException, AulaIndisponivelException {
        return aulaController.selecionarAula(aluno, idCurso, idAula);
    }

    public double ajustarVelocidadeVideo(int idCurso, int idAula, double vel) throws RegraNegocioException {
        return aulaController.ajustarVelocidadeVideo(idCurso, idAula, vel);
    }

    public Favorito favoritarAula(Aluno aluno, int idCurso, int idAula) throws RegraNegocioException {
        return aulaController.favoritarAula(aluno, idCurso, idAula);
    }

    public Anotacao criarAnotacao(Aluno aluno, int idCurso, int idAula, String texto, String ts)
            throws RegraNegocioException {
        return aulaController.criarAnotacao(aluno, idCurso, idAula, texto, ts);
    }

    public ResultadoExecucao executarCodigo(int idCurso, int idAula, String codigo, String linguagem)
            throws RegraNegocioException, AulaIndisponivelException {
        return aulaController.executarCodigo(idCurso, idAula, codigo, linguagem);
    }

    public ResultadoExercicio submeterExercicio(Aluno aluno, int idCurso, int idExercicio, String codigo, String linguagem)
            throws RegraNegocioException {
        return aulaController.submeterExercicio(aluno, idCurso, idExercicio, codigo, linguagem);
    }

    public StatusConclusao concluirAula(Aluno aluno, int idCurso, int idAula) throws RegraNegocioException {
        return aulaController.concluirAula(aluno, idCurso, idAula);
    }

    // UC 1.7
    public Certificado emitirCertificado(Aluno aluno, int idCurso) throws RegraNegocioException {
        return certificadoController.emitirCertificado(aluno, idCurso);
    }

    public Certificado validarCertificadoPublico(String token) {
        return certificadoController.validarPublicamente(token);
    }
}
