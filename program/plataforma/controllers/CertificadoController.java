package plataforma.controllers;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import plataforma.domain.*;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;

public class CertificadoController {
    private final IRepositorioDados repo;
    private final String pastaSaida;

    public CertificadoController(IRepositorioDados repo, String pastaSaida) {
        this.repo = repo;
        this.pastaSaida = pastaSaida;
    }

    public Certificado emitirCertificado(Aluno aluno, int idCurso) throws RegraNegocioException {
        Curso curso = repo.buscarCursoPorId(idCurso);
        if (curso == null) {
            throw new RegraNegocioException("Curso não encontrado.");
        }
        if (!curso.temConteudo()) {
            throw new RegraNegocioException("Este curso não possui conteúdo avaliável.");
        }

        Progresso prog = aluno.obterOuCriarProgresso(idCurso);
        List<String> pendencias = new ArrayList<>();

        for (Aula a : curso.listarTodasAulas()) {
            if (!prog.isAulaConcluida(a.getIdAula())) {
                pendencias.add("Aula pendente: " + a.getTitulo());
            }
        }
        for (Exercicio e : curso.listarTodosExercicios()) {
            if (!prog.isExercicioResolvido(e.getIdExercicio())) {
                pendencias.add("Exercício pendente #" + e.getIdExercicio() + ": " + e.getEnunciado());
            }
        }

        if (!pendencias.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("E1 / RN01: Curso incompleto (%.1f%%). Pendências:\n", prog.getPercentualConcluido()));
            for (String p : pendencias) {
                sb.append("  - ").append(p).append("\n");
            }
            throw new RegraNegocioException(sb.toString());
        }

        for (Certificado existente : repo.listarCertificados()) {
            if (existente.getIdAluno() == aluno.getIdDoUsuario() && existente.getIdCurso() == idCurso) {
                gerarArquivoSimulado(existente);
                return existente;
            }
        }

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        Certificado novo = new Certificado(token, aluno, curso, LocalDate.now());
        repo.salvarCertificado(novo);
        gerarArquivoSimulado(novo);
        return novo;
    }

    public String gerarArquivoSimulado(Certificado cert) {
        File dir = new File(pastaSaida);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File arq = new File(dir, "certificado_" + cert.getTokenValidacao() + ".txt");
        try (FileWriter fw = new FileWriter(arq)) {
            fw.write("============================================================\n");
            fw.write("          CERTIFICADO DIGITAL DE CONCLUSÃO (SIMULADO)       \n");
            fw.write("============================================================\n");
            fw.write("Aluno: " + cert.getNomeAluno() + "\n");
            fw.write("Curso: " + cert.getTituloCurso() + "\n");
            fw.write("Carga Horária: " + cert.getCargaHoraria() + "\n");
            fw.write("Data de Emissão: " + cert.getDataEmissao() + "\n");
            fw.write("Código Único (RN02): " + cert.getTokenValidacao() + "\n");
            fw.write("Link Público (A1): " + cert.getLinkValidacao() + "\n");
            fw.write("============================================================\n");
        } catch (IOException e) {
            System.err.println("[AVISO] Falha ao gravar arquivo de certificado: " + e.getMessage());
        }
        return arq.getPath();
    }

    public Certificado validarPublicamente(String token) {
        return repo.buscarCertificadoPorToken(token);
    }
}
