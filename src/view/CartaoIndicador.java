package view;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Cartao pequeno com o nome de um indicador e o valor em destaque. */
public class CartaoIndicador extends VBox {

    public CartaoIndicador(String titulo, String valor) {
        getStyleClass().add("indicador");
        Label rotulo = new Label(titulo);
        rotulo.getStyleClass().add("texto-secundario");
        Label numero = new Label(valor);
        numero.getStyleClass().add("valor-indicador");
        getChildren().addAll(rotulo, numero);
    }
}
