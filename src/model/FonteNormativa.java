package model;

import java.util.Date;

/**
 * Documento oficial de onde vem a matriz (portaria do MEC ou do Inep). Guarda o endereco, a situacao
 * e quando e como foi conferido, para que nenhum dado da matriz pareca mais oficial do que e.
 */
public class FonteNormativa extends Entidade {
    private String titulo;
    private String url;
    private String situacao;
    private String observacao;
    private Date dataVerificacao;

    public FonteNormativa(String titulo, String url, String situacao, String observacao, Date dataVerificacao) {
        this.titulo = titulo;
        this.url = url;
        this.situacao = situacao;
        this.observacao = observacao;
        this.dataVerificacao = dataVerificacao;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getUrl() {
        return url;
    }

    public String getSituacao() {
        return situacao;
    }

    public String getObservacao() {
        return observacao;
    }

    public Date getDataVerificacao() {
        return dataVerificacao;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
