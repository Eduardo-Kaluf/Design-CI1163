package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;

public class Certificado implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tokenValidacao;
    private int idAluno;
    private String nomeAluno;
    private int idCurso;
    private String tituloCurso;
    public String cargaHoraria;
    public LocalDate dataEmissao;
    private String linkValidacao;

    public Certificado(String tokenValidacao, Aluno aluno, Curso curso, LocalDate dataEmissao) {
        this.tokenValidacao = tokenValidacao;
        this.idAluno = aluno.getIdDoUsuario();
        this.nomeAluno = aluno.getNome();
        this.idCurso = curso.getIdCurso();
        this.tituloCurso = curso.getTitulo();
        this.cargaHoraria = curso.getCargaHoraria();
        this.dataEmissao = dataEmissao;
        this.linkValidacao = "https://plataforma.edu/validar/" + tokenValidacao;
    }

    public String getTokenValidacao() {
        return tokenValidacao;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public String getNomeAluno() {
        return nomeAluno;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public String getTituloCurso() {
        return tituloCurso;
    }

    public String getCargaHoraria() {
        return cargaHoraria;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public String getLinkValidacao() {
        return linkValidacao;
    }
}
