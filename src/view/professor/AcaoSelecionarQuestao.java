package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clique na tabela: mesmo padrao das outras acoes, com o evento de mouse. */
public class AcaoSelecionarQuestao implements EventHandler<MouseEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoSelecionarQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.mostrarDetalhe();
    }
}
