package plataforma.services;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

import plataforma.domain.Exercicio;

public class CompiladorIntegradoImpl implements ICompiladorIntegrado {
    private final int timeoutSegundos;

    public CompiladorIntegradoImpl(int timeoutSegundos) {
        this.timeoutSegundos = timeoutSegundos;
    }

    private String lerStream(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[1024];
        int nRead;
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8).trim();
    }

    private void limparDiretorio(Path dir) {
        try {
            Files.walk(dir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        } catch (IOException ignored) {
        }
    }

    private ResultadoExecucao executarProcesso(ProcessBuilder pb, String stdin) throws Exception {
        Process proc = pb.start();
        if (stdin != null && !stdin.isEmpty()) {
            try (OutputStream os = proc.getOutputStream()) {
                os.write(stdin.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
        } else {
            proc.getOutputStream().close();
        }

        boolean terminou = proc.waitFor(timeoutSegundos, TimeUnit.SECONDS);

        if (!terminou) {
            proc.destroyForcibly();
            return new ResultadoExecucao(false, "", "Tempo limite excedido (" + timeoutSegundos + "s).");
        }

        String stdout = lerStream(proc.getInputStream());
        String stderr = lerStream(proc.getErrorStream());

        if (proc.exitValue() != 0) {
            return new ResultadoExecucao(false, stdout, stderr.isEmpty() ? "Erro de execução." : stderr);
        }
        return new ResultadoExecucao(true, stdout, "");
    }

    @Override
    public ResultadoExecucao compilarEExecutar(String codigo, String linguagem) {
        return compilarEExecutarComEntrada(codigo, linguagem, "");
    }

    private ResultadoExecucao compilarEExecutarComEntrada(String codigoFonte, String linguagem, String stdin) {
        String lang = linguagem == null ? "" : linguagem.trim().toLowerCase();
        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("compilador_integrado_");

            if (lang.equals("python")) {
                Path src = tempDir.resolve("Main.py");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));
                ProcessBuilder pb = new ProcessBuilder("python3", src.toString());
                return executarProcesso(pb, stdin);

            } else if (lang.equals("c")) {
                Path src = tempDir.resolve("main.c");
                Path bin = tempDir.resolve("main");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));

                ProcessBuilder compPb = new ProcessBuilder("gcc", "-O2", src.toString(), "-o", bin.toString());
                ResultadoExecucao compRes = executarProcesso(compPb, "");
                if (!compRes.isSucesso()) {
                    return compRes;
                }
                ProcessBuilder runPb = new ProcessBuilder(bin.toString());
                return executarProcesso(runPb, stdin);

            } else if (lang.equals("java")) {
                Path src = tempDir.resolve("Solucao.java");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));

                ProcessBuilder compPb = new ProcessBuilder("javac", src.toString());
                ResultadoExecucao compRes = executarProcesso(compPb, "");
                if (!compRes.isSucesso()) {
                    return compRes;
                }
                ProcessBuilder runPb = new ProcessBuilder("java", "-cp", tempDir.toString(), "Solucao");
                return executarProcesso(runPb, stdin);

            } else {
                return new ResultadoExecucao(false, "", "Linguagem não suportada (use python, c ou java).");
            }
        } catch (Exception e) {
            return new ResultadoExecucao(false, "", "Falha no compilador integrado: " + e.getMessage());
        } finally {
            if (tempDir != null) {
                limparDiretorio(tempDir);
            }
        }
    }

    @Override
    public ResultadoExercicio validarSolucao(Exercicio ex, String codigoSolucao, String linguagem) {
        ResultadoExecucao res = compilarEExecutarComEntrada(codigoSolucao, linguagem, ex.getEntradaTeste());
        if (!res.isSucesso()) {
            return new ResultadoExercicio(false, "Erro de compilação/execução: " + res.getMensagemErro());
        }
        String obtida = res.getSaida().trim();
        String esperada = ex.getSaidaEsperada() == null ? "" : ex.getSaidaEsperada().trim();
        if (obtida.equals(esperada)) {
            return new ResultadoExercicio(true, "Solução aprovada!");
        }
        return new ResultadoExercicio(false, "Saída incorreta. Esperado: '" + esperada + "' | Obtido: '" + obtida + "'");
    }
}
