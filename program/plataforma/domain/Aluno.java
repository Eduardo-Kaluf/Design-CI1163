package plataforma.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Aluno extends Usuario {
    private static final long serialVersionUID = 1L;

    private int idade;
    private Professor perfilProfessor;
    private final List<Progresso> progressos = new ArrayList<>();
    private final List<Anotacao> anotacoes = new ArrayList<>();
    private final List<Favorito> favoritos = new ArrayList<>();
    private final List<Certificado> certificados = new ArrayList<>();

    public Aluno(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    public Progresso obterOuCriarProgresso(Curso c) {
        Progresso p = getProgresso(c);
        if (p == null) {
            p = new Progresso(c);
            p.vincularAluno(this);
            progressos.add(p);
        }
        return p;
    }

    public Progresso getProgresso(Curso c) {
        for (Progresso p : progressos) {
            if (p.getCurso().getIdCurso() == c.getIdCurso()) return p;
        }
        return null;
    }

    public Favorito adicionarFavorito(Aula aula) {
        Favorito fav = buscarFavorito(aula);
        if (fav == null) {
            fav = new Favorito(aula, LocalDate.now());
            favoritos.add(fav);
        }
        return fav;
    }

    public Favorito buscarFavorito(Aula aula) {
        for (Favorito f : favoritos) {
            if (f.getAula().getIdAula() == aula.getIdAula()) return f;
        }
        return null;
    }

    public Anotacao adicionarAnotacao(Aula aula, String conteudo, Duration timestampMaterial) {
        Anotacao anot = new Anotacao(aula, conteudo, timestampMaterial, LocalDate.now());
        anotacoes.add(anot);
        return anot;
    }

    public void adicionarCertificado(Certificado cert) {
        certificados.add(cert);
    }

    /** Devolve o perfil de professor do aluno, criando-o no primeiro curso que ele cria. */
    public Professor ativarPerfilProfessor() {
        if (perfilProfessor == null) {
            perfilProfessor = new Professor();
        }
        return perfilProfessor;
    }

    public Professor getPerfilProfessor() {
        return perfilProfessor;
    }

    public int getIdade() {
        return idade;
    }

    public List<Progresso> getProgressos() {
        return Collections.unmodifiableList(progressos);
    }

    public List<Anotacao> getAnotacoes() {
        return Collections.unmodifiableList(anotacoes);
    }

    public List<Favorito> getFavoritos() {
        return Collections.unmodifiableList(favoritos);
    }

    public List<Certificado> getCertificados() {
        return Collections.unmodifiableList(certificados);
    }
}
