package plataforma.services;

public interface ICompiladorIntegrado {
    ResultadoExecucao compilarEExecutar(String codigoFonte, String linguagem);
    ResultadoExercicio validarSolucao(String codigoSolucao, String linguagem, String entradaTeste, String saidaEsperada);
}
