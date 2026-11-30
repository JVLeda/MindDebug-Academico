package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/** Um botao por alternativa: a acao guarda qual delas (0 a 3) o aluno escolheu. */
public class AcaoResponderAlternativa implements EventHandler<ActionEvent> {
    private TelaResponderQuiz tela;
    private int indice;

    public AcaoResponderAlternativa(TelaResponderQuiz tela, int indice) {
        this.tela = tela;
        this.indice = indice;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.responder(indice);
    }
}
