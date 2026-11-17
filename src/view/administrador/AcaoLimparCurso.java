package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoLimparCurso implements EventHandler<ActionEvent> {
    private TelaCursosPeriodos tela;

    public AcaoLimparCurso(TelaCursosPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.limparCurso();
    }
}
