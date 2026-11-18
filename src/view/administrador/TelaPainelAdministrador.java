package view.administrador;

import controller.administrador.PainelAdministradorController;
import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.LogAuditoria;
import model.Perfil;
import view.CartaoIndicador;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;
import java.util.HashMap;

/** Painel inicial do Administrador: indicadores do sistema e as ultimas acoes registradas no log. */
public class TelaPainelAdministrador extends TelaBase {
    private static final int ACOES_NO_PAINEL = 15;

    public TelaPainelAdministrador(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Painel do administrador";
    }

    @Override
    protected Node montarConteudo() {
        VBox conteudo = new VBox(16);
        try {
            PainelAdministradorController painel = getSistema().getPainelAdministrador();
            HashMap<Perfil, Integer> porPerfil = painel.contarUsuariosPorPerfil(getUsuarioLogado());
            HBox meio = ladoALado(cartao("Ultimas acoes", montarUltimasAcoes(painel)),
                    cartao("Contas por perfil", montarGrafico(porPerfil)));
            conteudo.getChildren().addAll(montarIndicadores(painel, porPerfil), meio);
        } catch (MindDebugException erro) {
            Label aviso = new Label(erro.getMessage());
            aviso.getStyleClass().add("mensagem-erro");
            conteudo.getChildren().add(aviso);
        }
        return conteudo;
    }

    private FlowPane montarIndicadores(PainelAdministradorController painel, HashMap<Perfil, Integer> porPerfil) {
        FlowPane indicadores = new FlowPane(12, 12);
        indicadores.getChildren().addAll(
                new CartaoIndicador("Alunos", texto(porPerfil.get(Perfil.ALUNO))),
                new CartaoIndicador("Professores", texto(porPerfil.get(Perfil.PROFESSOR))),
                new CartaoIndicador("Monitores", texto(porPerfil.get(Perfil.MONITOR))),
                new CartaoIndicador("Cursos", String.valueOf(painel.contarCursos())),
                new CartaoIndicador("Disciplinas", String.valueOf(painel.contarDisciplinas())),
                new CartaoIndicador("Disciplinas sem professor", String.valueOf(painel.contarDisciplinasSemProfessor())),
                new CartaoIndicador("Contas desativadas", String.valueOf(painel.contarContasDesativadas())),
                new CartaoIndicador("Trocas de senha pendentes", String.valueOf(painel.contarTrocasDeSenhaPendentes())),
                new CartaoIndicador("Simulados aplicados", String.valueOf(painel.contarSimuladosAplicados())),
                new CartaoIndicador("Planos abertos", String.valueOf(painel.contarPlanos(false))),
                new CartaoIndicador("Planos concluidos", String.valueOf(painel.contarPlanos(true))),
                new CartaoIndicador("Ganho dos planos", ganhoMedio(painel)));
        return indicadores;
    }

    /** Antes x depois de todos os planos medidos, em pontos percentuais. */
    private String ganhoMedio(PainelAdministradorController painel) {
        if (painel.contarPlanosComGanhoMedido() == 0) {
            return "Sem dados";
        }
        return String.format("%+.0f p.p.", painel.calcularGanhoMedioDosPlanos());
    }

    private BarChart<String, Number> montarGrafico(HashMap<Perfil, Integer> porPerfil) {
        CategoryAxis eixoPerfis = new CategoryAxis();
        eixoPerfis.setAnimated(false);
        int maior = 0;
        for (Perfil perfil : Perfil.values()) {
            if (numero(porPerfil.get(perfil)) > maior) {
                maior = numero(porPerfil.get(perfil));
            }
        }
        NumberAxis eixoQuantidade = new NumberAxis(0, maior + 1, 1);
        eixoQuantidade.setAnimated(false);
        eixoQuantidade.setLabel("Contas");
        eixoQuantidade.setMinorTickCount(0);

        BarChart<String, Number> grafico = new BarChart<>(eixoPerfis, eixoQuantidade);
        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setPrefSize(380, 300);
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Perfil perfil : Perfil.values()) {
            serie.getData().add(new XYChart.Data<String, Number>(perfil.getNome(), numero(porPerfil.get(perfil))));
        }
        grafico.getData().add(serie);
        return grafico;
    }

    private TabelaSimples<LinhaLog> montarUltimasAcoes(PainelAdministradorController painel) {
        TabelaSimples<LinhaLog> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Quando", "quando");
        tabela.adicionarColuna("Usuario", "usuario");
        tabela.adicionarColuna("Acao", "acao");
        tabela.adicionarColuna("Detalhes", "detalhes");
        ArrayList<LinhaLog> linhas = new ArrayList<>();
        for (LogAuditoria log : painel.listarUltimasAcoes(getUsuarioLogado(), ACOES_NO_PAINEL)) {
            linhas.add(new LinhaLog(log));
        }
        tabela.setItens(linhas);
        return tabela;
    }

    private int numero(Integer quantidade) {
        if (quantidade == null) {
            return 0;
        }
        return quantidade;
    }

    private String texto(Integer quantidade) {
        return String.valueOf(numero(quantidade));
    }
}
