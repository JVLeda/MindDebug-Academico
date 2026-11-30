package view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Formulario em duas colunas: rotulo a esquerda e campo a direita, uma linha por campo.
 * Os botoes ficam na ultima linha, alinhados a direita, com o principal por ultimo.
 */
public class Formulario extends GridPane {
    private int linha;

    public Formulario() {
        setHgap(12);
        setVgap(10);
    }

    public void adicionarCampo(String rotulo, Node campo) {
        Label texto = new Label(rotulo);
        texto.getStyleClass().add("rotulo");
        add(texto, 0, linha);
        add(campo, 1, linha);
        GridPane.setHgrow(campo, Priority.ALWAYS);
        linha++;
    }

    public void adicionarBotoes(Button... botoes) {
        HBox caixa = new HBox(8);
        caixa.setAlignment(Pos.CENTER_RIGHT);
        caixa.getChildren().addAll(botoes);
        add(caixa, 0, linha, 2, 1);
        linha++;
    }

    public void adicionarLinhaInteira(Node conteudo) {
        add(conteudo, 0, linha, 2, 1);
        linha++;
    }
}
