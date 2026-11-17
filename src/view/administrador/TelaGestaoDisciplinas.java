package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Materia;
import model.Periodo;
import model.Professor;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

/** Disciplinas de cada periodo e o professor responsavel, um por vez (prova 2 de ES). */
public class TelaGestaoDisciplinas extends TelaBase {
    private ComboBox<Curso> cursos;
    private ComboBox<Periodo> periodos;
    private TabelaSimples<Materia> disciplinas;
    private TextField nome;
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

        disciplinas = new TabelaSimples<>();
        disciplinas.adicionarColuna("Disciplina", "nome");
        disciplinas.adicionarColuna("Professor responsavel", "professor");

        Formulario filtros = new Formulario();
        filtros.adicionarCampo("Curso", cursos);
        filtros.adicionarCampo("Periodo", periodos);

        Button removerProfessor = new Button("Tirar o professor");
        removerProfessor.setOnAction(new AcaoRemoverProfessorDaDisciplina(this));
        Button remover = new Button("Remover disciplina");
        remover.setOnAction(new AcaoRemoverDisciplina(this));
        HBox acoesDaLista = new HBox(8);
        acoesDaLista.getChildren().addAll(removerProfessor, remover);

        VBox lista = new VBox(10);
        lista.getChildren().addAll(filtros, disciplinas, acoesDaLista);

        HBox conteudo = ladoALado(cartao("Disciplinas do periodo", lista), cartao("Cadastro", montarFormulario()));
        cursos.getSelectionModel().selectFirst();
        atualizarPeriodos();
        return conteudo;
    }

    private Formulario montarFormulario() {
        nome = new TextField();
        professores = new ComboBox<>();
        professores.getItems().setAll(getSistema().getUsuarios().listarProfessores());
        professores.getSelectionModel().selectFirst();
        professores.setMaxWidth(Double.MAX_VALUE);

        Button limpar = new Button("Limpar");
        limpar.setOnAction(new AcaoLimparDisciplina(this));
        Button salvar = new Button("Cadastrar disciplina");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarDisciplina(this));
        Button designar = new Button("Designar para a selecionada");
        designar.setOnAction(new AcaoDesignarProfessor(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome da disciplina", nome);
        formulario.adicionarCampo("Professor", professores);
        formulario.adicionarBotoes(limpar, salvar);
        formulario.adicionarBotoes(designar);
        return formulario;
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
            return;
        }
        disciplinas.setItens(periodos.getValue().getMaterias());
        disciplinas.refresh();
    }

    public void salvar() {
        try {
            Materia materia = getSistema().getEstrutura().criarMateria(getUsuarioLogado(), periodos.getValue(),
                    nome.getText(), professores.getValue());
            nome.setText("");
            atualizarDisciplinas();
            mostrarSucesso("Disciplina " + materia.getNome() + " cadastrada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void designarProfessor() {
        Materia materia = disciplinas.getSelecionado();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na tabela.");
            return;
        }
        try {
            getSistema().getEstrutura().designarProfessorNaMateria(getUsuarioLogado(), materia, professores.getValue());
            atualizarDisciplinas();
            mostrarSucesso("Professor designado para " + materia.getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void removerProfessor() {
        Materia materia = disciplinas.getSelecionado();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na tabela.");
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
        Materia materia = disciplinas.getSelecionado();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na tabela.");
            return;
        }
        pedirConfirmacao("Remover a disciplina " + materia.getNome() + "?", new AcaoConfirmarRemoverDisciplina(this));
    }

    public void remover() {
        try {
            Materia materia = disciplinas.getSelecionado();
            getSistema().getEstrutura().removerMateria(getUsuarioLogado(), periodos.getValue(), materia);
            atualizarDisciplinas();
            mostrarSucesso("Disciplina removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void limpar() {
        nome.setText("");
    }
}
