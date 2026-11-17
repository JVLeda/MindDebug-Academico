package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRedefinirSenha implements EventHandler<ActionEvent> {
    private TelaSenhas tela;

    public AcaoRedefinirSenha(TelaSenhas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.redefinir();
    }
}
