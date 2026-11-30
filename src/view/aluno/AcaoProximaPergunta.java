package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoProximaPergunta implements EventHandler<ActionEvent> {
    private TelaResponderQuiz tela;

    public AcaoProximaPergunta(TelaResponderQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.proximaPergunta();
    }
}
