package plataforma.domain;

public class Exercicio implements Conteudo {
    private static final long serialVersionUID = 1L;

    protected int idExercicio;
    public String enunciado;
    public Arquivo codigoApoio;
    public int dificuldade;
    // caso de teste usado pelo compilador integrado para validar a solução
    private String entradaTeste;
    private String saidaEsperada;

    public Exercicio(Dados dados) {
        this.idExercicio = Identificador.proximo();
        this.entradaTeste = "";
        this.saidaEsperada = "";
        atualizar(dados);
    }

    @Override
    public void atualizar(Dados dados) {
        if (dados.tem("enunciado")) enunciado = dados.get("enunciado");
        if (dados.tem("codigoApoio")) codigoApoio = new Arquivo("codigo_apoio_" + idExercicio + ".txt", dados.get("codigoApoio"));
        if (dados.tem("dificuldade")) dificuldade = dados.getInteiro("dificuldade");
        if (dados.tem("entradaTeste")) entradaTeste = dados.get("entradaTeste");
        if (dados.tem("saidaEsperada")) saidaEsperada = dados.get("saidaEsperada");
    }

    public int getIdExercicio() {
        return idExercicio;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public Arquivo getCodigoApoio() {
        return codigoApoio;
    }

    public int getDificuldade() {
        return dificuldade;
    }

    public String getEntradaTeste() {
        return entradaTeste;
    }

    public String getSaidaEsperada() {
        return saidaEsperada;
    }
}
