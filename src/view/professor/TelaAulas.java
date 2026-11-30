package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import model.ObjetoConhecimento;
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
    private Label aulaDosObjetos;
    private ListView<ObjetoConhecimento> objetosDaAula;
    private ComboBox<ObjetoConhecimento> objetosDaMatriz;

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
        aulas.setOnMouseClicked(new AcaoSelecionarAulaDosObjetos(this));
        Button editar = new Button("Editar selecionada");
        editar.setOnAction(new AcaoEditarAula(this));
        Button remover = new Button("Remover aula");
        remover.setOnAction(new AcaoRemoverAula(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(aulas, acoes);

        HBox topo = ladoALado(cartao("Aulas da disciplina", lista), cartao("Aula", montarFormulario()));
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(topo, cartao("Objetos de conhecimento da matriz ENADE trabalhados na aula", montarObjetos()));
        atualizar();
        nova();
        atualizarObjetos();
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

    /** Liga a aula aos objetos da matriz: no simulado, o desempenho em cada objeto aponta a aula que trata dele. */
    private VBox montarObjetos() {
        aulaDosObjetos = new Label();
        aulaDosObjetos.getStyleClass().add("texto-secundario");
        objetosDaAula = new ListView<>();
        objetosDaAula.setPrefHeight(130);
        objetosDaMatriz = new ComboBox<>();
        objetosDaMatriz.setPrefWidth(520);
        objetosDaMatriz.setPromptText("Objeto de conhecimento da matriz");
        objetosDaMatriz.getItems().setAll(getSistema().getBancoDeQuestoes().listarTodosOsObjetos());
        Button ligar = new Button("Ligar a aula");
        ligar.getStyleClass().add("botao-principal");
        ligar.setOnAction(new AcaoVincularObjetoAAula(this));
        Button desligar = new Button("Desligar objeto selecionado");
        desligar.setOnAction(new AcaoDesvincularObjetoDaAula(this));
        HBox linha = new HBox(8);
        linha.getChildren().addAll(objetosDaMatriz, ligar, desligar);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(aulaDosObjetos, objetosDaAula, linha);
        return caixa;
    }

    /** Chamado ao clicar numa aula da tabela. */
    public void atualizarObjetos() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            aulaDosObjetos.setText("Clique numa aula da tabela para ver e ligar os objetos de conhecimento.");
            objetosDaAula.getItems().clear();
            return;
        }
        aulaDosObjetos.setText("Objetos trabalhados em \"" + aula.getTitulo() + "\":");
        objetosDaAula.getItems().setAll(aula.getObjetos());
    }

    public void vincularObjeto() {
        try {
            getSistema().getAulas().vincularObjeto(getUsuarioLogado(), getMateriaAberta(), aulas.getSelecionado(),
                    objetosDaMatriz.getValue());
            atualizarObjetos();
            mostrarSucesso("Objeto ligado a aula.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void desvincularObjeto() {
        try {
            getSistema().getAulas().desvincularObjeto(getUsuarioLogado(), getMateriaAberta(), aulas.getSelecionado(),
                    objetosDaAula.getSelectionModel().getSelectedItem());
            atualizarObjetos();
            mostrarSucesso("Objeto desligado da aula.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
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
            atualizarObjetos();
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
