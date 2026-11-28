package plataforma.domain;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idDoUsuario;
    public String nome;
    protected String email;
    private String senha;
    private LocalDate dataCadastro;

    public Usuario(int idDoUsuario, String nome, String email, String senha, LocalDate dataCadastro) {
        this.idDoUsuario = idDoUsuario;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.dataCadastro = dataCadastro;
    }

    public int getIdDoUsuario() {
        return idDoUsuario;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public boolean validarSenha(String tentativa) {
        return this.senha != null && this.senha.equals(tentativa);
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }
}
