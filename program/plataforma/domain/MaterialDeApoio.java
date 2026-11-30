package plataforma.domain;

public class MaterialDeApoio implements Conteudo {
    private static final long serialVersionUID = 1L;

    protected int idMaterial;
    public String nomeArquivo;
    public String urlDownload;
    public String tipoArquivo;

    public MaterialDeApoio(Dados dados) {
        this.idMaterial = Identificador.proximo();
        atualizar(dados);
    }

    @Override
    public void atualizar(Dados dados) {
        if (dados.tem("nomeArquivo")) nomeArquivo = dados.get("nomeArquivo");
        if (dados.tem("urlDownload")) urlDownload = dados.get("urlDownload");
        if (dados.tem("tipoArquivo")) tipoArquivo = dados.get("tipoArquivo").toUpperCase();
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
