package view.comum;

import excecao.MindDebugException;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Chat;
import model.Mensagem;
import view.TelaBase;

/**
 * Mensagens de um chat com o campo de envio. E usado pelo chat geral, pelo chat da equipe
 * e pelo chat de cada aula. Quem pode apagar a mensagem de outra pessoa e decidido no controller.
 */
public class PainelChat extends VBox {
    private TelaBase tela;
    private Chat chat;
    private ListView<Mensagem> mensagens;
    private TextField texto;

    public PainelChat(TelaBase tela, Chat chat) {
        super(10);
        this.tela = tela;
        this.chat = chat;

        mensagens = new ListView<>();
        mensagens.setPrefHeight(360);
        texto = new TextField();
        texto.setPromptText("Escreva uma mensagem");
        texto.setOnAction(new AcaoEnviarMensagem(this));

        Button enviar = new Button("Enviar");
        enviar.getStyleClass().add("botao-principal");
        enviar.setOnAction(new AcaoEnviarMensagem(this));
        Button apagar = new Button("Apagar mensagem selecionada");
        apagar.setOnAction(new AcaoApagarMensagem(this));

        HBox envio = new HBox(8);
        envio.getChildren().addAll(texto, apagar, enviar);
        HBox.setHgrow(texto, Priority.ALWAYS);

        getChildren().addAll(mensagens, envio);
        atualizar();
    }

    public void enviar() {
        try {
            tela.getSistema().getChats().enviarMensagem(chat, tela.getUsuarioLogado(), texto.getText());
            texto.setText("");
            atualizar();
        } catch (MindDebugException erro) {
            tela.mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaApagar() {
        Mensagem mensagem = mensagens.getSelectionModel().getSelectedItem();
        if (mensagem == null) {
            tela.mostrarErro("Escolha uma mensagem na lista.");
            return;
        }
        tela.pedirConfirmacao("Apagar a mensagem de " + mensagem.getAutor().getNome() + "?",
                new AcaoConfirmarApagarMensagem(this));
    }

    public void apagar() {
        try {
            tela.getSistema().getChats().apagarMensagem(chat, tela.getUsuarioLogado(),
                    mensagens.getSelectionModel().getSelectedItem());
            atualizar();
            tela.mostrarSucesso("Mensagem apagada.");
        } catch (MindDebugException erro) {
            tela.mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        mensagens.getItems().setAll(chat.getMensagens());
        mensagens.scrollTo(mensagens.getItems().size());
    }
}
