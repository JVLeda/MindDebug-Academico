package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCriarQuiz implements EventHandler<ActionEvent> {
    private TelaGerenciarQuiz tela;

    public AcaoCriarQuiz(TelaGerenciarQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.criarQuiz();
    }
}
