package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoLimparPeriodo implements EventHandler<ActionEvent> {
    private TelaCursosPeriodos tela;

    public AcaoLimparPeriodo(TelaCursosPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.limparPeriodo();
    }
}
