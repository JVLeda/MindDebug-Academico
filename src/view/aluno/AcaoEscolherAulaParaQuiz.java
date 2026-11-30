package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherAulaParaQuiz implements EventHandler<ActionEvent> {
    private TelaResponderQuiz tela;

    public AcaoEscolherAulaParaQuiz(TelaResponderQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarDisponibilidade();
    }
}
