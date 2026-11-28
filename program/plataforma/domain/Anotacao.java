package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;

public class Anotacao implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idAnotacao;
    private Aula aula;
    public String conteudo;
    public String timestampMaterial;
    public LocalDate dataCriacao;

    public Anotacao(int idAnotacao, Aula aula, String conteudo, String timestampMaterial, LocalDate dataCriacao) {
        this.idAnotacao = idAnotacao;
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

    public String getTimestampMaterial() {
        return timestampMaterial;
    }
}
