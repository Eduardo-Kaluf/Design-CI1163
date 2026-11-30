package plataforma;

import plataforma.cli.InterfaceCLI;
import plataforma.controllers.AuthController;
import plataforma.repository.IRepositorioDados;
import plataforma.repository.RepositorioArquivo;
import plataforma.services.CompiladorIntegradoImpl;
import plataforma.services.ServicoAutenticacaoImpl;

public class Main {
    public static void main(String[] args) {
        IRepositorioDados repositorio = new RepositorioArquivo("dados_plataforma.dat");
        AuthController authController = new AuthController(new ServicoAutenticacaoImpl(repositorio));
        new InterfaceCLI(repositorio, new CompiladorIntegradoImpl(5), authController).iniciar();
    }
}
