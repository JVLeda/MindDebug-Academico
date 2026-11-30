package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na tabela: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarAulaDosObjetos implements EventHandler<MouseEvent> {
    private TelaAulas tela;

    public AcaoSelecionarAulaDosObjetos(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarObjetos();
    }
}
