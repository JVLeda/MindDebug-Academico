package view;

import controller.SistemaMindDebug;
import excecao.MindDebugException;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.ItemMenu;
import model.Materia;
import model.Usuario;
import view.administrador.TelaCursos;
import view.administrador.TelaEnturmacao;
import view.administrador.TelaGestaoDisciplinas;
import view.administrador.TelaPainelAdministrador;
import view.administrador.TelaPeriodos;
import view.administrador.TelaPermissoes;
import view.administrador.TelaUsuarios;
import view.aluno.TelaCandidatura;
import view.aluno.TelaFeedback;
import view.aluno.TelaMinhasAtividades;
import view.aluno.TelaMeusSimulados;
import view.aluno.TelaMinhasAulas;
import view.comum.TelaCadastroAluno;
import view.comum.TelaChat;
import view.comum.TelaChatsPorAula;
import view.comum.TelaEscolherDisciplina;
import view.comum.TelaGruposEConversas;
import view.comum.TelaLogin;
import view.comum.TelaMateriais;
import view.comum.TelaResultadosSimulados;
import view.comum.TelaSemPermissao;
import view.comum.TelaTrocaSenha;
import view.monitor.TelaMeusHorarios;
import view.monitor.TelaMonitoria;
import view.professor.TelaAtividadesDosGrupos;
import view.professor.TelaAulas;
import view.professor.TelaBancoDeQuestoes;
import view.professor.TelaDashboard;
import view.professor.TelaGruposEstudo;
import view.professor.TelaHorariosDosMonitores;
import view.professor.TelaMonitoresDaMateria;
import view.professor.TelaPlanosReforco;
import view.professor.TelaSimulados;

import java.net.URL;
import java.util.ArrayList;

public class JanelaPrincipal {
    private Stage palco;
    private Scene cena;
    private SistemaMindDebug sistema;
    private Usuario usuarioLogado;
    private Materia materiaAberta;
    private ItemMenu itemAberto;
    private BorderPane layout;
    private VBox menu;
    private ScrollPane rolagemDoMenu;

    public JanelaPrincipal(Stage palco, SistemaMindDebug sistema) {
        this.palco = palco;
        this.sistema = sistema;
        cena = new Scene(new StackPane(), 1200, 760);
        aplicarEstilo(cena);
        palco.setTitle("MindDebug");
        palco.setMinWidth(980);
        palco.setMinHeight(640);
        palco.setScene(cena);
    }

    public static void aplicarEstilo(Scene cena) {
        URL estilo = JanelaPrincipal.class.getResource("minddebug.css");
        if (estilo != null) {
            cena.getStylesheets().add(estilo.toExternalForm());
        }
    }

    public void mostrar() {
        mostrarLogin();
        palco.show();
    }

    public void mostrarLogin() {
        usuarioLogado = null;
        materiaAberta = null;
        itemAberto = null;
        mostrarTelaDeEntrada(new TelaLogin(this));
    }

    public void mostrarCadastroAluno() {
        mostrarTelaDeEntrada(new TelaCadastroAluno(this));
    }

    // RN02J: a troca obrigatoria de senha acontece antes de liberar o menu.
    public void entrar(Usuario usuario) {
        usuarioLogado = usuario;
        if (usuario.isTrocaDeSenhaObrigatoria()) {
            mostrarTelaDeEntrada(new TelaTrocaSenha(this, true));
        } else {
            iniciarSessao();
        }
    }

    public void iniciarSessao() {
        materiaAberta = null;
        layout = new BorderPane();
        rolagemDoMenu = null;
        cena.setRoot(layout);
        abrir(usuarioLogado.getItensDeMenu().get(0));
    }

    public void abrirMateria(Materia materia) {
        materiaAberta = materia;
        abrir(usuarioLogado.getItensDaMateria().get(0));
    }

    public void abrir(ItemMenu item) {
        itemAberto = item;
        atualizarCabecalhoEMenu();
        if (podeAbrir(item)) {
            try {
                layout.setCenter(criarTela(item).montarTela());
            } catch (MindDebugException erro) {
                itemAberto = null;
                atualizarCabecalhoEMenu();
                layout.setCenter(new TelaSemPermissao(this).montarTela());
            }
        } else {
            itemAberto = null;
            atualizarCabecalhoEMenu();
            layout.setCenter(new TelaSemPermissao(this).montarTela());
        }
    }

    public void mostrarTrocaDeSenha() {
        itemAberto = null;
        atualizarCabecalhoEMenu();
        layout.setCenter(new TelaTrocaSenha(this, false).montarTela());
    }

    public void sair() {
        mostrarLogin();
    }

