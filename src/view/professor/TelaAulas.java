package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

/** Aulas da disciplina, modulo do Professor (RF2A). So o professor da disciplina cria e remove (RN01J). */
public class TelaAulas extends TelaBase {
    private TabelaSimples<Aula> aulas;
    private TextField titulo;
    private TextField data;

    public TelaAulas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Aulas";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new TabelaSimples<>();
        aulas.adicionarColuna("Titulo", "titulo");
        aulas.adicionarColuna("Data", "data");
        aulas.adicionarColuna("Status", "status");
        Button remover = new Button("Remover aula");
        remover.setOnAction(new AcaoRemoverAula(this));
        VBox lista = new VBox(10);
        lista.getChildren().addAll(aulas, remover);

        titulo = new TextField();
        data = new TextField();
        data.setPromptText("dd/mm/aaaa");
        Button criar = new Button("Criar aula");
        criar.getStyleClass().add("botao-principal");
        criar.setOnAction(new AcaoCriarAula(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo da aula", titulo);
        formulario.adicionarCampo("Data", data);
        formulario.adicionarBotoes(criar);

        HBox conteudo = ladoALado(cartao("Aulas da disciplina", lista), cartao("Nova aula", formulario));
        atualizar();
        return conteudo;
    }

    public void criar() {
        try {
            Aula aula = getSistema().getAulas().criarAula(getUsuarioLogado(), getMateriaAberta(), titulo.getText(),
                    data.getText());
            titulo.setText("");
            data.setText("");
            atualizar();
            mostrarSucesso("Aula \"" + aula.getTitulo() + "\" criada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            mostrarErro("Escolha uma aula na tabela.");
            return;
        }
        pedirConfirmacao("Remover a aula \"" + aula.getTitulo() + "\"?", new AcaoConfirmarRemoverAula(this));
    }

    public void remover() {
        try {
            getSistema().getAulas().removerAula(getUsuarioLogado(), getMateriaAberta(), aulas.getSelecionado());
            atualizar();
            mostrarSucesso("Aula removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        aulas.setItens(getMateriaAberta().getAulas());
    }
}
