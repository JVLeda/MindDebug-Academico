package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarPeriodo implements EventHandler<ActionEvent> {
    private TelaCursosPeriodos tela;

    public AcaoSalvarPeriodo(TelaCursosPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvarPeriodo();
    }
}
