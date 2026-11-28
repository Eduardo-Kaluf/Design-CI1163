package plataforma.domain;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final List<Double> VELOCIDADES_VALIDAS = Arrays.asList(0.5, 0.75, 1.0, 1.25, 1.5, 1.75, 2.0);

    protected int idAula;
    public String titulo;
    public String videoURL;
    public String duracao;
    public String transcricao;
    public String resumo;
    public boolean disponivel;
    public double velocidadeAtual;

    public Aula(int idAula, String titulo, String videoURL, String duracao,
                String transcricao, String resumo, boolean disponivel) {
        this.idAula = idAula;
        this.titulo = titulo;
        this.videoURL = videoURL;
        this.duracao = duracao;
        this.transcricao = transcricao;
        this.resumo = resumo;
        this.disponivel = disponivel;
        this.velocidadeAtual = 1.0;
    }

    public int getIdAula() {
        return idAula;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getVideoURL() {
        return videoURL;
    }

    public String getDuracao() {
        return duracao;
    }

    public String getTranscricao() {
        return transcricao;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public double getVelocidadeAtual() {
        return velocidadeAtual;
    }

    public double alterarVelocidade(double velocidade) {
        if (!VELOCIDADES_VALIDAS.contains(velocidade)) {
            throw new IllegalArgumentException("Velocidade inválida. Valores aceitos: " + VELOCIDADES_VALIDAS);
        }
        this.velocidadeAtual = velocidade;
        return this.velocidadeAtual;
    }
}
