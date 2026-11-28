package plataforma.domain;

import java.io.Serializable;

public class Exercicio implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idExercicio;
    public String enunciado;
    public String codigoApoio;
    public int dificuldade;
    private String entradaTeste;
    private String saidaEsperada;

    public Exercicio(int idExercicio, String enunciado, String codigoApoio,
                     int dificuldade, String entradaTeste, String saidaEsperada) {
        this.idExercicio = idExercicio;
        this.enunciado = enunciado;
        this.codigoApoio = codigoApoio;
        this.dificuldade = dificuldade;
        this.entradaTeste = entradaTeste;
        this.saidaEsperada = saidaEsperada;
    }

    public int getIdExercicio() {
        return idExercicio;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public String getCodigoApoio() {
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
