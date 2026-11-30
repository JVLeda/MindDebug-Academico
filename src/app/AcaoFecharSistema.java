package app;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.stage.Stage;

/** Fecha a janela; como e a unica janela do sistema, o programa termina junto. */
public class AcaoFecharSistema implements EventHandler<ActionEvent> {
    private Stage palco;

    public AcaoFecharSistema(Stage palco) {
        this.palco = palco;
    }

    @Override
    public void handle(ActionEvent evento) {
        palco.close();
    }
}
