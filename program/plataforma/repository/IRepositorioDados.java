package plataforma.repository;

import java.util.List;

import plataforma.domain.Aluno;
import plataforma.domain.Curso;

public interface IRepositorioDados {
    List<Curso> listarCursos();

    Curso buscarCursoPorId(int idCurso);

    void salvarCurso(Curso c);

    void salvarUsuario(Aluno a);

    /** Usado pela implementação do serviço de autenticação. */
    Aluno buscarUsuarioPorEmail(String email);
}
