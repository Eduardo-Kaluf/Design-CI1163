package plataforma.cli;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import plataforma.controllers.AulaController;
import plataforma.controllers.AuthController;
import plataforma.controllers.CertificadoController;
import plataforma.controllers.CursoController;
import plataforma.controllers.StatusConclusao;
import plataforma.domain.Aluno;
import plataforma.domain.Anotacao;
import plataforma.domain.Arquivo;
import plataforma.domain.Aula;
import plataforma.domain.Certificado;
import plataforma.domain.Conteudo;
import plataforma.domain.Curso;
import plataforma.domain.Dados;
import plataforma.domain.Exercicio;
import plataforma.domain.Favorito;
import plataforma.domain.MaterialDeApoio;
import plataforma.domain.Modulo;
import plataforma.domain.Professor;
import plataforma.domain.Progresso;
import plataforma.exceptions.AutenticacaoException;
import plataforma.exceptions.RegraNegocioException;
import plataforma.repository.IRepositorioDados;
import plataforma.services.ICompiladorIntegrado;
import plataforma.services.ResultadoExecucao;
import plataforma.services.ResultadoExercicio;
import plataforma.services.ValidadorConteudo;

/** Camada de apresentação: conduz os atores pelos fluxos dos casos de uso. */
public class InterfaceCLI {
    private static final String PASTA_CERTIFICADOS = "certificados";

    private final Scanner scanner = new Scanner(System.in);
    private final IRepositorioDados repositorio;
    private final ICompiladorIntegrado compilador;
    private final AuthController authController;

    private Aluno alunoLogado;
    private CursoController cursoController;
    private AulaController aulaController;
    private CertificadoController certificadoController;

    public InterfaceCLI(IRepositorioDados repositorio, ICompiladorIntegrado compilador, AuthController authController) {
        this.repositorio = repositorio;
        this.compilador = compilador;
        this.authController = authController;
    }

    public void iniciar() {
        while (true) {
            if (alunoLogado == null) menuVisitante();
            else menuPrincipal();
        }
    }

    // ================================================================ visitante

    private void menuVisitante() {
        titulo("PLATAFORMA DE ENSINO DE PROGRAMAÇÃO");
        System.out.println("1. Realizar cadastro");
        System.out.println("2. Realizar login");
        System.out.println("0. Sair");
        switch (lerInt("> ")) {
            case 1 -> realizarCadastro();
            case 2 -> realizarLogin();
            case 0 -> sair();
            default -> System.out.println("Opção inválida.");
        }
    }

    private void realizarCadastro() {
        titulo("REALIZAR CADASTRO");
        authController.informarNome(lerTexto("Nome: "));
        while (true) {
            try {
                authController.informarEmail(lerTexto("E-mail: "));
                break;
            } catch (AutenticacaoException e) {
                erro(e.getMessage());
                if (!confirmar("Tentar outro e-mail?")) return;
            }
        }
        while (true) {
            try {
                authController.informarSenha(lerTexto("Senha (mais de 8 caracteres, com letra, número e símbolo): "));
                System.out.println("\nConta criada! Faça login para acessar a plataforma.");
                return;
            } catch (AutenticacaoException e) {
                erro(e.getMessage());
                if (!confirmar("Tentar outra senha?")) return;
            }
        }
    }

    private void realizarLogin() {
        titulo("REALIZAR LOGIN");
        System.out.println("(conta de exemplo: aluno@ufpr.br / Senha@1234)");
        authController.informarEmailLogin(lerTexto("E-mail: "));
        while (true) {
            try {
                Aluno aluno = authController.autenticar(lerTexto("Senha: "));
                iniciarSessao(aluno);
                System.out.println("\nBem-vindo(a), " + aluno.getNome() + "!");
                return;
            } catch (AutenticacaoException e) {
                erro(e.getMessage());
                if (!confirmar("Tentar novamente?")) return;
                if (e.getPassoRetorno() == 1) authController.informarEmailLogin(lerTexto("E-mail: "));
            }
        }
    }

    private void iniciarSessao(Aluno aluno) {
        alunoLogado = aluno;
        cursoController = new CursoController(repositorio, new ValidadorConteudo(), aluno);
        aulaController = new AulaController(repositorio, compilador, aluno);
        certificadoController = new CertificadoController(repositorio, aluno);
    }

