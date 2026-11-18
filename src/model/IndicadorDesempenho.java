package model;

/**
 * Uma linha do painel de resultados: um grupo (objeto, competencia, alternativa ou componente)
 * com a quantidade de respostas e de acertos, calculada no banco com COUNT, SUM e GROUP BY.
 */
public class IndicadorDesempenho {
    private String descricao;
    private int respostas;
    private int acertos;

    public IndicadorDesempenho(String descricao, int respostas, int acertos) {
        this.descricao = descricao;
        this.respostas = respostas;
        this.acertos = acertos;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getRespostas() {
        return respostas;
    }

    public int getAcertos() {
        return acertos;
    }

    /** Percentual de acertos entre as respostas dadas; -1 sem respostas. */
    public double getPercentual() {
        if (respostas == 0) {
            return -1;
        }
        return acertos * 100.0 / respostas;
    }
}
