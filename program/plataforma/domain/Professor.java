package plataforma.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Papel assumido por um Aluno ao criar o seu primeiro curso. */
public class Professor implements Serializable {
    private static final long serialVersionUID = 1L;

    public String especialidade;
    public String biografiaProfissional;
    private final List<Curso> cursosCoordenados = new ArrayList<>();

    public Professor() {
        this.especialidade = "";
        this.biografiaProfissional = "";
    }

    public Curso criarCurso(String titulo, String descricao, String[] linguagens, int nivelDificuldade) {
        Curso c = new Curso(titulo, descricao, linguagens, nivelDificuldade);
        adicionarCursoCoordenado(c);
        return c;
    }

    public void adicionarCursoCoordenado(Curso c) {
        cursosCoordenados.add(c);
    }

    public List<Curso> getCursosCoordenados() {
        return Collections.unmodifiableList(cursosCoordenados);
    }
}