    // ================================================================ menu principal

    private void menuPrincipal() {
        boolean professor = alunoLogado.getPerfilProfessor() != null;
        titulo("MENU PRINCIPAL — " + alunoLogado.getNome() + (professor ? " (aluno e professor)" : " (aluno)"));
        System.out.println("1. Realizar aula interativa");
        System.out.println("2. Criar curso");
        System.out.println("3. Gerenciar conteúdo dos meus cursos");
        System.out.println("4. Emitir certificado de conclusão");
        System.out.println("5. Meu progresso, anotações e favoritos");
        System.out.println("9. Sair da conta");
        System.out.println("0. Encerrar");
        try {
            switch (lerInt("> ")) {
                case 1 -> realizarAulaInterativa();
                case 2 -> criarCurso();
                case 3 -> gerenciarConteudo();
                case 4 -> emitirCertificado(null);
                case 5 -> exibirPainel();
                case 9 -> alunoLogado = null;
                case 0 -> sair();
                default -> System.out.println("Opção inválida.");
            }
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    }

    // ================================================================ Realizar Aula Interativa

    private void realizarAulaInterativa() {
        titulo("CURSOS DISPONÍVEIS");
        for (Curso c : aulaController.listarCursos()) {
            Progresso p = alunoLogado.getProgresso(c);
            System.out.printf("[%d] %s | %s | progresso: %.1f%%%n", c.getIdCurso(), c.getTitulo(),
                String.join(", ", c.getLinguagensUtilizadas()), p == null ? 0f : p.getPercentualConcluido());
        }
        int idCurso = lerInt("\nID do curso: ");
        List<Modulo> modulos = aulaController.selecionarCurso(idCurso);
        exibirModulos(modulos);

        Aula aula = aulaController.selecionarAula(lerInt("\nID da aula: "));
        Modulo moduloDaAula = modulos.stream().filter(m -> m.getAulas().contains(aula)).findFirst().orElseThrow();

        while (true) {
            titulo("AULA: " + aula.getTitulo());
            System.out.println("Vídeo: " + aula.getVideoURL() + " (" + Dados.formatarTempo(aula.getDuracao()) + ")");
            System.out.println("Resumo: " + aula.getResumo());
            System.out.println("\n1. Ver transcrição");
            System.out.println("2. Executar código no compilador integrado");
            System.out.println("3. Resolver exercício");
            System.out.println("4. Favoritar aula");
            System.out.println("5. Fazer anotação");
            System.out.println("6. Marcar aula como concluída");
            System.out.println("0. Voltar");
            try {
                switch (lerInt("> ")) {
                    case 1 -> System.out.println("\n" + aula.getTranscricao());
                    case 2 -> executarCodigo();
                    case 3 -> resolverExercicio(moduloDaAula);
                    case 4 -> {
                        Favorito fav = aulaController.favoritarAula();
                        System.out.println("Aula nos favoritos desde " + fav.getDataDeAdicao() + ".");
                    }
                    case 5 -> {
                        String instante = lerTexto("Instante do vídeo (mm:ss): ");
                        String texto = lerTexto("Anotação: ");
                        aulaController.criarAnotacao(texto, Dados.lerTempo(instante));
                        System.out.println("Anotação salva.");
                    }
                    case 6 -> {
                        concluirAula(idCurso);
                        return;
                    }
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException e) {
                erro(e.getMessage());
            }
        }
    }

    private void executarCodigo() {
        String linguagem = lerTexto("Linguagem (python, c ou java): ");
        ResultadoExecucao res = aulaController.executarCodigo(lerCodigo(), linguagem);
        if (res.isSucesso()) System.out.println("\n[SAÍDA]\n" + res.getSaida());
        else System.out.println("\n[E1 - ERRO NA EXECUÇÃO]\n" + res.getMensagemErro());
    }

    private void resolverExercicio(Modulo modulo) {
        if (modulo.getExercicios().isEmpty()) {
            System.out.println("Não há exercícios neste módulo.");
            return;
        }
        for (Exercicio ex : modulo.getExercicios()) {
            System.out.println("\n[" + ex.getIdExercicio() + "] " + ex.getEnunciado());
            if (ex.getCodigoApoio() != null) System.out.println("Código de apoio:\n" + ex.getCodigoApoio().getTexto());
        }
        int idExercicio = lerInt("\nID do exercício: ");
        String linguagem = lerTexto("Linguagem (python, c ou java): ");
        ResultadoExercicio res = aulaController.resolverExercicio(idExercicio, lerCodigo(), linguagem);
        System.out.println("\n[" + (res.isAprovado() ? "APROVADO" : "E2 - REPROVADO") + "] " + res.getFeedback());
    }

    private void concluirAula(int idCurso) {
        StatusConclusao status = aulaController.concluirAula();
        System.out.printf("%nAula concluída! Progresso no curso: %.1f%%%n", status.getPercentualConcluido());
        if (status.isCursoConcluido() && confirmar("Curso concluído! Deseja emitir o certificado agora?")) {
            emitirCertificado(idCurso); // A3: ponto de extensão para Emitir Certificado de Conclusão
        }
    }

    // ================================================================ Criação de Curso

    private void criarCurso() {
        titulo("CRIAR CURSO");
        String titulo = lerTexto("Título: ");
        String descricao = lerTexto("Descrição: ");
        String[] linguagens = Arrays.stream(lerTexto("Linguagens (separadas por vírgula): ").split(","))
            .map(String::trim).toArray(String[]::new);
        int nivel = lerInt("Nível de dificuldade (1 a 5): ");
        try {
            Curso c = cursoController.criarCurso(titulo, descricao, linguagens, nivel);
            System.out.println("\nCurso [" + c.getIdCurso() + "] criado. Você é o professor dele.");
            if (confirmar("Adicionar conteúdo agora?")) {
                gerenciarCurso(c.getIdCurso()); // passo 3: Gerenciar Conteúdo do Curso
            }
        } catch (RegraNegocioException e) {
            erro(e.getMessage());
        }
    }

    // ================================================================ Gerenciar Conteúdo do Curso

    private void gerenciarConteudo() {
        Professor prof = alunoLogado.getPerfilProfessor();
        if (prof == null || prof.getCursosCoordenados().isEmpty()) {
            System.out.println("Você ainda não criou nenhum curso.");
            return;
        }
        titulo("MEUS CURSOS");
        for (Curso c : prof.getCursosCoordenados()) {
            System.out.println("[" + c.getIdCurso() + "] " + c.getTitulo());
        }
        int idCurso = lerInt("ID do curso: ");
        // pré-condição do caso de uso: só o criador acessa o painel do curso
        if (prof.getCursosCoordenados().stream().noneMatch(c -> c.getIdCurso() == idCurso)) {
            erro("Você só pode gerenciar os cursos que criou.");
            return;
        }
        gerenciarCurso(idCurso);
    }

    private void gerenciarCurso(int idCurso) {
        while (true) {
            List<Modulo> modulos = cursoController.acessarPainelCurso(idCurso);
            titulo("PAINEL DO CURSO");
            exibirModulos(modulos);
            System.out.println("\n1. Editar conteúdo");
            System.out.println("2. Remover conteúdo");
            System.out.println("3. Adicionar conteúdo");
            System.out.println("0. Voltar");
            try {
                switch (lerInt("> ")) {
                    case 1 -> editarConteudo();
                    case 2 -> {
                        String tipo = lerTipo();
                        cursoController.removerConteudo(lerInt("ID do conteúdo: "), tipo);
                        System.out.println("Conteúdo removido.");
                    }
                    case 3 -> adicionarConteudo(modulos);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RegraNegocioException | IllegalArgumentException e) {
                erro(e.getMessage());
            }
        }
    }

    private void editarConteudo() throws RegraNegocioException {
        String tipo = lerTipo();
        Conteudo x = cursoController.selecionarConteudo(lerInt("ID do conteúdo: "), tipo);
        System.out.println("Deixe em branco para manter o valor atual.");
        Dados novosDados = new Dados();
        for (String[] campo : camposDe(tipo)) {
            String valor = lerTexto(campo[1] + " [" + valorAtual(x, campo[0]) + "]: ");
            if (!valor.isBlank()) novosDados.com(campo[0], valor);
        }
        cursoController.editarConteudo(novosDados);
        System.out.println("Conteúdo atualizado.");
    }

    private void adicionarConteudo(List<Modulo> modulos) throws RegraNegocioException {
        int idModulo;
        if (modulos.isEmpty() || confirmar("Criar um novo módulo?")) {
            Modulo m = cursoController.criarModulo(lerTexto("Título do módulo: "), lerTexto("Descrição do módulo: "));
            System.out.println("Módulo [" + m.getIdModulo() + "] criado.");
            idModulo = m.getIdModulo();
        } else {
            idModulo = lerInt("ID do módulo: ");
        }
        String tipo = lerTipo();
        Dados dados = new Dados();
        for (String[] campo : camposDe(tipo)) {
            dados.com(campo[0], lerTexto(campo[1] + ": ").replace("\\n", "\n"));
        }
        Conteudo x = cursoController.adicionarConteudo(idModulo, tipo, dados);
        System.out.println("Conteúdo [" + idDe(x) + "] adicionado.");
    }

    private static String[][] camposDe(String tipo) {
        return switch (tipo) {
            case Conteudo.AULA -> new String[][] {{"titulo", "Título"}, {"videoURL", "URL do vídeo"},
                {"duracao", "Duração (mm:ss)"}, {"transcricao", "Transcrição"}, {"resumo", "Resumo"}};
            case Conteudo.EXERCICIO -> new String[][] {{"enunciado", "Enunciado"},
                {"codigoApoio", "Código de apoio (use \\n para quebrar linha)"}, {"dificuldade", "Dificuldade (1 a 5)"},
                {"entradaTeste", "Entrada de teste (use \\n)"}, {"saidaEsperada", "Saída esperada"}};
            default -> new String[][] {{"nomeArquivo", "Nome do arquivo"}, {"urlDownload", "URL de download"},
                {"tipoArquivo", "Tipo do arquivo (PDF, ZIP...)"}};
        };
    }

    private static String valorAtual(Conteudo x, String campo) {
        if (x instanceof Aula a) {
            return switch (campo) {
                case "titulo" -> a.getTitulo();
                case "videoURL" -> a.getVideoURL();
                case "duracao" -> Dados.formatarTempo(a.getDuracao());
                case "transcricao" -> a.getTranscricao();
                default -> a.getResumo();
            };
        }
        if (x instanceof Exercicio e) {
            return switch (campo) {
                case "enunciado" -> e.getEnunciado();
                case "codigoApoio" -> e.getCodigoApoio() == null ? "" : e.getCodigoApoio().getTexto().replace("\n", "\\n");
                case "dificuldade" -> String.valueOf(e.getDificuldade());
                case "entradaTeste" -> e.getEntradaTeste().replace("\n", "\\n");
                default -> e.getSaidaEsperada();
            };
        }
        MaterialDeApoio m = (MaterialDeApoio) x;
        return switch (campo) {
            case "nomeArquivo" -> m.getNomeArquivo();
            case "urlDownload" -> m.getUrlDownload();
            default -> m.getTipoArquivo();
        };
    }

    private static int idDe(Conteudo x) {
        if (x instanceof Aula a) return a.getIdAula();
        if (x instanceof Exercicio e) return e.getIdExercicio();
        return ((MaterialDeApoio) x).getIdMaterial();
    }

    // ================================================================ Emitir Certificado de Conclusão

    private void emitirCertificado(Integer idCursoAtual) {
        int idCurso;
        if (idCursoAtual != null) {
            idCurso = idCursoAtual;
        } else {
            titulo("EMITIR CERTIFICADO");
            if (alunoLogado.getProgressos().isEmpty()) {
                System.out.println("Você ainda não iniciou nenhum curso.");
                return;
            }
            for (Progresso p : alunoLogado.getProgressos()) {
                System.out.printf("[%d] %s | progresso: %.1f%%%n", p.getCurso().getIdCurso(), p.getCurso().getTitulo(),
                    p.getPercentualConcluido());
            }
            idCurso = lerInt("ID do curso: ");
        }
        Progresso p = certificadoController.consultarProgressoCurso(idCurso);
        System.out.printf("Progresso em '%s': %.1f%%%n", p.getCurso().getTitulo(), p.getPercentualConcluido());
        try {
            Certificado cert = certificadoController.emitirCertificado();
            System.out.println("\nCertificado emitido. Código de validação: " + cert.getTokenValidacao());
            Arquivo pdf = certificadoController.baixarCertificado();
            File pasta = new File(PASTA_CERTIFICADOS);
            pasta.mkdirs();
            File destino = new File(pasta, pdf.getNome());
            Files.write(destino.toPath(), pdf.getConteudo());
            System.out.println("Arquivo salvo em " + destino.getPath());
        } catch (RegraNegocioException e) {
            erro(e.getMessage());
        } catch (IOException e) {
            erro("Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    // ================================================================ painel do aluno

    private void exibirPainel() {
        titulo("MEU PROGRESSO");
        for (Progresso p : alunoLogado.getProgressos()) {
            System.out.printf("  %s: %.1f%% (%d aulas e %d exercícios concluídos)%n", p.getCurso().getTitulo(),
                p.getPercentualConcluido(), p.getAulasConcluidas(), p.getExerciciosResolvidos());
        }
        System.out.println("\nANOTAÇÕES");
        for (Anotacao a : alunoLogado.getAnotacoes()) {
            System.out.println("  [" + a.getAula().getTitulo() + " @ " + Dados.formatarTempo(a.getTimestampMaterial())
                + "] " + a.getConteudo());
        }
        System.out.println("\nFAVORITOS");
        for (Favorito f : alunoLogado.getFavoritos()) {
            System.out.println("  " + f.getAula().getTitulo() + " (desde " + f.getDataDeAdicao() + ")");
        }
        System.out.println("\nCERTIFICADOS");
        for (Certificado c : alunoLogado.getCertificados()) {
            System.out.println("  " + c.getCurso().getTitulo() + " — código " + c.getTokenValidacao()
                + " (" + c.getDataEmissao() + ")");
        }
    }

    // ================================================================ auxiliares de entrada e saída

    private void exibirModulos(List<Modulo> modulos) {
        if (modulos.isEmpty()) System.out.println("(curso sem conteúdo)");
        for (Modulo m : modulos) {
            System.out.println("\nMódulo [" + m.getIdModulo() + "] " + m.getOrdemNoCurso() + ". " + m.getTitulo());
            for (Aula a : m.getAulas()) {
                System.out.println("  Aula [" + a.getIdAula() + "] " + a.getTitulo()
                    + " (" + Dados.formatarTempo(a.getDuracao()) + ")");
            }
            for (Exercicio e : m.getExercicios()) {
                System.out.println("  Exercício [" + e.getIdExercicio() + "] " + e.getEnunciado());
            }
            for (MaterialDeApoio mat : m.getMateriais()) {
                System.out.println("  Material [" + mat.getIdMaterial() + "] " + mat.getNomeArquivo()
                    + " (" + mat.getUrlDownload() + ")");
            }
        }
    }

    private String lerTipo() {
        while (true) {
            String tipo = lerTexto("Tipo (aula, exercicio ou material): ").toLowerCase();
            if (tipo.equals(Conteudo.AULA) || tipo.equals(Conteudo.EXERCICIO) || tipo.equals(Conteudo.MATERIAL)) {
                return tipo;
            }
            System.out.println("Tipo inválido.");
        }
    }

    private String lerCodigo() {
        System.out.println("Digite o código e termine com uma linha contendo apenas FIM:");
        StringBuilder sb = new StringBuilder();
        while (true) {
            String linha = proximaLinha();
            if (linha.trim().equals("FIM")) return sb.toString();
            sb.append(linha).append('\n');
        }
    }

    private int lerInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private String lerTexto(String prompt) {
        System.out.print(prompt);
        return proximaLinha().trim();
    }

    private boolean confirmar(String pergunta) {
        return lerTexto(pergunta + " (s/n): ").equalsIgnoreCase("s");
    }

    private String proximaLinha() {
        if (!scanner.hasNextLine()) sair();
        return scanner.nextLine();
    }

    private static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }

    private static void erro(String mensagem) {
        System.out.println("[ERRO] " + mensagem);
    }

    private static void sair() {
        System.out.println("Até logo!");
        System.exit(0);
    }
}
