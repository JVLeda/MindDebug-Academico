package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCadastrarUsuario implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoCadastrarUsuario(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.cadastrar();
    }
}
