package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/** Clique numa alternativa do simulado: guarda a posicao da alternativa (0 a 4). */
public class AcaoEscolherAlternativa implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;
    private int posicao;

    public AcaoEscolherAlternativa(TelaMeusSimulados tela, int posicao) {
        this.tela = tela;
        this.posicao = posicao;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.escolherAlternativa(posicao);
    }
}
