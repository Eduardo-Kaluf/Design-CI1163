package plataforma.services;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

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

    private ResultadoExecucao executarProcesso(ProcessBuilder pb, String stdin, long inicioNano) throws Exception {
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
        double elapsedMs = (System.nanoTime() - inicioNano) / 1_000_000.0;

        if (!terminou) {
            proc.destroyForcibly();
            return new ResultadoExecucao(false, "", "Tempo limite excedido (" + timeoutSegundos + "s).", elapsedMs);
        }

        String stdout = lerStream(proc.getInputStream());
        String stderr = lerStream(proc.getErrorStream());

        if (proc.exitValue() != 0) {
            return new ResultadoExecucao(false, stdout, stderr.isEmpty() ? "Erro de execução." : stderr, elapsedMs);
        }
        return new ResultadoExecucao(true, stdout, "", elapsedMs);
    }

    @Override
    public ResultadoExecucao compilarEExecutar(String codigoFonte, String linguagem) {
        return compilarEExecutarComEntrada(codigoFonte, linguagem, "");
    }

    private ResultadoExecucao compilarEExecutarComEntrada(String codigoFonte, String linguagem, String stdin) {
        String lang = linguagem == null ? "" : linguagem.trim().toLowerCase();
        long inicio = System.nanoTime();
        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("compilador_integrado_");

            if (lang.equals("python")) {
                Path src = tempDir.resolve("Main.py");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));
                ProcessBuilder pb = new ProcessBuilder("python3", src.toString());
                return executarProcesso(pb, stdin, inicio);

            } else if (lang.equals("c")) {
                Path src = tempDir.resolve("main.c");
                Path bin = tempDir.resolve("main");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));

                ProcessBuilder compPb = new ProcessBuilder("gcc", "-O2", src.toString(), "-o", bin.toString());
                ResultadoExecucao compRes = executarProcesso(compPb, "", inicio);
                if (!compRes.isSucesso()) {
                    return compRes;
                }
                ProcessBuilder runPb = new ProcessBuilder(bin.toString());
                return executarProcesso(runPb, stdin, inicio);

            } else if (lang.equals("java")) {
                Path src = tempDir.resolve("Solucao.java");
                Files.write(src, codigoFonte.getBytes(StandardCharsets.UTF_8));

                ProcessBuilder compPb = new ProcessBuilder("javac", src.toString());
                ResultadoExecucao compRes = executarProcesso(compPb, "", inicio);
                if (!compRes.isSucesso()) {
                    return compRes;
                }
                ProcessBuilder runPb = new ProcessBuilder("java", "-cp", tempDir.toString(), "Solucao");
                return executarProcesso(runPb, stdin, inicio);

            } else {
                return new ResultadoExecucao(false, "", "Linguagem não suportada (use python, c ou java).", 0.0);
            }
        } catch (Exception e) {
            double elapsedMs = (System.nanoTime() - inicio) / 1_000_000.0;
            return new ResultadoExecucao(false, "", "Falha no compilador integrado: " + e.getMessage(), elapsedMs);
        } finally {
            if (tempDir != null) {
                limparDiretorio(tempDir);
            }
        }
    }

    @Override
    public ResultadoExercicio validarSolucao(String codigoSolucao, String linguagem, String entradaTeste, String saidaEsperada) {
        ResultadoExecucao res = compilarEExecutarComEntrada(codigoSolucao, linguagem, entradaTeste);
        if (!res.isSucesso()) {
            return new ResultadoExercicio(false, "Erro de compilação/execução: " + res.getErro());
        }
        String obtida = res.getSaida().trim();
        String esperada = saidaEsperada == null ? "" : saidaEsperada.trim();
        if (obtida.equals(esperada)) {
            return new ResultadoExercicio(true, String.format("Solução aprovada em %.1f ms!", res.getTempoMs()));
        }
        return new ResultadoExercicio(false, "Saída incorreta. Esperado: '" + esperada + "' | Obtido: '" + obtida + "'");
    }
}
