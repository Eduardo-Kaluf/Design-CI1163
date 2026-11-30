package plataforma.domain;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class Progresso implements Serializable {
    private static final long serialVersionUID = 1L;

    public int aulasConcluidas;
    public int exerciciosResolvidos;
    public float percentualConcluido;
    private Aluno aluno;
    private final Curso curso;
    private final Set<Integer> aulasAcessadas = new HashSet<>();
    private final Set<Integer> idsAulasConcluidas = new HashSet<>();
    private final Set<Integer> idsExerciciosResolvidos = new HashSet<>();

    public Progresso(Curso c) {
        this.curso = c;
    }

    /** Lado do aluno da associação bidirecional Aluno–Progresso. */
    void vincularAluno(Aluno a) {
        this.aluno = a;
    }

    public void registrarAcessoAula(Aula aula) {
        aulasAcessadas.add(aula.getIdAula());
    }

    public float registrarAulaConcluida(Aula aula) {
        idsAulasConcluidas.add(aula.getIdAula());
        return recalcularPercentual();
    }

    public float registrarExercicioResolvido(Exercicio ex) {
        idsExerciciosResolvidos.add(ex.getIdExercicio());
        return recalcularPercentual();
    }

    public float getPercentualConcluido() {
        return percentualConcluido;
    }

    /** Recalcula o percentual considerando apenas as aulas e os exercícios que ainda existem no curso. */
    public float recalcularPercentual() {
        int total = 0;
        aulasConcluidas = 0;
        exerciciosResolvidos = 0;
        for (Modulo m : curso.getModulos()) {
            for (Aula a : m.getAulas()) {
                total++;
                if (idsAulasConcluidas.contains(a.getIdAula())) aulasConcluidas++;
            }
            for (Exercicio e : m.getExercicios()) {
                total++;
                if (idsExerciciosResolvidos.contains(e.getIdExercicio())) exerciciosResolvidos++;
            }
        }
        percentualConcluido = total == 0 ? 0f : 100f * (aulasConcluidas + exerciciosResolvidos) / total;
        return percentualConcluido;
    }

    public boolean estaCompleto() {
        return recalcularPercentual() >= 100f;
    }

    public Certificado emitirCertificado() {
        Certificado cert = new Certificado(aluno, curso, curso.calcularCargaHoraria());
        aluno.adicionarCertificado(cert);
        return cert;
    }

    public boolean isAulaConcluida(Aula aula) {
        return idsAulasConcluidas.contains(aula.getIdAula());
    }

    public boolean isExercicioResolvido(Exercicio ex) {
        return idsExerciciosResolvidos.contains(ex.getIdExercicio());
    }

    public Curso getCurso() {
        return curso;
    }

    public int getAulasConcluidas() {
        return aulasConcluidas;
    }

    public int getExerciciosResolvidos() {
        return exerciciosResolvidos;
    }
}
