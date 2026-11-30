package view.comum;

import javafx.scene.Node;
import model.Aula;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

/** Acompanhamento dos quizzes para quem nao responde: tentativas e media de acertos por aula. */
public class TelaResultadosQuiz extends TelaBase {

    public TelaResultadosQuiz(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Resultados do quiz";
    }

    @Override
    protected Node montarConteudo() {
        TabelaSimples<LinhaResultadoQuiz> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Aula", "aula");
        tabela.adicionarColuna("Quiz", "quiz");
        tabela.adicionarColuna("Tentativas", "tentativas");
        tabela.adicionarColuna("Media de acertos", "mediaDeAcertos");

        ArrayList<LinhaResultadoQuiz> linhas = new ArrayList<>();
        for (Aula aula : getMateriaAberta().getAulas()) {
            linhas.add(new LinhaResultadoQuiz(aula));
        }
        tabela.setItens(linhas);
        return cartao("Quizzes por aula", tabela);
    }
}
