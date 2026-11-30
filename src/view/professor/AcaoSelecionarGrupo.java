package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na lista de grupos: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarGrupo implements EventHandler<MouseEvent> {
    private TelaGruposEstudo tela;

    public AcaoSelecionarGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarIntegrantes();
    }
}
