package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoIniciarQuiz implements EventHandler<ActionEvent> {
    private TelaResponderQuiz tela;

    public AcaoIniciarQuiz(TelaResponderQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.iniciar();
    }
}
