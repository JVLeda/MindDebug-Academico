package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Curso;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

/** Cadastro de cursos e de periodos, modulo do Administrador (RF04J). */
public class TelaCursosPeriodos extends TelaBase {
    private Validador validador = new Validador();
    private ListView<Curso> cursos;
    private TextField nomeCurso;
    private TextField sigla;
    private TextField area;
    private TextField cargaHoraria;
    private TextField coordenador;
    private ComboBox<Curso> cursoDoPeriodo;
    private TextField numeroPeriodo;
    private TextField nomePeriodo;

    public TelaCursosPeriodos(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Cursos e periodos";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ListView<>();
        cursos.setPrefHeight(220);
        cursoDoPeriodo = new ComboBox<>();
        cursoDoPeriodo.setMaxWidth(Double.MAX_VALUE);
        atualizarCursos();

        VBox novoCurso = cartao("Novo curso", montarFormularioCurso());
        VBox novoPeriodo = cartao("Novo periodo", montarFormularioPeriodo());
        HBox formularios = new HBox(16);
        formularios.getChildren().addAll(novoCurso, novoPeriodo);
        HBox.setHgrow(novoCurso, Priority.ALWAYS);
        HBox.setHgrow(novoPeriodo, Priority.ALWAYS);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Cursos cadastrados", cursos), formularios);
        return conteudo;
    }

    private Formulario montarFormularioCurso() {
        nomeCurso = new TextField();
        sigla = new TextField();
        area = new TextField("Ciencias Exatas");
        cargaHoraria = new TextField("3600");
        coordenador = new TextField();
        Button limpar = new Button("Limpar");
        limpar.setOnAction(new AcaoLimparCurso(this));
        Button salvar = new Button("Salvar curso");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarCurso(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nomeCurso);
        formulario.adicionarCampo("Sigla", sigla);
        formulario.adicionarCampo("Area do conhecimento", area);
        formulario.adicionarCampo("Carga horaria", cargaHoraria);
        formulario.adicionarCampo("Coordenador", coordenador);
        formulario.adicionarBotoes(limpar, salvar);
        return formulario;
    }

    private Formulario montarFormularioPeriodo() {
        numeroPeriodo = new TextField("1");
        nomePeriodo = new TextField();
        Button limpar = new Button("Limpar");
        limpar.setOnAction(new AcaoLimparPeriodo(this));
        Button salvar = new Button("Salvar periodo");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarPeriodo(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Curso", cursoDoPeriodo);
        formulario.adicionarCampo("Numero do periodo", numeroPeriodo);
        formulario.adicionarCampo("Nome", nomePeriodo);
        formulario.adicionarBotoes(limpar, salvar);
        return formulario;
    }

    public void salvarCurso() {
        try {
            int carga = validador.inteiro(cargaHoraria.getText(), "Carga horaria");
            Curso curso = getSistema().getEstrutura().criarCurso(getUsuarioLogado(), nomeCurso.getText(),
                    sigla.getText(), area.getText(), carga, coordenador.getText());
            limparCurso();
            atualizarCursos();
            mostrarSucesso("Curso " + curso.getSigla() + " cadastrado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void salvarPeriodo() {
        try {
            int numero = validador.inteiro(numeroPeriodo.getText(), "Numero do periodo");
            getSistema().getEstrutura().criarPeriodo(getUsuarioLogado(), cursoDoPeriodo.getValue(), numero,
                    nomePeriodo.getText());
            limparPeriodo();
            mostrarSucesso("Periodo cadastrado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void limparCurso() {
        nomeCurso.setText("");
        sigla.setText("");
        coordenador.setText("");
    }

    public void limparPeriodo() {
        nomePeriodo.setText("");
    }

    private void atualizarCursos() {
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursos());
        Curso escolhido = cursoDoPeriodo.getValue();
        cursoDoPeriodo.getItems().setAll(getSistema().getEstrutura().listarCursos());
        if (escolhido != null) {
            cursoDoPeriodo.setValue(escolhido);
        } else {
            cursoDoPeriodo.getSelectionModel().selectFirst();
        }
    }
}
