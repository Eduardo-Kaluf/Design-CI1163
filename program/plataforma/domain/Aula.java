package plataforma.domain;

import java.time.Duration;

public class Aula implements Conteudo {
    private static final long serialVersionUID = 1L;

    protected int idAula;
    public String titulo;
    public String videoURL;
    public Duration duracao;
    public String transcricao;
    public String resumo;

    public Aula(Dados dados) {
        this.idAula = Identificador.proximo();
        this.duracao = Duration.ZERO;
        atualizar(dados);
    }

    @Override
    public void atualizar(Dados dados) {
        if (dados.tem("titulo")) titulo = dados.get("titulo");
        if (dados.tem("videoURL")) videoURL = dados.get("videoURL");
        if (dados.tem("duracao")) duracao = dados.getTempo("duracao");
        if (dados.tem("transcricao")) transcricao = dados.get("transcricao");
        if (dados.tem("resumo")) resumo = dados.get("resumo");
    }

    public int getIdAula() {
        return idAula;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getVideoURL() {
        return videoURL;
    }

    public Duration getDuracao() {
        return duracao;
    }

    public String getTranscricao() {
        return transcricao;
    }

    public String getResumo() {
        return resumo;
    }
}
