package app;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoFecharSistema implements EventHandler<ActionEvent> {

    @Override
    public void handle(ActionEvent evento) {
        Platform.exit();
    }
}
