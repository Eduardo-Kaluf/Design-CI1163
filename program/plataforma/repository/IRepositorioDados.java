package plataforma.repository;

import java.util.List;

import plataforma.domain.Aluno;
import plataforma.domain.Certificado;
import plataforma.domain.Curso;

public interface IRepositorioDados {
    List<Aluno> listarUsuarios();
    Aluno buscarUsuarioPorEmail(String email);
    void salvarUsuario(Aluno aluno);

    List<Curso> listarCursos();
    Curso buscarCursoPorId(int idCurso);
    void salvarCurso(Curso curso);

    List<Certificado> listarCertificados();
    Certificado buscarCertificadoPorToken(String token);
    void salvarCertificado(Certificado certificado);

    void persistir();
}
