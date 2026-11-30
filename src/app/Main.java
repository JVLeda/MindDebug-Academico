package app;

import javafx.application.Application;

// O main fica fora da classe que estende Application para o JavaFX de src/lib abrir sem configuracao extra.
public class Main {

    public static void main(String[] args) {
        Application.launch(AplicacaoMindDebug.class, args);
    }
}
