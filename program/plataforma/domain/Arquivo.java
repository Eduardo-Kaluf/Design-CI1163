package plataforma.domain;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;

/** Arquivo gerado ou armazenado pelo sistema (nome e conteúdo). */
public class Arquivo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nome;
    private final byte[] conteudo;

    public Arquivo(String nome, byte[] conteudo) {
        this.nome = nome;
        this.conteudo = conteudo;
    }

    public Arquivo(String nome, String texto) {
        this(nome, texto.getBytes(StandardCharsets.UTF_8));
    }

    public String getNome() {
        return nome;
    }

    public byte[] getConteudo() {
        return conteudo;
    }

    public String getTexto() {
        return new String(conteudo, StandardCharsets.UTF_8);
    }
}
