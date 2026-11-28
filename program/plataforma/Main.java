package plataforma;

import plataforma.cli.InterfaceCLI;
import plataforma.controllers.PlataformaFacade;
import plataforma.repository.IRepositorioDados;
import plataforma.repository.RepositorioArquivo;
import plataforma.services.CompiladorIntegradoImpl;
import plataforma.services.ServicoAutenticacaoImpl;

public class Main {
    public static void main(String[] args) {
        IRepositorioDados repo = new RepositorioArquivo("dados_plataforma.dat");
        PlataformaFacade facade = new PlataformaFacade(
            repo,
            new ServicoAutenticacaoImpl(),
            new CompiladorIntegradoImpl(5),
            "certificados"
        );
        InterfaceCLI cli = new InterfaceCLI(facade);
        cli.iniciar();
    }
}
