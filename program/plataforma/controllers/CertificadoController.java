package plataforma.controllers;

import plataforma.domain.Aluno;
import plataforma.domain.Arquivo;
import plataforma.domain.Certificado;
import plataforma.domain.Curso;
import plataforma.domain.Progresso;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;

/** Controlador do caso de uso Emitir Certificado de Conclusão. */
public class CertificadoController {
    private final IRepositorioDados repositorio;
    private final Aluno alunoLogado;
    private Progresso progressoAtual;
    private Certificado certificadoAtual;

    public CertificadoController(IRepositorioDados repositorio, Aluno alunoLogado) {
        this.repositorio = repositorio;
        this.alunoLogado = alunoLogado;
    }

    /** CO21 (passo 1). */
    public Progresso consultarProgressoCurso(int idCurso) {
        Curso c = repositorio.buscarCursoPorId(idCurso);
        if (c == null) throw new IllegalArgumentException("Curso não encontrado.");
        Progresso p = alunoLogado.getProgresso(c);
        if (p == null) throw new IllegalArgumentException("Você ainda não iniciou este curso.");
        progressoAtual = p;
        return p;
    }

    /** CO22 (passos 2 a 5, E1, RN01 e RN02). */
    public Certificado emitirCertificado() throws RegraNegocioException {
        if (progressoAtual == null) throw new IllegalArgumentException("Nenhum curso selecionado.");
        boolean completo = progressoAtual.estaCompleto();
        if (!completo) {
            throw new RegraNegocioException(String.format(
                "E1: certificado bloqueado, o progresso no curso é de %.1f%% (RN01).", progressoAtual.getPercentualConcluido()));
        }
        Certificado cert = progressoAtual.emitirCertificado();
        certificadoAtual = cert;
        repositorio.salvarUsuario(alunoLogado);
        return cert;
    }

    /** CO23 (passo 6). */
    public Arquivo baixarCertificado() {
        if (certificadoAtual == null) throw new IllegalArgumentException("Nenhum certificado emitido.");
        return certificadoAtual.gerarPDF();
    }
}
