package plataforma.controllers;

import java.util.List;

import plataforma.domain.*;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;
import plataforma.services.ValidadorConteudo;

public class CursoController {
    private final IRepositorioDados repo;
    private final ValidadorConteudo validador;

    public CursoController(IRepositorioDados repo, ValidadorConteudo validador) {
        this.repo = repo;
        this.validador = validador;
    }

    private void verificarCriador(Aluno usuario, Curso curso) throws RegraNegocioException {
        if (curso == null) {
            throw new RegraNegocioException("Curso não encontrado.");
        }
        if (curso.getIdProfessor() != usuario.getIdDoUsuario()) {
            throw new RegraNegocioException("RN01: Apenas o criador do curso pode alterar seu conteúdo.");
        }
    }

    public Curso criarCurso(Aluno usuario, String titulo, String descricao,
                            List<String> linguagens, int nivel, String cargaHoraria) throws RegraNegocioException {
        validador.validar(titulo);
        validador.validar(descricao);

        int novoId = repo.listarCursos().size() + 1;
        usuario.promoverAProfessor("Desenvolvimento de Software", "");
        Curso curso = new Curso(novoId, usuario.getIdDoUsuario(), titulo.trim(), descricao.trim(),
                                linguagens, nivel, cargaHoraria);

        repo.salvarUsuario(usuario);
        repo.salvarCurso(curso);
        return curso;
    }

    public Modulo adicionarModulo(Aluno usuario, int idCurso, String titulo, String descricao) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);
        validador.validar(titulo);

        int novoId = curso.getModulos().size() + (idCurso * 10) + 1;
        Modulo modulo = new Modulo(novoId, titulo.trim(), curso.getModulos().size() + 1, descricao.trim());
        curso.adicionarModulo(modulo);
        repo.salvarCurso(curso);
        return modulo;
    }

    public Aula adicionarAula(Aluno usuario, int idCurso, int idModulo, String titulo,
                              String videoUrl, String duracao, String transcricao, String resumo) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);
        validador.validar(titulo);
        validador.validar(resumo);

        Modulo modulo = curso.buscarModulo(idModulo);
        if (modulo == null) {
            throw new RegraNegocioException("Módulo não encontrado.");
        }

        int novoId = 100 + repo.listarCursos().stream().mapToInt(c -> c.listarTodasAulas().size()).sum() + 1;
        Aula aula = new Aula(novoId, titulo.trim(), videoUrl, duracao, transcricao, resumo.trim(), true);
        modulo.adicionarAula(aula);
        repo.salvarCurso(curso);
        return aula;
    }

    public Exercicio adicionarExercicio(Aluno usuario, int idCurso, int idModulo, String enunciado,
                                        String codigoApoio, int dificuldade, String entrada, String saida) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);
        validador.validar(enunciado);

        Modulo modulo = curso.buscarModulo(idModulo);
        if (modulo == null) {
            throw new RegraNegocioException("Módulo não encontrado.");
        }

        int novoId = 200 + repo.listarCursos().stream().mapToInt(c -> c.listarTodosExercicios().size()).sum() + 1;
        Exercicio ex = new Exercicio(novoId, enunciado.trim(), codigoApoio, dificuldade, entrada, saida);
        modulo.adicionarExercicio(ex);
        repo.salvarCurso(curso);
        return ex;
    }

    public MaterialDeApoio adicionarMaterial(Aluno usuario, int idCurso, int idModulo, String nomeArquivo, String tipo)
            throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);
        validador.validar(nomeArquivo);

        Modulo modulo = curso.buscarModulo(idModulo);
        if (modulo == null) {
            throw new RegraNegocioException("Módulo não encontrado.");
        }

        int novoId = 300 + modulo.getMateriais().size() + 1;
        MaterialDeApoio mat = new MaterialDeApoio(
            novoId, nomeArquivo.trim(), "https://plataforma.edu/materiais/" + nomeArquivo.trim(), tipo.toUpperCase()
        );
        modulo.adicionarMaterial(mat);
        repo.salvarCurso(curso);
        return mat;
    }

    public void editarAula(Aluno usuario, int idCurso, int idAula, String novoTitulo, String novoResumo)
            throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);
        validador.validar(novoTitulo);
        validador.validar(novoResumo);

        Aula aula = curso.buscarAula(idAula);
        if (aula == null) {
            throw new RegraNegocioException("Aula não encontrada.");
        }
        aula.setTitulo(novoTitulo.trim());
        aula.setResumo(novoResumo.trim());
        repo.salvarCurso(curso);
    }

    public void removerAula(Aluno usuario, int idCurso, int idAula) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        verificarCriador(usuario, curso);

        boolean removida = false;
        for (Modulo m : curso.getModulos()) {
            if (m.getAulas().removeIf(a -> a.getIdAula() == idAula)) {
                removida = true;
                break;
            }
        }
        if (!removida) {
            throw new RegraNegocioException("Aula não encontrada.");
        }
        repo.salvarCurso(curso);

        // RN03: Atualiza progresso sem corromper os demais itens concluídos dos alunos
        int totalItens = curso.getTotalItensAvaliaveis();
        for (Aluno a : repo.listarUsuarios()) {
            Progresso p = a.getProgresso(idCurso);
            if (p != null) {
                p.removerAulaReferencia(idAula, totalItens);
                repo.salvarUsuario(a);
            }
        }
    }
}
