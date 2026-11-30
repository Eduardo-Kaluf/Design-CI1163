package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;

public class Favorito implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idFavorito;
    public LocalDate dataDeAdicao;
    private final Aula aula;

    public Favorito(Aula aula, LocalDate dataDeAdicao) {
        this.idFavorito = Identificador.proximo();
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
