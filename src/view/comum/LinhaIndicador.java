package view.comum;

import model.IndicadorDesempenho;
import view.Formato;

/** Uma linha das tabelas do painel de resultados (objeto, competencia, alternativa ou cobertura). */
public class LinhaIndicador {
    private IndicadorDesempenho indicador;

    public LinhaIndicador(IndicadorDesempenho indicador) {
        this.indicador = indicador;
    }

    public String getDescricao() {
        return indicador.getDescricao();
    }

    public int getRespostas() {
        return indicador.getRespostas();
    }

    public int getAcertos() {
        return indicador.getAcertos();
    }

    public String getPercentual() {
        return Formato.percentual(indicador.getPercentual());
    }

    /** Na distribuicao das alternativas, acertos = 1 marca a alternativa correta. */
    public String getCorreta() {
        return Formato.simOuNao(indicador.getAcertos() == 1);
    }

    /** Na cobertura da matriz, objeto sem questao aprovada e uma lacuna do banco. */
    public String getCobertura() {
        if (indicador.getRespostas() == 0) {
            return "Lacuna";
        }
        return "Coberto";
    }
}
