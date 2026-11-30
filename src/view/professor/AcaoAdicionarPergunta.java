package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAdicionarPergunta implements EventHandler<ActionEvent> {
    private TelaGerenciarQuiz tela;

    public AcaoAdicionarPergunta(TelaGerenciarQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.adicionarPergunta();
    }
}
