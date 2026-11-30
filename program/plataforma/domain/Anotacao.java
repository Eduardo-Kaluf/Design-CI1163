package plataforma.domain;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDate;

public class Anotacao implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idAnotacao;
    public String conteudo;
    public Duration timestampMaterial;
    public LocalDate dataCriacao;
    private final Aula aula;

    public Anotacao(Aula aula, String conteudo, Duration timestampMaterial, LocalDate dataCriacao) {
        this.idAnotacao = Identificador.proximo();
        this.aula = aula;
        this.conteudo = conteudo;
        this.timestampMaterial = timestampMaterial;
        this.dataCriacao = dataCriacao;
    }

    public Aula getAula() {
        return aula;
    }

    public String getConteudo() {
        return conteudo;
    }

    public Duration getTimestampMaterial() {
        return timestampMaterial;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }
}
