package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;
import model.PerguntaQuiz;
import model.Quiz;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

/**
 * Quiz de cada aula: o professor cria o quiz e cadastra perguntas com quatro alternativas,
 * a resposta certa e uma explicacao para cada alternativa.
 */
public class TelaGerenciarQuiz extends TelaBase {
    private ComboBox<Aula> aulas;
    private TextField titulo;
    private TextField descricao;
    private Label situacao;
    private Button criar;
    private Button remover;
    private VBox blocoPerguntas;
    private TextArea enunciado;
    private ComboBox<String> dificuldade;
    private TextField[] alternativas = new TextField[4];
    private TextField[] explicacoes = new TextField[4];
    private ComboBox<String> correta;
    private ListView<String> perguntasCadastradas;

    public TelaGerenciarQuiz(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Quiz das aulas";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new ComboBox<>();
        aulas.getItems().setAll(getMateriaAberta().getAulas());
        aulas.setOnAction(new AcaoEscolherAulaDoQuiz(this));
        Formulario escolha = new Formulario();
        escolha.adicionarCampo("Aula", aulas);

        blocoPerguntas = cartao("2. Perguntas do quiz", montarPerguntas());

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(escolha, cartao("1. Quiz da aula", montarQuiz()), blocoPerguntas);
        aulas.getSelectionModel().selectFirst();
        atualizarEstado();
        return conteudo;
    }

    private VBox montarQuiz() {
        titulo = new TextField();
        descricao = new TextField();
        situacao = new Label();
        situacao.setWrapText(true);
        situacao.getStyleClass().add("texto-secundario");
        criar = new Button("Criar quiz desta aula");
        criar.getStyleClass().add("botao-principal");
        criar.setOnAction(new AcaoCriarQuiz(this));
        remover = new Button("Remover quiz");
        remover.setOnAction(new AcaoRemoverQuiz(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo", titulo);
        formulario.adicionarCampo("Descricao", descricao);
        formulario.adicionarBotoes(remover, criar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(situacao, formulario);
        return caixa;
    }

    private VBox montarPerguntas() {
        enunciado = new TextArea();
        enunciado.setPrefRowCount(3);
        enunciado.setWrapText(true);
        dificuldade = new ComboBox<>();
        dificuldade.getItems().addAll("Facil", "Medio", "Dificil");
        dificuldade.getSelectionModel().selectFirst();
        correta = new ComboBox<>();
        correta.getItems().addAll("A", "B", "C", "D");
        correta.getSelectionModel().selectFirst();

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Enunciado", enunciado);
        formulario.adicionarCampo("Dificuldade", dificuldade);
        for (int i = 0; i < 4; i++) {
            char letra = (char) ('A' + i);
            alternativas[i] = new TextField();
            explicacoes[i] = new TextField();
            explicacoes[i].setPromptText("explicacao mostrada ao aluno que escolher " + letra);
            formulario.adicionarCampo("Alternativa " + letra, alternativas[i]);
            formulario.adicionarCampo("Explicacao " + letra, explicacoes[i]);
        }
        formulario.adicionarCampo("Resposta correta", correta);
        Button adicionar = new Button("Adicionar pergunta");
        adicionar.getStyleClass().add("botao-principal");
        adicionar.setOnAction(new AcaoAdicionarPergunta(this));
        formulario.adicionarBotoes(adicionar);

        perguntasCadastradas = new ListView<>();
        perguntasCadastradas.setPrefHeight(160);
        Label rotulo = new Label("Perguntas cadastradas");
        rotulo.getStyleClass().add("rotulo");

        VBox caixa = new VBox(12);
        caixa.getChildren().addAll(formulario, rotulo, perguntasCadastradas);
        return caixa;
    }

    /** Mostra o quiz da aula escolhida; o bloco de perguntas so libera quando a aula tem quiz. */
    public void atualizarEstado() {
        Quiz quiz = quizDaAula();
        boolean temQuiz = quiz != null;
        titulo.setDisable(temQuiz);
        descricao.setDisable(temQuiz);
        criar.setDisable(temQuiz || aulas.getValue() == null);
        remover.setDisable(!temQuiz);
        blocoPerguntas.setDisable(!temQuiz);
        perguntasCadastradas.getItems().clear();

        if (aulas.getValue() == null) {
            situacao.setText("A disciplina ainda nao tem aulas. Crie uma aula antes do quiz.");
            return;
        }
        if (!temQuiz) {
            titulo.setText("");
            descricao.setText("");
            situacao.setText("Esta aula ainda nao tem quiz. Informe um titulo e uma descricao para comecar.");
            return;
        }
        titulo.setText(quiz.getTitulo());
        descricao.setText(quiz.getDescricao());
        situacao.setText("Quiz ativo com " + quiz.getPerguntas().size() + " pergunta(s).");
        int numero = 1;
        for (PerguntaQuiz pergunta : quiz.getPerguntas()) {
            perguntasCadastradas.getItems().add(numero + ". [" + pergunta.getDificuldade() + "] " + pergunta.getEnunciado());
            numero++;
        }
    }

    public void criarQuiz() {
        try {
            getSistema().getQuizzes().criarQuiz(getUsuarioLogado(), getMateriaAberta(), aulas.getValue(),
                    titulo.getText(), descricao.getText());
            atualizarEstado();
            mostrarSucesso("Quiz criado. Agora cadastre as perguntas.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Quiz quiz = quizDaAula();
        if (quiz == null) {
            mostrarErro("Esta aula nao tem quiz.");
            return;
        }
        pedirConfirmacao("Remover o quiz \"" + quiz.getTitulo() + "\" e as perguntas dele?", new AcaoConfirmarRemoverQuiz(this));
    }

    public void removerQuiz() {
        try {
            getSistema().getQuizzes().removerQuiz(getUsuarioLogado(), getMateriaAberta(), aulas.getValue());
            atualizarEstado();
            mostrarSucesso("Quiz removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void adicionarPergunta() {
        String[] textos = new String[4];
        String[] detalhes = new String[4];
        for (int i = 0; i < 4; i++) {
            textos[i] = alternativas[i].getText();
            detalhes[i] = explicacoes[i].getText();
        }
        try {
            getSistema().getQuizzes().adicionarPerguntaAoQuiz(getUsuarioLogado(), getMateriaAberta(), quizDaAula(),
                    enunciado.getText(), dificuldade.getValue(), textos, detalhes,
                    correta.getSelectionModel().getSelectedIndex());
            limparPergunta();
            atualizarEstado();
            mostrarSucesso("Pergunta adicionada ao quiz.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void limparPergunta() {
        enunciado.setText("");
        dificuldade.getSelectionModel().selectFirst();
        correta.getSelectionModel().selectFirst();
        for (int i = 0; i < 4; i++) {
            alternativas[i].setText("");
            explicacoes[i].setText("");
        }
    }

    private Quiz quizDaAula() {
        if (aulas.getValue() == null) {
            return null;
        }
        return aulas.getValue().getQuiz();
    }
}
