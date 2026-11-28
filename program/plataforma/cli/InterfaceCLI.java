package plataforma.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import plataforma.controllers.PlataformaFacade;
import plataforma.controllers.StatusConclusao;
import plataforma.domain.*;
import plataforma.exceptions.*;
import plataforma.services.ResultadoExecucao;
import plataforma.services.ResultadoExercicio;

public class InterfaceCLI {
    private final PlataformaFacade facade;
    private final Scanner scanner;
    private Aluno usuarioLogado;

    public InterfaceCLI(PlataformaFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
        this.usuarioLogado = null;
    }

    private int lerInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("[AVISO] Digite um número inteiro válido.");
            }
        }
    }

    private double lerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.println("[AVISO] Digite um número decimal válido (ex: 1.5).");
            }
        }
    }

    private String lerBlocoCodigo() {
        System.out.println("Digite o código (escreva 'FIM' sozinho em uma linha para executar):");
        StringBuilder sb = new StringBuilder();
        while (true) {
            String linha = scanner.nextLine();
            if (linha.trim().equals("FIM")) {
                break;
            }
            sb.append(linha).append("\n");
        }
        return sb.toString();
    }

    public void iniciar() {
        while (true) {
            if (usuarioLogado == null) {
                exibirMenuVisitante();
            } else {
                exibirMenuPrincipal();
            }
        }
    }

    private void exibirMenuVisitante() {
        System.out.println("\n==============================================");
        System.out.println(" PLATAFORMA DE ENSINO DE PROGRAMAÇÃO (VISITANTE)");
        System.out.println("==============================================");
        System.out.println("1. Realizar cadastro (UC 1.2)");
        System.out.println("2. Realizar login (UC 1.3)");
        System.out.println("3. Validar certificado por código público (UC 1.7 A1)");
        System.out.println("0. Sair");
        int op = lerInt("> ");

        switch (op) {
            case 1:
                fluxoCadastro();
                break;
            case 2:
                fluxoLogin();
                break;
            case 3:
                System.out.print("Código de validação do certificado: ");
                String token = scanner.nextLine();
                Certificado c = facade.validarCertificadoPublico(token);
                if (c != null) {
                    System.out.println("\n[CERTIFICADO AUTÊNTICO]");
                    System.out.println("Aluno: " + c.getNomeAluno() + " | Curso: " + c.getTituloCurso()
                            + " | Carga: " + c.getCargaHoraria() + " | Emissão: " + c.getDataEmissao());
                } else {
                    System.out.println("\n[INVÁLIDO] Certificado não encontrado.");
                }
                break;
            case 0:
                System.out.println("Encerrando sistema...");
                System.exit(0);
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private void fluxoCadastro() {
        System.out.println("\n--- REALIZAR CADASTRO (UC 1.2) ---");
        System.out.print("Nome completo: ");
        String nome = scanner.nextLine();
        int idade = lerInt("Idade: ");
        while (true) {
            System.out.print("E-mail: ");
            String email = scanner.nextLine();
            System.out.print("Senha (>8 chars, letra, número e símbolo): ");
            String senha = scanner.nextLine();
            try {
                Aluno novo = facade.cadastrar(nome, email, senha, idade);
                System.out.println("\nCadastro realizado para " + novo.getNome() + "! Faça login para acessar.");
                return;
            } catch (AutenticacaoException e) {
                System.out.println("\n[ERRO] " + e.getMessage());
                System.out.print("Tentar novamente? (s/n): ");
                if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
                    return;
                }
            }
        }
    }

    private void fluxoLogin() {
        System.out.println("\n--- REALIZAR LOGIN (UC 1.3) ---");
        System.out.println("(Conta de teste: aluno@ufpr.br / Senha@1234)");
        System.out.print("E-mail: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        try {
            usuarioLogado = facade.login(email, senha);
            System.out.println("\nBem-vindo(a), " + usuarioLogado.getNome() + "!");
        } catch (AutenticacaoException e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    private void exibirMenuPrincipal() {
        String papel = usuarioLogado.isProfessor() ? "Aluno / Professor" : "Aluno";
        System.out.println("\n==============================================");
        System.out.println(" MENU PRINCIPAL — " + usuarioLogado.getNome() + " (" + papel + ")");
        System.out.println("==============================================");
        System.out.println("1. Realizar Aula Interativa (UC 1.6)");
        System.out.println("2. Criar Curso (UC 1.4)");
        System.out.println("3. Gerenciar Conteúdo de Curso (UC 1.5)");
        System.out.println("4. Emitir Certificado de Conclusão (UC 1.7)");
        System.out.println("5. Meu Progresso, Anotações e Favoritos");
        System.out.println("9. Logout");
        System.out.println("0. Sair");
        int op = lerInt("> ");

        switch (op) {
            case 1:
                fluxoAulaInterativa();
                break;
            case 2:
                fluxoCriarCurso();
                break;
            case 3:
                fluxoGerenciarCurso();
                break;
            case 4:
                fluxoEmitirCertificado();
                break;
            case 5:
                exibirPainelAluno();
                break;
            case 9:
                usuarioLogado = null;
                System.out.println("Logout realizado.");
                break;
            case 0:
                System.exit(0);
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private void fluxoCriarCurso() {
        System.out.println("\n--- CRIAÇÃO DE CURSO (UC 1.4) ---");
        System.out.print("Título do curso: ");
        String titulo = scanner.nextLine();
        System.out.print("Descrição: ");
        String desc = scanner.nextLine();
        System.out.print("Linguagens (separadas por vírgula): ");
        List<String> langs = Arrays.asList(scanner.nextLine().split(","));
        int nivel = lerInt("Nível de dificuldade (1 a 5): ");
        System.out.print("Carga horária (ex: 12h): ");
        String carga = scanner.nextLine();

        try {
            Curso curso = facade.criarCurso(usuarioLogado, titulo, desc, langs, nivel, carga);
            System.out.println("\nCurso [" + curso.getIdCurso() + "] '" + curso.getTitulo() + "' criado! Você é o professor.");
            System.out.print("Deseja adicionar conteúdo agora (UC 1.5)? (s/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                gerenciarCursoEspecifico(curso.getIdCurso());
            }
            if (!curso.temConteudo()) {
                System.out.println("\n[AVISO RN01] O curso está vazio e será removido em 7 dias se permanecer sem conteúdo.");
            }
        } catch (RegraNegocioException e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        }
    }

    private void fluxoGerenciarCurso() {
        System.out.println("\n--- CURSOS CADASTRADOS ---");
        for (Curso c : facade.listarCursosDisponiveis()) {
            String dono = c.getIdProfessor() == usuarioLogado.getIdDoUsuario() ? " [SEU CURSO]" : "";
            System.out.println("[" + c.getIdCurso() + "] " + c.getTitulo() + dono);
        }
        int idCurso = lerInt("ID do curso para gerenciar: ");
        gerenciarCursoEspecifico(idCurso);
    }

    private void gerenciarCursoEspecifico(int idCurso) {
        Curso curso;
        try {
            curso = facade.selecionarCurso(idCurso);
        } catch (RegraNegocioException e) {
            System.out.println("[ERRO] " + e.getMessage());
            return;
        }
        if (curso.getIdProfessor() != usuarioLogado.getIdDoUsuario()) {
            System.out.println("[ERRO RN01] Apenas o criador do curso pode gerenciar seu conteúdo.");
            return;
        }

        while (true) {
            System.out.println("\n--- GERENCIANDO CURSO: " + curso.getTitulo() + " ---");
            for (Modulo m : curso.getModulos()) {
                System.out.println("  Módulo [" + m.getIdModulo() + "] " + m.getTitulo());
                for (Aula a : m.getAulas()) {
                    System.out.println("    * Aula [" + a.getIdAula() + "]: " + a.getTitulo());
                }
            }
            System.out.println("\n1. Adicionar Módulo");
            System.out.println("2. Adicionar Aula");
            System.out.println("3. Adicionar Exercício");
            System.out.println("4. Adicionar Material de Apoio");
            System.out.println("5. Editar Aula");
            System.out.println("6. Remover Aula (com confirmação - A1)");
            System.out.println("0. Voltar");
            int op = lerInt("> ");

            try {
                if (op == 1) {
                    System.out.print("Título do módulo: ");
                    String t = scanner.nextLine();
                    System.out.print("Descrição: ");
                    String d = scanner.nextLine();
                    facade.adicionarModulo(usuarioLogado, idCurso, t, d);
                    System.out.println("Módulo adicionado.");
                } else if (op == 2) {
                    int idMod = lerInt("ID do módulo: ");
                    System.out.print("Título da aula: ");
                    String t = scanner.nextLine();
                    System.out.print("URL do vídeo: ");
                    String url = scanner.nextLine();
                    System.out.print("Duração (ex: 10:00): ");
                    String dur = scanner.nextLine();
                    System.out.print("Transcrição: ");
                    String tr = scanner.nextLine();
                    System.out.print("Resumo: ");
                    String res = scanner.nextLine();
                    facade.adicionarAula(usuarioLogado, idCurso, idMod, t, url, dur, tr, res);
                    System.out.println("Aula validada e publicada!");
                } else if (op == 3) {
                    int idMod = lerInt("ID do módulo: ");
                    System.out.print("Enunciado: ");
                    String en = scanner.nextLine();
                    System.out.print("Código de apoio: ");
                    String ap = scanner.nextLine();
                    int dif = lerInt("Dificuldade (1-5): ");
                    System.out.print("Entrada de teste (use \\n para quebra): ");
                    String ent = scanner.nextLine().replace("\\n", "\n");
                    System.out.print("Saída esperada: ");
                    String sai = scanner.nextLine();
                    facade.adicionarExercicio(usuarioLogado, idCurso, idMod, en, ap, dif, ent, sai);
                    System.out.println("Exercício adicionado!");
                } else if (op == 4) {
                    int idMod = lerInt("ID do módulo: ");
                    System.out.print("Nome do arquivo (ex: apostila.pdf): ");
                    String arq = scanner.nextLine();
                    System.out.print("Tipo (PDF/ZIP): ");
                    String tipo = scanner.nextLine();
                    facade.adicionarMaterial(usuarioLogado, idCurso, idMod, arq, tipo);
                    System.out.println("Material de apoio adicionado!");
                } else if (op == 5) {
                    int idAula = lerInt("ID da aula a editar: ");
                    System.out.print("Novo título: ");
                    String nt = scanner.nextLine();
                    System.out.print("Novo resumo: ");
                    String nr = scanner.nextLine();
                    facade.editarAula(usuarioLogado, idCurso, idAula, nt, nr);
                    System.out.println("Aula editada sem corromper progresso (RN03).");
                } else if (op == 6) {
                    int idAula = lerInt("ID da aula a remover: ");
                    System.out.print("Confirma remoção da aula? (s/n): ");
                    if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                        facade.removerAula(usuarioLogado, idCurso, idAula);
                        System.out.println("Aula removida e progresso recalculado (RN03).");
                    }
                } else if (op == 0) {
                    break;
                }
            } catch (RegraNegocioException e) {
                System.out.println("\n[ERRO] " + e.getMessage());
            }
        }
    }

    private void fluxoAulaInterativa() {
        System.out.println("\n--- CURSOS DISPONÍVEIS (UC 1.6) ---");
        for (Curso c : facade.listarCursosDisponiveis()) {
            Progresso p = usuarioLogado.getProgresso(c.getIdCurso());
            double pct = p != null ? p.getPercentualConcluido() : 0.0;
            System.out.printf("[%d] %s | Linguagens: %s | Progresso: %.1f%%%n",
                    c.getIdCurso(), c.getTitulo(), c.getLinguagensUtilizadas(), pct);
        }

        int idCurso = lerInt("\nSelecione o ID do curso: ");
        Curso curso;
        try {
            curso = facade.selecionarCurso(idCurso);
        } catch (RegraNegocioException e) {
            System.out.println("[ERRO] " + e.getMessage());
            return;
        }

        System.out.println("\n=== " + curso.getTitulo() + " ===");
        for (Modulo m : curso.getModulos()) {
            System.out.println("\nMódulo " + m.getOrdemNoCurso() + ": " + m.getTitulo());
            for (Aula a : m.getAulas()) {
                String status = a.isDisponivel() ? "Disponível" : "Indisponível";
                System.out.println("  - Aula [" + a.getIdAula() + "]: " + a.getTitulo() + " (" + a.getDuracao() + ") [" + status + "]");
            }
            for (Exercicio e : m.getExercicios()) {
                System.out.println("  - Exercício [" + e.getIdExercicio() + "]: " + e.getEnunciado());
            }
            for (MaterialDeApoio mat : m.getMateriais()) {
                System.out.println("  - Material [" + mat.getIdMaterial() + "]: " + mat.getNomeArquivo() + " (" + mat.getUrlDownload() + ")");
            }
        }

        int idAula = lerInt("\nSelecione o ID da aula: ");
        Aula aula;
        try {
            aula = facade.selecionarAula(usuarioLogado, idCurso, idAula);
        } catch (AulaIndisponivelException | RegraNegocioException e) {
            System.out.println("\n[ERRO] " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n--- AULA INTERATIVA: " + aula.getTitulo() + " (Velocidade: " + aula.getVelocidadeAtual() + "x) ---");
            System.out.println("Vídeo (simulado): " + aula.getVideoURL() + " | Duração: " + aula.getDuracao());
            System.out.println("Resumo: " + aula.getResumo());
            System.out.println("\n1. Ver transcrição");
            System.out.println("2. Ajustar velocidade do vídeo (A3)");
            System.out.println("3. Favoritar aula (A1)");
            System.out.println("4. Fazer anotação vinculada à aula (A2 / RN03)");
            System.out.println("5. Executar código no Compilador Integrado (Passo 6 / E1 / RN04)");
            System.out.println("6. Resolver exercício proposto (Passo 7)");
            System.out.println("7. Marcar aula como concluída (Passo 8 / RN01 / RN02)");
            System.out.println("0. Voltar ao menu principal");
            int op = lerInt("> ");

            try {
                if (op == 1) {
                    System.out.println("\n[Transcrição]\n" + aula.getTranscricao());
                } else if (op == 2) {
                    double vel = lerDouble("Nova velocidade (0.5, 0.75, 1.0, 1.25, 1.5, 1.75, 2.0): ");
                    facade.ajustarVelocidadeVideo(idCurso, idAula, vel);
                    System.out.println("Velocidade ajustada para " + vel + "x.");
                } else if (op == 3) {
                    facade.favoritarAula(usuarioLogado, idCurso, idAula);
                    System.out.println("Aula adicionada aos favoritos!");
                } else if (op == 4) {
                    System.out.print("Timestamp no vídeo (ex: 04:15): ");
                    String ts = scanner.nextLine();
                    System.out.print("Texto da anotação: ");
                    String txt = scanner.nextLine();
                    facade.criarAnotacao(usuarioLogado, idCurso, idAula, txt, ts);
                    System.out.println("Anotação salva e vinculada à aula!");
                } else if (op == 5) {
                    System.out.print("Linguagem (python / c / java): ");
                    String lang = scanner.nextLine();
                    String cod = lerBlocoCodigo();
                    ResultadoExecucao res = facade.executarCodigo(idCurso, idAula, cod, lang);
                    if (res.isSucesso()) {
                        System.out.printf("\n[SAÍDA - %.1f ms]\n%s%n", res.getTempoMs(), res.getSaida());
                    } else {
                        System.out.println("\n[ERRO DE EXECUÇÃO E1]\n" + res.getErro());
                    }
                } else if (op == 6) {
                    List<Exercicio> exs = curso.listarTodosExercicios();
                    if (exs.isEmpty()) {
                        System.out.println("Nenhum exercício neste curso.");
                        continue;
                    }
                    for (Exercicio ex : exs) {
                        System.out.println("\n[" + ex.getIdExercicio() + "] " + ex.getEnunciado());
                        System.out.println("Código de apoio:\n" + ex.getCodigoApoio());
                    }
                    int idEx = lerInt("\nID do exercício: ");
                    System.out.print("Linguagem (python / c / java): ");
                    String lang = scanner.nextLine();
                    String cod = lerBlocoCodigo();
                    ResultadoExercicio res = facade.submeterExercicio(usuarioLogado, idCurso, idEx, cod, lang);
                    System.out.println("\n[" + (res.isAprovado() ? "APROVADO" : "FALHOU") + "] " + res.getFeedback());
                } else if (op == 7) {
                    StatusConclusao st = facade.concluirAula(usuarioLogado, idCurso, idAula);
                    System.out.printf("\nAula concluída! Progresso salvo: %.1f%%%n", st.getPercentual());
                    if (st.isCertificadoDisponivel()) {
                        System.out.println("Você atingiu 100% do curso! (Extensão A4)");
                        System.out.print("Deseja emitir seu certificado agora? (s/n): ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("s")) {
                            emitirCertificadoCurso(idCurso);
                        }
                    }
                    break;
                } else if (op == 0) {
                    break;
                }
            } catch (IllegalArgumentException | RegraNegocioException | AulaIndisponivelException e) {
                System.out.println("\n[ERRO] " + e.getMessage());
            }
        }
    }

    private void fluxoEmitirCertificado() {
        System.out.println("\n--- EMITIR CERTIFICADO DE CONCLUSÃO (UC 1.7) ---");
        for (Curso c : facade.listarCursosDisponiveis()) {
            Progresso p = usuarioLogado.getProgresso(c.getIdCurso());
            double pct = p != null ? p.getPercentualConcluido() : 0.0;
            System.out.printf("[%d] %s — Progresso: %.1f%%%n", c.getIdCurso(), c.getTitulo(), pct);
        }
        int idCurso = lerInt("\nSelecione o ID do curso: ");
        emitirCertificadoCurso(idCurso);
    }

    private void emitirCertificadoCurso(int idCurso) {
        try {
            Certificado cert = facade.emitirCertificado(usuarioLogado, idCurso);
            System.out.println("\n==================================================");
            System.out.println(" CERTIFICADO DIGITAL EMITIDO COM SUCESSO!");
            System.out.println("==================================================");
            System.out.println("Aluno: " + cert.getNomeAluno());
            System.out.println("Curso: " + cert.getTituloCurso() + " (" + cert.getCargaHoraria() + ")");
            System.out.println("Código Único de Validação: " + cert.getTokenValidacao());
            System.out.println("Link Público (Compartilhar A1): " + cert.getLinkValidacao());
        } catch (RegraNegocioException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private void exibirPainelAluno() {
        System.out.println("\n--- MEU PROGRESSO ---");
        for (Map.Entry<Integer, Progresso> entry : usuarioLogado.getTodosProgressos().entrySet()) {
            try {
                Curso c = facade.selecionarCurso(entry.getKey());
                Progresso p = entry.getValue();
                System.out.printf("  * %s: %.1f%% (Aulas: %d | Exercícios: %d)%n",
                        c.getTitulo(), p.getPercentualConcluido(), p.getAulasConcluidas(), p.getExerciciosResolvidos());
            } catch (RegraNegocioException ignored) {
            }
        }

        System.out.println("\n--- MINHAS ANOTAÇÕES ---");
        for (Anotacao a : usuarioLogado.getAnotacoes()) {
            System.out.println("  * [" + a.getAula().getTitulo() + " @ " + a.getTimestampMaterial() + "] " + a.getConteudo());
        }

        System.out.println("\n--- AULAS FAVORITAS ---");
        for (Favorito f : usuarioLogado.getFavoritos()) {
            System.out.println("  * " + f.getAula().getTitulo() + " (" + f.getDataDeAdicao() + ")");
        }
    }
}
