package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherAulaDoQuiz implements EventHandler<ActionEvent> {
    private TelaGerenciarQuiz tela;

    public AcaoEscolherAulaDoQuiz(TelaGerenciarQuiz tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarEstado();
    }
}
