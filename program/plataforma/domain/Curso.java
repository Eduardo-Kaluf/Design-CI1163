package plataforma.domain;

import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Curso implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idCurso;
    public String titulo;
    public String descricao;
    public String[] linguagensUtilizadas;
    public int nivelDificuldade;
    private final List<Modulo> modulos = new ArrayList<>();

    public Curso(String titulo, String descricao, String[] linguagens, int nivelDificuldade) {
        this.idCurso = Identificador.proximo();
        this.titulo = titulo;
        this.descricao = descricao;
        this.linguagensUtilizadas = linguagens;
        this.nivelDificuldade = nivelDificuldade;
    }

    public String getTitulo() {
        return titulo;
    }

    public List<Modulo> getModulos() {
        return Collections.unmodifiableList(modulos);
    }

    public Aula buscarAula(int idAula) {
        for (Modulo m : modulos) {
            Aula a = m.buscarAula(idAula);
            if (a != null) return a;
        }
        return null;
    }

    public Modulo buscarModulo(int idModulo) {
        for (Modulo m : modulos) {
            if (m.getIdModulo() == idModulo) return m;
        }
        return null;
    }

    /** Módulo que contém o conteúdo x. */
    public Modulo buscarModuloDe(Conteudo x) {
        for (Modulo m : modulos) {
            if (m.contem(x)) return m;
        }
        return null;
    }

    public Conteudo buscarConteudo(int idConteudo, String tipo) {
        for (Modulo m : modulos) {
            Conteudo x = switch (tipo) {
                case Conteudo.AULA -> m.buscarAula(idConteudo);
                case Conteudo.EXERCICIO -> m.buscarExercicio(idConteudo);
                case Conteudo.MATERIAL -> m.buscarMaterial(idConteudo);
                default -> throw new IllegalArgumentException("Tipo de conteúdo desconhecido: " + tipo);
            };
            if (x != null) return x;
        }
        return null;
    }

    public Modulo criarModulo(String titulo, String descricao) {
        Modulo m = new Modulo(titulo, descricao, modulos.size() + 1);
        adicionarModulo(m);
        return m;
    }

    public void adicionarModulo(Modulo m) {
        modulos.add(m);
    }

    public void removerConteudo(Conteudo x) {
        Modulo m = buscarModuloDe(x);
        if (m != null) m.remover(x);
    }

    /** Soma das durações de todos os módulos do curso. */
    public Duration calcularCargaHoraria() {
        Duration total = Duration.ZERO;
        for (Modulo m : modulos) total = total.plus(m.calcularDuracao());
        return total;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public String getDescricao() {
        return descricao;
    }

    public String[] getLinguagensUtilizadas() {
        return linguagensUtilizadas;
    }

    public int getNivelDificuldade() {
        return nivelDificuldade;
    }
}
