package plataforma.domain;

import java.io.Serializable;

public class MaterialDeApoio implements Serializable {
    private static final long serialVersionUID = 1L;

    protected int idMaterial;
    public String nomeArquivo;
    public String urlDownload;
    public String tipoArquivo;

    public MaterialDeApoio(int idMaterial, String nomeArquivo, String urlDownload, String tipoArquivo) {
        this.idMaterial = idMaterial;
        this.nomeArquivo = nomeArquivo;
        this.urlDownload = urlDownload;
        this.tipoArquivo = tipoArquivo;
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public String getUrlDownload() {
        return urlDownload;
    }

    public String getTipoArquivo() {
        return tipoArquivo;
    }
}
