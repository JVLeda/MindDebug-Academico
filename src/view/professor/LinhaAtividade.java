package view.professor;

import model.Atividade;
import view.Formato;

/** Uma linha da tabela de atividades de um grupo. */
public class LinhaAtividade {
    private Atividade atividade;

    public LinhaAtividade(Atividade atividade) {
        this.atividade = atividade;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public String getTitulo() {
        return atividade.getTitulo();
    }

    public String getPrazo() {
        return Formato.data(atividade.getPrazo());
    }

    public int getEntregas() {
        return atividade.getEntregas().size();
    }
}
