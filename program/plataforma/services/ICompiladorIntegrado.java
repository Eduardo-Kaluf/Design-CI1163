package plataforma.services;

import plataforma.domain.Exercicio;

/** Compilador Integrado (ator secundário): executa códigos e valida soluções de exercícios. */
public interface ICompiladorIntegrado {
    ResultadoExecucao compilarEExecutar(String codigo, String linguagem);

    ResultadoExercicio validarSolucao(Exercicio ex, String codigoSolucao, String linguagem);
}
