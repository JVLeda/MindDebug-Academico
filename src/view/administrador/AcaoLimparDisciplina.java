package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoLimparDisciplina implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoLimparDisciplina(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.limpar();
    }
}
