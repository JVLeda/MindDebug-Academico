package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na lista ou na tabela: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarAtividade implements EventHandler<MouseEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoSelecionarAtividade(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarEntregas();
    }
}
