package plataforma.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Modulo implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idModulo;
    public String titulo;
    public int ordemNoCurso;
    public String descricao;
    private List<Aula> aulas;
    private List<Exercicio> exercicios;
    private List<MaterialDeApoio> materiais;

    public Modulo(int idModulo, String titulo, int ordemNoCurso, String descricao) {
        this.idModulo = idModulo;
        this.titulo = titulo;
        this.ordemNoCurso = ordemNoCurso;
        this.descricao = descricao;
        this.aulas = new ArrayList<>();
        this.exercicios = new ArrayList<>();
        this.materiais = new ArrayList<>();
    }

    public int getIdModulo() {
        return idModulo;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getOrdemNoCurso() {
        return ordemNoCurso;
    }

    public String getDescricao() {
        return descricao;
    }

    public List<Aula> getAulas() {
        return aulas;
    }

    public List<Exercicio> getExercicios() {
        return exercicios;
    }

    public List<MaterialDeApoio> getMateriais() {
        return materiais;
    }

    public void adicionarAula(Aula aula) {
        this.aulas.add(aula);
    }

    public void adicionarExercicio(Exercicio exercicio) {
        this.exercicios.add(exercicio);
    }

    public void adicionarMaterial(MaterialDeApoio material) {
        this.materiais.add(material);
    }
}
