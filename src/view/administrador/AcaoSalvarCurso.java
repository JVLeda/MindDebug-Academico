package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarCurso implements EventHandler<ActionEvent> {
    private TelaCursosPeriodos tela;

    public AcaoSalvarCurso(TelaCursosPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvarCurso();
    }
}
