package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Materia;
import model.Periodo;
import model.Professor;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

/**
 * Gestao de Disciplinas (RF04J): nome, codigo, carga horaria e o professor responsavel,
 * um por vez (prova 2 de ES). O professor de uma disciplina ja cadastrada muda por "Designar".
 */
public class TelaGestaoDisciplinas extends TelaBase {
    private Validador validador = new Validador();
    private ComboBox<Curso> cursos;
    private ComboBox<Periodo> periodos;
    private TabelaSimples<Materia> disciplinas;
    private Materia emEdicao;
    private Label modo;
    private TextField nome;
    private TextField codigo;
    private TextField cargaHoraria;
    private ComboBox<Professor> professores;

    public TelaGestaoDisciplinas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Gestao de disciplinas";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ComboBox<>();
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursos());
        cursos.setOnAction(new AcaoFiltrarCursoDasDisciplinas(this));
        periodos = new ComboBox<>();
        periodos.setOnAction(new AcaoFiltrarPeriodoDasDisciplinas(this));
        Formulario filtros = new Formulario();
        filtros.adicionarCampo("Curso", cursos);
        filtros.adicionarCampo("Periodo", periodos);

        disciplinas = new TabelaSimples<>();
        disciplinas.adicionarColuna("Codigo", "codigo");
        disciplinas.adicionarColuna("Disciplina", "nome");
        disciplinas.adicionarColuna("Carga horaria", "cargaHoraria");
        disciplinas.adicionarColuna("Professor responsavel", "professor");
        Button editar = new Button("Editar selecionada");
        editar.setOnAction(new AcaoEditarDisciplina(this));
        Button designar = new Button("Designar o professor escolhido");
        designar.setOnAction(new AcaoDesignarProfessor(this));
        Button removerProfessor = new Button("Tirar o professor");
        removerProfessor.setOnAction(new AcaoRemoverProfessorDaDisciplina(this));
        Button remover = new Button("Remover");
        remover.setOnAction(new AcaoRemoverDisciplina(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, designar, removerProfessor, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(filtros, disciplinas, acoes);

        HBox conteudo = ladoALado(cartao("Disciplinas do periodo", lista), cartao("Disciplina", montarFormulario()));
        cursos.getSelectionModel().selectFirst();
        atualizarPeriodos();
        novo();
        return conteudo;
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        modo.setWrapText(true);
        nome = new TextField();
        codigo = new TextField();
        cargaHoraria = new TextField();
        professores = new ComboBox<>();
        professores.getItems().setAll(getSistema().getUsuarios().listarProfessores());
        professores.setMaxWidth(Double.MAX_VALUE);
        Button limpar = new Button("Nova disciplina");
        limpar.setOnAction(new AcaoNovaDisciplina(this));
        Button salvar = new Button("Salvar");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarDisciplina(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Codigo", codigo);
        formulario.adicionarCampo("Carga horaria", cargaHoraria);
        formulario.adicionarCampo("Professor", professores);
        formulario.adicionarBotoes(limpar, salvar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario);
        return caixa;
    }

    public void atualizarPeriodos() {
        periodos.getItems().clear();
        if (cursos.getValue() != null) {
            periodos.getItems().setAll(cursos.getValue().getPeriodos());
        }
        periodos.getSelectionModel().selectFirst();
        atualizarDisciplinas();
    }

    public void atualizarDisciplinas() {
        if (periodos.getValue() == null) {
            disciplinas.getItems().clear();
        } else {
            disciplinas.setItens(periodos.getValue().getMaterias());
        }
        disciplinas.refresh();
        if (modo != null && emEdicao != null && !disciplinas.getItems().contains(emEdicao)) {
            novo();
        }
    }

    public void salvar() {
        try {
            int carga = validador.inteiro(cargaHoraria.getText(), "Carga horaria");
            if (emEdicao == null) {
                Materia materia = getSistema().getEstrutura().criarMateria(getUsuarioLogado(), periodos.getValue(),
                        nome.getText(), codigo.getText(), carga, professores.getValue());
                mostrarSucesso("Disciplina " + materia.getNome() + " cadastrada.");
            } else {
                getSistema().getEstrutura().atualizarMateria(getUsuarioLogado(), periodos.getValue(), emEdicao,
                        nome.getText(), codigo.getText(), carga);
                mostrarSucesso("Disciplina " + emEdicao.getNome() + " alterada.");
            }
            atualizarDisciplinas();
            novo();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionada() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        emEdicao = materia;
        modo.setText("Editando " + materia.getNome() + ". Para trocar o professor, use \"Designar\" na tabela.");
        nome.setText(materia.getNome());
        codigo.setText(materia.getCodigo());
        cargaHoraria.setText("");
        if (materia.getCargaHoraria() > 0) {
            cargaHoraria.setText(String.valueOf(materia.getCargaHoraria()));
        }
        professores.setValue(materia.getProfessor());
        professores.setDisable(true);
    }

    public void novo() {
        emEdicao = null;
        modo.setText("Nova disciplina no periodo escolhido.");
        nome.setText("");
        codigo.setText("");
        cargaHoraria.setText("");
        professores.setDisable(false);
        professores.getSelectionModel().selectFirst();
    }

    public void designarProfessor() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        try {
            getSistema().getEstrutura().designarProfessorNaMateria(getUsuarioLogado(), materia, professores.getValue());
            atualizarDisciplinas();
            mostrarSucesso(professores.getValue().getNome() + " agora e o professor de " + materia.getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void removerProfessor() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        try {
            getSistema().getEstrutura().removerProfessorDaMateria(getUsuarioLogado(), materia);
            atualizarDisciplinas();
            mostrarSucesso("A disciplina " + materia.getNome() + " ficou sem professor.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        pedirConfirmacao("Remover a disciplina " + materia.getNome() + "?", new AcaoConfirmarRemoverDisciplina(this));
    }

    public void remover() {
        try {
            Materia materia = disciplinas.getSelecionado();
            getSistema().getEstrutura().removerMateria(getUsuarioLogado(), periodos.getValue(), materia);
            atualizarDisciplinas();
            mostrarSucesso("Disciplina " + materia.getNome() + " removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private Materia disciplinaSelecionada() {
        Materia materia = disciplinas.getSelecionado();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na tabela.");
        }
        return materia;
    }
}
