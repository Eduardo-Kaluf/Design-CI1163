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

    protected Usuario(String nome, String email, String senha) {
        this.idDoUsuario = Identificador.proximo();
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.dataCadastro = LocalDate.now();
    }

    public String getNome() {
        return nome;
    }

    public int getIdDoUsuario() {
        return idDoUsuario;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    /** Usado pelo serviço de autenticação para conferir as credenciais. */
    public boolean conferirSenha(String tentativa) {
        return senha != null && senha.equals(tentativa);
    }
}
