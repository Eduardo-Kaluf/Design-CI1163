package plataforma.domain;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Certificado implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tokenValidacao;
    public LocalDate dataEmissao;
    public Duration cargaHoraria;
    private final Aluno aluno;
    private final Curso curso;

    public Certificado(Aluno aluno, Curso curso, Duration cargaHoraria) {
        this.aluno = aluno;
        this.curso = curso;
        this.cargaHoraria = cargaHoraria;
        this.dataEmissao = LocalDate.now();
        this.tokenValidacao = gerarTokenValidacao();
    }

    /** Código único e rastreável do certificado (RN02). */
    private String gerarTokenValidacao() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    /** Gera o certificado em PDF com o nome do aluno, o curso, a carga horária e o código de validação. */
    public Arquivo gerarPDF() {
        String nome = aluno.getNome();
        String titulo = curso.getTitulo();
        long minutos = cargaHoraria.toMinutes();
        String carga = minutos >= 60 ? String.format("%dh%02dmin", minutos / 60, minutos % 60) : minutos + " min";
        List<String[]> linhas = new ArrayList<>();
        linhas.add(new String[] {"F2", "30", "Certificado de Conclusão"});
        linhas.add(new String[] {"F1", "14", ""});
        linhas.add(new String[] {"F1", "16", "Certificamos que"});
        linhas.add(new String[] {"F2", "22", nome});
        linhas.add(new String[] {"F1", "16", "concluiu o curso"});
        linhas.add(new String[] {"F2", "22", titulo});
        linhas.add(new String[] {"F1", "16", "com carga horária de " + carga + "."});
        linhas.add(new String[] {"F1", "14", ""});
        linhas.add(new String[] {"F1", "12", "Emitido em " + dataEmissao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))});
        linhas.add(new String[] {"F1", "12", "Código de validação: " + tokenValidacao});
        return new Arquivo("certificado_" + tokenValidacao + ".pdf", montarPDF(linhas));
    }

    /** Monta um PDF de uma página (A4 paisagem) com as linhas informadas: {fonte, tamanho, texto}. */
    private static byte[] montarPDF(List<String[]> linhas) {
        StringBuilder fluxo = new StringBuilder("1 w 36 36 770 523 re S 42 42 758 511 re S\n");
        int y = 470;
        for (String[] l : linhas) {
            int tamanho = Integer.parseInt(l[1]);
            fluxo.append("BT /").append(l[0]).append(' ').append(tamanho).append(" Tf 80 ").append(y)
                 .append(" Td (").append(escapar(l[2])).append(") Tj ET\n");
            y -= tamanho + 16;
        }
        byte[] conteudo = fluxo.toString().getBytes(StandardCharsets.ISO_8859_1);
        String[] objetos = {
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Contents 4 0 R"
                + " /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>",
            null,
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
            "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>",
        };
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        int[] deslocamentos = new int[objetos.length];
        escrever(pdf, "%PDF-1.4\n");
        for (int i = 0; i < objetos.length; i++) {
            deslocamentos[i] = pdf.size();
            escrever(pdf, (i + 1) + " 0 obj\n");
            if (objetos[i] == null) {
                escrever(pdf, "<< /Length " + conteudo.length + " >>\nstream\n");
                pdf.writeBytes(conteudo);
                escrever(pdf, "endstream\n");
            } else {
                escrever(pdf, objetos[i] + "\n");
            }
            escrever(pdf, "endobj\n");
        }
        int xref = pdf.size();
        escrever(pdf, "xref\n0 " + (objetos.length + 1) + "\n0000000000 65535 f \n");
        for (int d : deslocamentos) escrever(pdf, String.format("%010d 00000 n \n", d));
        escrever(pdf, "trailer\n<< /Size " + (objetos.length + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        for (char ch : texto.toCharArray()) {
            if (ch == '\\' || ch == '(' || ch == ')') sb.append('\\').append(ch);
            else sb.append(ch <= 0xFF ? ch : '?');
        }
        return sb.toString();
    }

    private static void escrever(ByteArrayOutputStream saida, String texto) {
        saida.writeBytes(texto.getBytes(StandardCharsets.ISO_8859_1));
    }

    public String getTokenValidacao() {
        return tokenValidacao;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public Duration getCargaHoraria() {
        return cargaHoraria;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Curso getCurso() {
        return curso;
    }
}
