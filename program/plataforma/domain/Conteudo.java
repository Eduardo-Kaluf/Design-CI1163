package plataforma.domain;

import java.io.Serializable;

/** Conteúdo de um módulo: Aula, Exercicio ou MaterialDeApoio. */
public interface Conteudo extends Serializable {
    String AULA = "aula";
    String EXERCICIO = "exercicio";
    String MATERIAL = "material";

    void atualizar(Dados dados);
}
