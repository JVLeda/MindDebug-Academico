package view.comum;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na lista ou na tabela: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarGrupoDaConversa implements EventHandler<MouseEvent> {
    private TelaGruposEConversas tela;

    public AcaoSelecionarGrupoDaConversa(TelaGruposEConversas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.mostrarGrupo();
    }
}
