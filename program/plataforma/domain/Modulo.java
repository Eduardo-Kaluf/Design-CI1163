package plataforma.domain;

import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Modulo implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idModulo;
    public String titulo;
    public int ordemNoCurso;
    public String descricao;
    private final List<Aula> aulas = new ArrayList<>();
    private final List<Exercicio> exercicios = new ArrayList<>();
    private final List<MaterialDeApoio> materiais = new ArrayList<>();

    public Modulo(String titulo, String descricao, int ordemNoCurso) {
        this.idModulo = Identificador.proximo();
        this.titulo = titulo;
        this.descricao = descricao;
        this.ordemNoCurso = ordemNoCurso;
    }

    public Aula buscarAula(int idAula) {
        for (Aula a : aulas) {
            if (a.getIdAula() == idAula) return a;
        }
        return null;
    }

    public Exercicio buscarExercicio(int idExercicio) {
        for (Exercicio e : exercicios) {
            if (e.getIdExercicio() == idExercicio) return e;
        }
        return null;
    }

    public MaterialDeApoio buscarMaterial(int idMaterial) {
        for (MaterialDeApoio m : materiais) {
            if (m.getIdMaterial() == idMaterial) return m;
        }
        return null;
    }

    /** Cria uma Aula, um Exercicio ou um MaterialDeApoio, conforme o tipo, e o adiciona ao módulo. */
    public Conteudo criarConteudo(String tipo, Dados dados) {
        Conteudo x = switch (tipo) {
            case Conteudo.AULA -> new Aula(dados);
            case Conteudo.EXERCICIO -> new Exercicio(dados);
            case Conteudo.MATERIAL -> new MaterialDeApoio(dados);
            default -> throw new IllegalArgumentException("Tipo de conteúdo desconhecido: " + tipo);
        };
        adicionarConteudo(x);
        return x;
    }

    public void adicionarConteudo(Conteudo x) {
        if (x instanceof Aula a) aulas.add(a);
        else if (x instanceof Exercicio e) exercicios.add(e);
        else if (x instanceof MaterialDeApoio m) materiais.add(m);
    }

    public void remover(Conteudo x) {
        aulas.remove(x);
        exercicios.remove(x);
        materiais.remove(x);
    }

    public boolean contem(Conteudo x) {
        return aulas.contains(x) || exercicios.contains(x) || materiais.contains(x);
    }

    /** Soma das durações das aulas do módulo. */
    public Duration calcularDuracao() {
        Duration total = Duration.ZERO;
        for (Aula a : aulas) total = total.plus(a.getDuracao());
        return total;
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
        return Collections.unmodifiableList(aulas);
    }

    public List<Exercicio> getExercicios() {
        return Collections.unmodifiableList(exercicios);
    }

    public List<MaterialDeApoio> getMateriais() {
        return Collections.unmodifiableList(materiais);
    }
}
