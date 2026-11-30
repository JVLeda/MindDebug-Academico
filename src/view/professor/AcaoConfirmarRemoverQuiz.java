package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverQuiz implements EventHandler<ActionEvent> {
    private TelaGerenciarQuiz tela;

    public AcaoConfirmarRemoverQuiz(TelaGerenciarQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.removerQuiz();
    }
}
