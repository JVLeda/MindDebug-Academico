package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

/**
 * Planejamento de aulas, modulo do Professor (RF2A e RF3A): titulo, data, descricao do conteudo
 * e a media de entendimento esperada. Abaixo dessa media, a aula entra no alerta do dashboard.
 * So o professor da disciplina cria, edita e remove (RN01J).
 */
public class TelaAulas extends TelaBase {
    private Validador validador = new Validador();
    private TabelaSimples<Aula> aulas;
    private Aula emEdicao;
    private Label modo;
    private TextField titulo;
    private TextField data;
    private TextArea descricao;
    private TextField mediaEsperada;

    public TelaAulas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Planejamento de aulas";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new TabelaSimples<>();
        aulas.adicionarColuna("Titulo", "titulo");
        aulas.adicionarColuna("Data", "data");
        aulas.adicionarColuna("Media esperada", "mediaEsperada");
        aulas.adicionarColuna("Status", "status");
        Button editar = new Button("Editar selecionada");
        editar.setOnAction(new AcaoEditarAula(this));
        Button remover = new Button("Remover aula");
        remover.setOnAction(new AcaoRemoverAula(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(aulas, acoes);

        HBox conteudo = ladoALado(cartao("Aulas da disciplina", lista), cartao("Aula", montarFormulario()));
        atualizar();
        nova();
        return conteudo;
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        titulo = new TextField();
        data = new TextField();
        data.setPromptText("dd/mm/aaaa");
        descricao = new TextArea();
        descricao.setPrefRowCount(4);
        descricao.setPrefColumnCount(24);
        descricao.setWrapText(true);
        descricao.setPromptText("conteudo da aula");
        mediaEsperada = new TextField();
        mediaEsperada.setPromptText("0 a 10, por exemplo 7");
        Button limpar = new Button("Nova aula");
        limpar.setOnAction(new AcaoNovaAula(this));
        Button salvar = new Button("Salvar aula");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoCriarAula(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo", titulo);
        formulario.adicionarCampo("Data", data);
        formulario.adicionarCampo("Descricao", descricao);
        formulario.adicionarCampo("Media esperada", mediaEsperada);
        formulario.adicionarBotoes(limpar, salvar);

        Label explicacao = new Label("Quando a media dos feedbacks fica abaixo da media esperada, "
                + "a aula aparece no alerta do dashboard.");
        explicacao.setWrapText(true);
        explicacao.setMaxWidth(380);
        explicacao.getStyleClass().add("texto-secundario");

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario, explicacao);
        return caixa;
    }

    /** Salva a aula nova ou a aula em edicao. */
    public void criar() {
        try {
            double media = validador.decimal(mediaEsperada.getText(), "Media esperada");
            if (emEdicao == null) {
                Aula aula = getSistema().getAulas().criarAula(getUsuarioLogado(), getMateriaAberta(), titulo.getText(),
                        data.getText(), descricao.getText(), media);
                mostrarSucesso("Aula \"" + aula.getTitulo() + "\" planejada.");
            } else {
                getSistema().getAulas().atualizarAula(getUsuarioLogado(), getMateriaAberta(), emEdicao, titulo.getText(),
                        data.getText(), descricao.getText(), media);
                mostrarSucesso("Aula \"" + emEdicao.getTitulo() + "\" alterada.");
            }
            atualizar();
            nova();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionada() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            mostrarErro("Escolha uma aula na tabela.");
            return;
        }
        emEdicao = aula;
        modo.setText("Editando \"" + aula.getTitulo() + "\".");
        titulo.setText(aula.getTitulo());
        data.setText(aula.getData());
        descricao.setText(aula.getDescricao());
        mediaEsperada.setText(String.valueOf(aula.getMediaEsperada()));
    }

    public void nova() {
        emEdicao = null;
        modo.setText("Nova aula.");
        titulo.setText("");
        data.setText("");
        descricao.setText("");
        mediaEsperada.setText("7");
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
            Aula aula = aulas.getSelecionado();
            getSistema().getAulas().removerAula(getUsuarioLogado(), getMateriaAberta(), aula);
            if (aula == emEdicao) {
                nova();
            }
            atualizar();
            mostrarSucesso("Aula removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        aulas.setItens(getMateriaAberta().getAulas());
        aulas.refresh();
    }
}
