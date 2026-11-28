package plataforma.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Aluno extends Usuario {
    private static final long serialVersionUID = 1L;

    private int idade;
    private boolean ehProfessor;
    public String especialidade;
    public String biografiaProfissional;

    private Map<Integer, Progresso> progressos;
    private List<Anotacao> anotacoes;
    private List<Favorito> favoritos;

    public Aluno(int idDoUsuario, String nome, String email, String senha, LocalDate dataCadastro, int idade) {
        super(idDoUsuario, nome, email, senha, dataCadastro);
        this.idade = idade;
        this.ehProfessor = false;
        this.especialidade = "";
        this.biografiaProfissional = "";
        this.progressos = new HashMap<>();
        this.anotacoes = new ArrayList<>();
        this.favoritos = new ArrayList<>();
    }

    public int getIdade() {
        return idade;
    }

    public boolean isProfessor() {
        return ehProfessor;
    }

    public void promoverAProfessor(String especialidade, String biografia) {
        this.ehProfessor = true;
        if (especialidade != null && !especialidade.isEmpty()) {
            this.especialidade = especialidade;
        }
        if (biografia != null && !biografia.isEmpty()) {
            this.biografiaProfissional = biografia;
        }
    }

    public Progresso obterOuCriarProgresso(int idCurso) {
        return progressos.computeIfAbsent(idCurso, k -> new Progresso());
    }

    public Progresso getProgresso(int idCurso) {
        return progressos.get(idCurso);
    }

    public Map<Integer, Progresso> getTodosProgressos() {
        return progressos;
    }

    public Favorito adicionarFavorito(Aula aula) {
        for (Favorito f : favoritos) {
            if (f.getAula().getIdAula() == aula.getIdAula()) {
                return f;
            }
        }
        Favorito novo = new Favorito(favoritos.size() + 1, aula, LocalDate.now());
        favoritos.add(novo);
        return novo;
    }

    public Anotacao adicionarAnotacao(Aula aula, String conteudo, String timestamp) {
        Anotacao nova = new Anotacao(anotacoes.size() + 1, aula, conteudo, timestamp, LocalDate.now());
        anotacoes.add(nova);
        return nova;
    }

    public List<Anotacao> getAnotacoes() {
        return anotacoes;
    }

    public List<Favorito> getFavoritos() {
        return favoritos;
    }
}
