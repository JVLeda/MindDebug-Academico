package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na tabela: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarSimulado implements EventHandler<MouseEvent> {
    private TelaSimulados tela;

    public AcaoSelecionarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarDetalhes();
    }
}
