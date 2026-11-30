package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverQuiz implements EventHandler<ActionEvent> {
    private TelaGerenciarQuiz tela;

    public AcaoRemoverQuiz(TelaGerenciarQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