    public SistemaMindDebug getSistema() {
        return sistema;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public Materia getMateriaAberta() {
        return materiaAberta;
    }

    private boolean podeAbrir(ItemMenu item) {
        if (usuarioLogado.getItensDeMenu().contains(item)) {
            return true;
        }
        return materiaAberta != null && usuarioLogado.getItensDaMateria().contains(item);
    }

    private TelaBase criarTela(ItemMenu item) {
        switch (item) {
            case ABRIR_DISCIPLINA:
                return new TelaEscolherDisciplina(this);
            case MEUS_HORARIOS:
                return new TelaMeusHorarios(this);
            case MINHAS_AULAS:
                return new TelaMinhasAulas(this);
            case HORARIOS_MONITORES:
                return new TelaHorariosDosMonitores(this);
            case ATIVIDADES_GRUPOS:
                return new TelaAtividadesDosGrupos(this);
            case MINHAS_ATIVIDADES:
                return new TelaMinhasAtividades(this);
            case GRUPOS_CONVERSAS:
                return new TelaGruposEConversas(this);
            case CANDIDATURA:
                return new TelaCandidatura(this);
            case DASHBOARD:
                return new TelaDashboard(this);
            case FEEDBACK:
                return new TelaFeedback(this);
            case AULAS:
                return new TelaAulas(this);
            case MONITORES:
                return new TelaMonitoresDaMateria(this);
            case GRUPOS:
                return new TelaGruposEstudo(this);
            case MONITORIA:
                return new TelaMonitoria(this);
            case MATERIAIS:
                return new TelaMateriais(this);
            case CHAT_GERAL:
                return new TelaChat(this, "Chat geral", materiaAberta.getChatGeral());
            case CHAT_EQUIPE:
                return new TelaChat(this, "Chat da equipe", materiaAberta.getChatEquipe());
            case CHATS_POR_AULA:
                return new TelaChatsPorAula(this);
            case BANCO_DE_QUESTOES:
                return new TelaBancoDeQuestoes(this);
            case SIMULADOS:
                return new TelaSimulados(this);
            case RESULTADOS_SIMULADOS:
                return new TelaResultadosSimulados(this);
            case PLANOS_REFORCO:
                return new TelaPlanosReforco(this);
            case MEUS_SIMULADOS:
                return new TelaMeusSimulados(this);
            default:
                return criarTelaDeAdministracao(item);
        }
    }

    private TelaBase criarTelaDeAdministracao(ItemMenu item) {
        switch (item) {
            case PAINEL_ADMINISTRADOR:
                return new TelaPainelAdministrador(this);
            case CURSOS:
                return new TelaCursos(this);
            case PERIODOS:
                return new TelaPeriodos(this);
            case DISCIPLINAS:
                return new TelaGestaoDisciplinas(this);
            case USUARIOS:
                return new TelaUsuarios(this);
            case PERMISSOES:
                return new TelaPermissoes(this);
            case ENTURMACAO:
                return new TelaEnturmacao(this);
            default:
                return new TelaSemPermissao(this);
        }
    }

    private void mostrarTelaDeEntrada(TelaBase tela) {
        VBox cartao = new VBox();
        cartao.getStyleClass().add("cartao-entrada");
        cartao.setMaxWidth(500);
        cartao.setMaxHeight(Region.USE_PREF_SIZE);
        cartao.getChildren().add(tela.montarTela());

        StackPane fundo = new StackPane();
        fundo.getStyleClass().add("fundo-entrada");
        fundo.getChildren().add(cartao);
        cena.setRoot(fundo);
    }

    private void atualizarCabecalhoEMenu() {
        layout.setTop(montarCabecalho());
        montarMenu();
    }

    private BorderPane montarCabecalho() {
        Label saudacao = new Label("Ola, " + usuarioLogado.getNome());
        saudacao.getStyleClass().add("saudacao");
        VBox esquerda = new VBox(2);
        esquerda.getChildren().add(saudacao);
        if (materiaAberta != null) {
            Label disciplina = new Label("Disciplina aberta: " + materiaAberta.getNome());
            disciplina.getStyleClass().add("disciplina-aberta");
            esquerda.getChildren().add(disciplina);
        }

        Label perfil = new Label(usuarioLogado.getCargo());
        perfil.getStyleClass().add("perfil");
        Button trocarSenha = new Button("Trocar senha");
        trocarSenha.getStyleClass().add("botao-cabecalho");
        trocarSenha.setOnAction(new AcaoTrocarMinhaSenha(this));
        Button sair = new Button("Sair");
        sair.getStyleClass().add("botao-cabecalho");
        sair.setOnAction(new AcaoSair(this));

        HBox direita = new HBox(10);
        direita.setAlignment(Pos.CENTER_RIGHT);
        direita.getChildren().addAll(perfil, trocarSenha, sair);

        BorderPane cabecalho = new BorderPane();
        cabecalho.getStyleClass().add("cabecalho");
        cabecalho.setLeft(esquerda);
        cabecalho.setRight(direita);
        return cabecalho;
    }

    private void montarMenu() {
        double posicao = 0;
        if (rolagemDoMenu != null) {
            posicao = rolagemDoMenu.getVvalue();
        }
        menu = new VBox();
        menu.getStyleClass().add("menu-lateral");
        rolagemDoMenu = new ScrollPane(menu);
        rolagemDoMenu.setFitToWidth(true);
        rolagemDoMenu.setFitToHeight(true);
        rolagemDoMenu.getStyleClass().add("rolagem-menu");
        rolagemDoMenu.setVvalue(posicao);
        layout.setLeft(rolagemDoMenu);
        Label logo = new Label("MindDebug");
        logo.getStyleClass().add("logo-menu");
        menu.getChildren().add(logo);

        adicionarSecao("GERAL", usuarioLogado.getItensDeMenu());
        if (materiaAberta != null) {
            adicionarSecao(materiaAberta.getNome().toUpperCase(), usuarioLogado.getItensDaMateria());
        }
    }

    private void adicionarSecao(String titulo, ArrayList<ItemMenu> itens) {
        Label secao = new Label(titulo);
        secao.getStyleClass().add("secao-menu");
        secao.setWrapText(true);
        menu.getChildren().add(secao);
        for (ItemMenu item : itens) {
            Button botao = new Button(item.getNome());
            botao.getStyleClass().add("item-menu");
            if (item == itemAberto) {
                botao.getStyleClass().add("item-menu-ativo");
            }
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setOnAction(new AcaoAbrirItemMenu(this, item));
            menu.getChildren().add(botao);
        }
    }
}
