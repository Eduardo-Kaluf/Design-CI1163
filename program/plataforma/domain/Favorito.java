package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;

public class Favorito implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idFavorito;
    private Aula aula;
    public LocalDate dataDeAdicao;

    public Favorito(int idFavorito, Aula aula, LocalDate dataDeAdicao) {
        this.idFavorito = idFavorito;
        this.aula = aula;
        this.dataDeAdicao = dataDeAdicao;
    }

    public Aula getAula() {
        return aula;
    }

    public LocalDate getDataDeAdicao() {
        return dataDeAdicao;
    }
}
