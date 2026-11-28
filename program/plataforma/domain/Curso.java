package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Curso implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idCurso;
    private int idProfessor;
    public String titulo;
    public String descricao;
    public List<String> linguagensUtilizadas;
    public int nivelDificuldade;
    public String cargaHoraria;
    private LocalDate dataCriacao;
    private List<Modulo> modulos;

    public Curso(int idCurso, int idProfessor, String titulo, String descricao,
                 List<String> linguagensUtilizadas, int nivelDificuldade, String cargaHoraria) {
        this.idCurso = idCurso;
        this.idProfessor = idProfessor;
        this.titulo = titulo;
        this.descricao = descricao;
        this.linguagensUtilizadas = linguagensUtilizadas;
        this.nivelDificuldade = nivelDificuldade;
        this.cargaHoraria = cargaHoraria;
        this.dataCriacao = LocalDate.now();
        this.modulos = new ArrayList<>();
    }

    public int getIdCurso() {
        return idCurso;
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public List<String> getLinguagensUtilizadas() {
        return linguagensUtilizadas;
    }

    public int getNivelDificuldade() {
        return nivelDificuldade;
    }

    public String getCargaHoraria() {
        return cargaHoraria;
    }

    public List<Modulo> getModulos() {
        return modulos;
    }

    public void adicionarModulo(Modulo modulo) {
        this.modulos.add(modulo);
    }

    public Modulo buscarModulo(int idModulo) {
        for (Modulo m : modulos) {
            if (m.getIdModulo() == idModulo) {
                return m;
            }
        }
        return null;
    }

    public Aula buscarAula(int idAula) {
        for (Modulo m : modulos) {
            for (Aula a : m.getAulas()) {
                if (a.getIdAula() == idAula) {
                    return a;
                }
            }
        }
        return null;
    }

    public Exercicio buscarExercicio(int idExercicio) {
        for (Modulo m : modulos) {
            for (Exercicio e : m.getExercicios()) {
                if (e.getIdExercicio() == idExercicio) {
                    return e;
                }
            }
        }
        return null;
    }

    public List<Aula> listarTodasAulas() {
        List<Aula> todas = new ArrayList<>();
        for (Modulo m : modulos) {
            todas.addAll(m.getAulas());
        }
        return todas;
    }

    public List<Exercicio> listarTodosExercicios() {
        List<Exercicio> todos = new ArrayList<>();
        for (Modulo m : modulos) {
            todos.addAll(m.getExercicios());
        }
        return todos;
    }

    public int getTotalItensAvaliaveis() {
        return listarTodasAulas().size() + listarTodosExercicios().size();
    }

    public boolean temConteudo() {
        return getTotalItensAvaliaveis() > 0;
    }
}
