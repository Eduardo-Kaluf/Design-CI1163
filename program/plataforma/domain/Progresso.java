package plataforma.domain;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class Progresso implements Serializable {
    private static final long serialVersionUID = 1L;

    public int aulasConcluidas;
    public int exerciciosResolvidos;
    public double percentualConcluido;

    private Set<Integer> aulasAcessadas;
    private Set<Integer> idsAulasConcluidas;
    private Set<Integer> idsExerciciosResolvidos;

    public Progresso() {
        this.aulasConcluidas = 0;
        this.exerciciosResolvidos = 0;
        this.percentualConcluido = 0.0;
        this.aulasAcessadas = new HashSet<>();
        this.idsAulasConcluidas = new HashSet<>();
        this.idsExerciciosResolvidos = new HashSet<>();
    }

    public void registrarAcesso(int idAula) {
        aulasAcessadas.add(idAula);
    }

    public boolean foiAcessada(int idAula) {
        return aulasAcessadas.contains(idAula);
    }

    public boolean isAulaConcluida(int idAula) {
        return idsAulasConcluidas.contains(idAula);
    }

    public boolean isExercicioResolvido(int idExercicio) {
        return idsExerciciosResolvidos.contains(idExercicio);
    }

    public double recalcularPercentual(int totalItens) {
        if (totalItens <= 0) {
            this.percentualConcluido = 0.0;
        } else {
            int concluidos = idsAulasConcluidas.size() + idsExerciciosResolvidos.size();
            this.percentualConcluido = Math.min(100.0, (concluidos * 100.0) / totalItens);
        }
        return this.percentualConcluido;
    }

    public double registrarConclusaoAula(int idAula, int totalItens) {
        if (idsAulasConcluidas.add(idAula)) {
            this.aulasConcluidas = idsAulasConcluidas.size();
        }
        return recalcularPercentual(totalItens);
    }

    public double registrarExercicioResolvido(int idExercicio, int totalItens) {
        if (idsExerciciosResolvidos.add(idExercicio)) {
            this.exerciciosResolvidos = idsExerciciosResolvidos.size();
        }
        return recalcularPercentual(totalItens);
    }

    public void removerAulaReferencia(int idAula, int totalItens) {
        aulasAcessadas.remove(idAula);
        idsAulasConcluidas.remove(idAula);
        this.aulasConcluidas = idsAulasConcluidas.size();
        recalcularPercentual(totalItens);
    }

    public int getAulasConcluidas() {
        return aulasConcluidas;
    }

    public int getExerciciosResolvidos() {
        return exerciciosResolvidos;
    }

    public double getPercentualConcluido() {
        return percentualConcluido;
    }
}
