package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Usuario;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaComBusca;
import view.TelaBase;

import java.util.ArrayList;

/**
 * Contas de usuario (RF05J). Conta criada aqui exige troca de senha no primeiro acesso (RN02J).
 * Usuario com historico nao e removido: o banco recusa e a tela sugere desativar.
 */
public class TelaUsuarios extends TelaBase {
    private TabelaComBusca<LinhaUsuario> usuarios;
    private TextField nome;
    private TextField login;
    private PasswordField senha;
    private ComboBox<String> perfil;

    public TelaUsuarios(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Usuarios";
    }

    @Override
    protected Node montarConteudo() {
        usuarios = new TabelaComBusca<>("Buscar por nome, login ou perfil");
        usuarios.adicionarColuna("Nome", "nome");
        usuarios.adicionarColuna("Login", "login");
        usuarios.adicionarColuna("Perfil", "perfil");
        usuarios.adicionarColuna("Situacao", "situacao");

        Button desativar = new Button("Desativar");
        desativar.setOnAction(new AcaoDesativarUsuario(this));
        Button remover = new Button("Remover");
        remover.setOnAction(new AcaoRemoverUsuario(this));
        HBox acoesDaLista = new HBox(8);
        acoesDaLista.getChildren().addAll(desativar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(usuarios, acoesDaLista);

        HBox conteudo = ladoALado(cartao("Usuarios cadastrados", lista), cartao("Nova conta", montarFormulario()));
        atualizar();
        return conteudo;
    }

    private VBox montarFormulario() {
        nome = new TextField();
        login = new TextField();
        senha = new PasswordField();
        perfil = new ComboBox<>();
        perfil.getItems().addAll("Docente", "Monitor", "Aluno");
        perfil.getSelectionModel().selectFirst();
        Button cadastrar = new Button("Criar conta");
        cadastrar.getStyleClass().add("botao-principal");
        cadastrar.setOnAction(new AcaoCadastrarUsuario(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome completo", nome);
        formulario.adicionarCampo("Login", login);
        formulario.adicionarCampo("Senha provisoria", senha);
        formulario.adicionarCampo("Perfil", perfil);
        formulario.adicionarBotoes(cadastrar);

        Label aviso = new Label("A pessoa troca a senha provisoria no primeiro acesso.");
        aviso.setWrapText(true);
        aviso.getStyleClass().add("texto-secundario");
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(formulario, aviso);
        return caixa;
    }

    public void cadastrar() {
        try {
            getSistema().getUsuarios().cadastrarUsuarioPeloCargo(getUsuarioLogado(), nome.getText(), login.getText(),
                    senha.getText(), perfil.getValue());
            String criado = nome.getText().trim();
            nome.setText("");
            login.setText("");
            senha.setText("");
            atualizar();
            mostrarSucesso("Conta de " + criado + " criada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaDesativar() {
        LinhaUsuario linha = usuarios.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um usuario na tabela.");
            return;
        }
        pedirConfirmacao("Desativar a conta de " + linha.getNome() + "? A pessoa nao consegue mais entrar.",
                new AcaoConfirmarDesativarUsuario(this));
    }

    public void desativar() {
        try {
            LinhaUsuario linha = usuarios.getSelecionado();
            getSistema().getUsuarios().desativarUsuario(getUsuarioLogado(), linha.getUsuario());
            atualizar();
            mostrarSucesso("Conta de " + linha.getNome() + " desativada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        LinhaUsuario linha = usuarios.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um usuario na tabela.");
            return;
        }
        pedirConfirmacao("Remover a conta de " + linha.getNome() + "?", new AcaoConfirmarRemoverUsuario(this));
    }

    public void remover() {
        try {
            LinhaUsuario linha = usuarios.getSelecionado();
            getSistema().getUsuarios().removerUsuario(getUsuarioLogado(), linha.getUsuario());
            atualizar();
            mostrarSucesso("Conta de " + linha.getNome() + " removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        ArrayList<LinhaUsuario> linhas = new ArrayList<>();
        for (Usuario usuario : getSistema().getUsuarios().listarUsuarios()) {
            linhas.add(new LinhaUsuario(usuario));
        }
        usuarios.setItens(linhas);
    }
}
