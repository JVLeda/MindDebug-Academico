package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Monitor;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

/**
 * Monitores que atendem a disciplina (RF4A), sem repetir o mesmo monitor. O professor da disciplina
 * e o administrador (enturmacao, RF05J) podem vincular um monitor existente ou cadastrar um novo.
 */
public class TelaMonitoresDaMateria extends TelaBase {
    private ListView<Monitor> monitoresDaMateria;
    private ComboBox<Monitor> todosOsMonitores;
    private TextField nome;
    private TextField login;
    private PasswordField senha;
    private TextField tipo;

    public TelaMonitoresDaMateria(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Monitores da disciplina";
    }

    @Override
    protected Node montarConteudo() {
        monitoresDaMateria = new ListView<>();
        monitoresDaMateria.setPrefHeight(240);
        Button remover = new Button("Tirar da disciplina");
        remover.setOnAction(new AcaoRemoverMonitorDaMateria(this));
        VBox lista = new VBox(10);
        lista.getChildren().addAll(monitoresDaMateria, remover);

        todosOsMonitores = new ComboBox<>();
        todosOsMonitores.setMaxWidth(Double.MAX_VALUE);
        Button vincular = new Button("Vincular monitor");
        vincular.getStyleClass().add("botao-principal");
        vincular.setOnAction(new AcaoVincularMonitor(this));
        Formulario formularioVincular = new Formulario();
        formularioVincular.adicionarCampo("Monitor", todosOsMonitores);
        formularioVincular.adicionarBotoes(vincular);

        VBox formularios = new VBox(16);
        formularios.getChildren().addAll(cartao("Vincular monitor ja cadastrado", formularioVincular),
                cartao("Cadastrar novo monitor", montarFormularioNovo()));

        HBox conteudo = ladoALado(cartao("Monitores desta disciplina", lista), formularios);
        atualizar();
        return conteudo;
    }

    private Formulario montarFormularioNovo() {
        nome = new TextField();
        login = new TextField();
        senha = new PasswordField();
        tipo = new TextField("Bolsista");
        Button cadastrar = new Button("Cadastrar e vincular");
        cadastrar.getStyleClass().add("botao-principal");
        cadastrar.setOnAction(new AcaoCadastrarMonitor(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Login", login);
        formulario.adicionarCampo("Senha provisoria", senha);
        formulario.adicionarCampo("Tipo", tipo);
        formulario.adicionarBotoes(cadastrar);
        return formulario;
    }

    public void vincular() {
        try {
            Monitor monitor = todosOsMonitores.getValue();
            if (monitor == null) {
                mostrarErro("Escolha um monitor.");
                return;
            }
            getSistema().getMonitoresDaMateria().adicionarMonitorNaMateria(getUsuarioLogado(), getMateriaAberta(), monitor);
            atualizar();
            mostrarSucesso(monitor.getNome() + " atende esta disciplina.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void cadastrar() {
        try {
            Monitor monitor = getSistema().getUsuarios().cadastrarMonitor(getUsuarioLogado(), nome.getText(),
                    login.getText(), login.getText().trim() + "@minddebug.edu.br", senha.getText(), tipo.getText());
            getSistema().getMonitoresDaMateria().adicionarMonitorNaMateria(getUsuarioLogado(), getMateriaAberta(), monitor);
            nome.setText("");
            login.setText("");
            senha.setText("");
            atualizar();
            mostrarSucesso("Monitor " + monitor.getNome() + " cadastrado e vinculado. Ele troca a senha no primeiro acesso.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Monitor monitor = monitoresDaMateria.getSelectionModel().getSelectedItem();
        if (monitor == null) {
            mostrarErro("Escolha um monitor na lista.");
            return;
        }
        pedirConfirmacao("Tirar " + monitor.getNome() + " desta disciplina?", new AcaoConfirmarRemoverMonitor(this));
    }

    public void remover() {
        try {
            getSistema().getMonitoresDaMateria().removerMonitorDaMateria(getUsuarioLogado(), getMateriaAberta(),
                    monitoresDaMateria.getSelectionModel().getSelectedItem());
            atualizar();
            mostrarSucesso("Monitor retirado da disciplina.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        monitoresDaMateria.getItems().setAll(getMateriaAberta().getMonitores());
        todosOsMonitores.getItems().setAll(getSistema().getUsuarios().listarMonitores());
        todosOsMonitores.getSelectionModel().selectFirst();
    }
}
