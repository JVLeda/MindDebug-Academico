package view.aluno;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.AlternativaQuiz;
import model.Aula;
import model.PerguntaQuiz;
import model.Quiz;
import model.TentativaQuiz;
import view.JanelaPrincipal;
import view.TelaBase;

/**
 * O aluno responde o quiz da aula uma pergunta por vez. Depois de cada resposta aparece a explicacao
 * da alternativa escolhida; no fim, o total de acertos.
 */
public class TelaResponderQuiz extends TelaBase {
    private ComboBox<Aula> aulas;
    private Button iniciar;
    private Label tituloDaPergunta;
    private Label enunciado;
    private Button[] alternativas = new Button[4];
    private Label explicacao;
    private Button proxima;
    private TentativaQuiz tentativa;
    private int indicePergunta;

    public TelaResponderQuiz(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Quiz";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new ComboBox<>();
        aulas.getItems().setAll(getMateriaAberta().getAulas());
        aulas.setOnAction(new AcaoEscolherAulaParaQuiz(this));
        iniciar = new Button("Iniciar quiz");
        iniciar.getStyleClass().add("botao-principal");
        iniciar.setOnAction(new AcaoIniciarQuiz(this));
        HBox escolha = new HBox(10);
        escolha.getChildren().addAll(new Label("Aula"), aulas, iniciar);

        tituloDaPergunta = new Label();
        tituloDaPergunta.getStyleClass().add("titulo-cartao");
        enunciado = new Label();
        enunciado.setWrapText(true);
        enunciado.getStyleClass().add("enunciado");

        VBox respostas = new VBox(8);
        for (int i = 0; i < 4; i++) {
            alternativas[i] = new Button();
            alternativas[i].getStyleClass().add("alternativa");
            alternativas[i].setWrapText(true);
            alternativas[i].setOnAction(new AcaoResponderAlternativa(this, i));
            respostas.getChildren().add(alternativas[i]);
        }

        explicacao = new Label();
        explicacao.setWrapText(true);
        proxima = new Button("Proxima pergunta");
        proxima.setOnAction(new AcaoProximaPergunta(this));

        VBox pergunta = new VBox(12);
        pergunta.getChildren().addAll(tituloDaPergunta, enunciado, respostas, explicacao, proxima);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(escolha, cartao("Pergunta", pergunta));
        aulas.getSelectionModel().selectFirst();
        atualizarDisponibilidade();
        return conteudo;
    }

    /** Ao trocar de aula, mostra se o quiz dela esta pronto e abandona a tentativa em andamento. */
    public void atualizarDisponibilidade() {
        tentativa = null;
        esconderAlternativas();
        explicacao.setText("");
        proxima.setDisable(true);
        Quiz quiz = quizDaAula();
        if (quiz == null) {
            tituloDaPergunta.setText("Esta aula ainda nao tem quiz.");
            enunciado.setText("Escolha outra aula ou aguarde o professor.");
            iniciar.setDisable(true);
            return;
        }
        if (!quiz.estaProntoParaResponder()) {
            tituloDaPergunta.setText("Quiz em preparacao: " + quiz.getTitulo());
            enunciado.setText("O professor ainda esta cadastrando as perguntas.");
            iniciar.setDisable(true);
            return;
        }
        tituloDaPergunta.setText(quiz.getTitulo() + " (" + quiz.getPerguntas().size() + " pergunta(s))");
        enunciado.setText(quiz.getDescricao());
        iniciar.setDisable(false);
    }

    public void iniciar() {
        try {
            tentativa = getSistema().getQuizzes().iniciarTentativaQuiz(getUsuarioLogado(), getMateriaAberta(), quizDaAula());
            indicePergunta = 0;
            iniciar.setDisable(true);
            mostrarPergunta();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void responder(int indice) {
        PerguntaQuiz pergunta = tentativa.getQuiz().getPerguntas().get(indicePergunta);
        AlternativaQuiz escolhida = pergunta.getAlternativas().get(indice);
        try {
            getSistema().getQuizzes().registrarRespostaQuiz(getUsuarioLogado(), tentativa, pergunta, escolhida);
            for (Button alternativa : alternativas) {
                alternativa.setDisable(true);
            }
            if (escolhida.isCorreta()) {
                explicacao.getStyleClass().setAll("label", "mensagem-sucesso");
                explicacao.setText("Certo! " + escolhida.getExplicacao());
            } else {
                explicacao.getStyleClass().setAll("label", "mensagem-erro");
                explicacao.setText("Nao foi dessa vez. " + escolhida.getExplicacao());
            }
            proxima.setDisable(false);
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void proximaPergunta() {
        indicePergunta++;
        mostrarPergunta();
    }

    private void mostrarPergunta() {
        Quiz quiz = tentativa.getQuiz();
        explicacao.setText("");
        explicacao.getStyleClass().setAll("label");
        proxima.setDisable(true);
        if (indicePergunta == quiz.getPerguntas().size()) {
            finalizar();
            return;
        }
        PerguntaQuiz pergunta = quiz.getPerguntas().get(indicePergunta);
        tituloDaPergunta.setText("Pergunta " + (indicePergunta + 1) + " de " + quiz.getPerguntas().size()
                + " (" + pergunta.getDificuldade() + ")");
        enunciado.setText(pergunta.getEnunciado());
        for (int i = 0; i < 4; i++) {
            char letra = (char) ('A' + i);
            alternativas[i].setText(letra + ") " + pergunta.getAlternativas().get(i).getTexto());
            alternativas[i].setVisible(true);
            alternativas[i].setManaged(true);
            alternativas[i].setDisable(false);
        }
    }

    private void finalizar() {
        try {
            getSistema().getQuizzes().finalizarTentativaQuiz(getUsuarioLogado(), tentativa);
            esconderAlternativas();
            tituloDaPergunta.setText("Quiz finalizado");
            enunciado.setText("Voce acertou " + tentativa.getAcertos() + " de " + tentativa.getTotalPerguntas()
                    + " (" + String.format("%.1f", tentativa.getPercentualAcertos()) + "%).");
            iniciar.setDisable(false);
            mostrarSucesso("Tentativa registrada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void esconderAlternativas() {
        for (Button alternativa : alternativas) {
            alternativa.setVisible(false);
            alternativa.setManaged(false);
        }
    }

    private Quiz quizDaAula() {
        if (aulas.getValue() == null) {
            return null;
        }
        return aulas.getValue().getQuiz();
    }
}
