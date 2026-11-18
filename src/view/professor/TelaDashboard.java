package view.professor;

import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import model.ItemMenu;
import model.Materia;
import model.Monitor;
import model.PlanoReforco;
import model.StatusAula;
import view.CartaoIndicador;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

/**
 * Dashboard de entendimento da disciplina: indicadores, media por aula, status das aulas e tabela.
 * Os calculos ficam no model (Materia e Aula); a tela so escreve os valores.
 * Feedback e anonimo: so aparecem medias da turma (RN3A).
 */
public class TelaDashboard extends TelaBase {

    public TelaDashboard(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Dashboard de entendimento";
    }

    @Override
    protected Node montarConteudo() {
        HBox graficos = ladoALado(cartao("Media por aula", montarGraficoDeMedias()),
                cartao("Status das aulas", montarGraficoDeStatus()));

        VBox conteudo = new VBox(16);
        Label alerta = montarAlerta();
        if (alerta != null) {
            conteudo.getChildren().add(alerta);
        }
        HBox atalhos = montarAtalhos();
        if (!atalhos.getChildren().isEmpty()) {
            conteudo.getChildren().add(atalhos);
        }
        HBox tabelaEMonitores = ladoALado(cartao("Aulas", montarTabela()), cartao("Monitores da disciplina", montarMonitores()));
        conteudo.getChildren().addAll(montarIndicadores(), graficos, tabelaEMonitores,
                cartao("Planos de reforco: antes x depois", montarPlanos()));
        return conteudo;
    }

    /** RF3A: aulas com media abaixo da esperada aparecem num aviso no topo do dashboard. */
    private Label montarAlerta() {
        String aulasAbaixo = "";
        int quantidade = 0;
        for (Aula aula : getMateriaAberta().getAulas()) {
            if (aula.precisaAcaoDeReforco()) {
                if (quantidade > 0) {
                    aulasAbaixo = aulasAbaixo + "; ";
                }
                aulasAbaixo = aulasAbaixo + aula.getTitulo() + " (media " + String.format("%.1f", aula.calcularMedia())
                        + ", esperada " + String.format("%.1f", aula.getMediaEsperada()) + ")";
                quantidade++;
            }
        }
        if (quantidade == 0) {
            return null;
        }
        Label alerta = new Label("Atencao: " + quantidade + " aula(s) abaixo da media esperada: " + aulasAbaixo + ".");
        alerta.setWrapText(true);
        alerta.setMaxWidth(Double.MAX_VALUE);
        alerta.getStyleClass().add("mensagem-aviso");
        return alerta;
    }

    /** Atalhos da prova 3 de ES, so para quem tem esses itens no menu. */
    private HBox montarAtalhos() {
        HBox atalhos = new HBox(8);
        if (getUsuarioLogado().getItensDaMateria().contains(ItemMenu.AULAS)) {
            Button planejar = new Button("+ Planejar nova aula");
            planejar.getStyleClass().add("botao-principal");
            planejar.setOnAction(new AcaoPlanejarNovaAula(this));
            atalhos.getChildren().add(planejar);
        }
        if (getUsuarioLogado().getItensDaMateria().contains(ItemMenu.MONITORES)) {
            Button vincular = new Button("Vincular novo monitor");
            vincular.setOnAction(new AcaoVincularNovoMonitor(this));
            atalhos.getChildren().add(vincular);
        }
        return atalhos;
    }

    private VBox montarMonitores() {
        VBox lista = new VBox(6);
        for (Monitor monitor : getMateriaAberta().getMonitores()) {
            int horarios = monitor.getHorariosDa(getMateriaAberta()).size();
            lista.getChildren().add(new Label(monitor.getNome() + " (" + horarios + " horario(s) na semana)"));
        }
        if (lista.getChildren().isEmpty()) {
            Label nenhum = new Label("Nenhum monitor vinculado.");
            nenhum.getStyleClass().add("texto-secundario");
            lista.getChildren().add(nenhum);
        }
        return lista;
    }

    /** Nova funcionalidade: percentual de acertos da turma no objeto, no diagnostico e na reavaliacao. */
    private TabelaSimples<LinhaPlanoReforco> montarPlanos() {
        TabelaSimples<LinhaPlanoReforco> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Objeto de conhecimento", "objeto");
        tabela.adicionarColuna("Situacao", "situacao");
        tabela.adicionarColuna("Antes", "antes");
        tabela.adicionarColuna("Depois", "depois");
        tabela.adicionarColuna("Ganho", "ganho");
        tabela.setPrefHeight(160);
        ArrayList<LinhaPlanoReforco> linhas = new ArrayList<>();
        for (PlanoReforco plano : getMateriaAberta().getPlanos()) {
            linhas.add(new LinhaPlanoReforco(plano));
        }
        tabela.setItens(linhas);
        return tabela;
    }

    public void abrirPlanejamento() {
        janela.abrir(ItemMenu.AULAS);
    }

    public void abrirMonitores() {
        janela.abrir(ItemMenu.MONITORES);
    }

    private FlowPane montarIndicadores() {
        Materia materia = getMateriaAberta();
        String mediaGeral = "Sem dados";
        if (materia.temAulaComFeedback()) {
            mediaGeral = String.format("%.1f", materia.calcularMediaGeral());
        }

        FlowPane indicadores = new FlowPane(12, 12);
        indicadores.getChildren().addAll(
                new CartaoIndicador("Aulas", String.valueOf(materia.getAulas().size())),
                new CartaoIndicador("Alunos", String.valueOf(materia.getEstudantes().size())),
                new CartaoIndicador("Media geral", mediaGeral),
                new CartaoIndicador("Aulas com reforco", String.valueOf(materia.contarAulasComReforco())));
        return indicadores;
    }

    private VBox montarGraficoDeMedias() {
        CategoryAxis eixoAulas = new CategoryAxis();
        eixoAulas.setAnimated(false);
        NumberAxis eixoMedia = new NumberAxis(0, 10, 2);
        eixoMedia.setAnimated(false);
        eixoMedia.setLabel("Media (0 a 10)");

        BarChart<String, Number> grafico = new BarChart<>(eixoAulas, eixoMedia);
        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setPrefSize(520, 300);

        XYChart.Series<String, Number> medias = new XYChart.Series<>();
        ArrayList<XYChart.Data<String, Number>> barras = new ArrayList<>();
        ArrayList<Aula> aulas = getMateriaAberta().getAulas();
        for (int i = 0; i < aulas.size(); i++) {
            Aula aula = aulas.get(i);
            XYChart.Data<String, Number> barra = new XYChart.Data<>((i + 1) + ". " + aula.getTitulo(), aula.calcularMedia());
            medias.getData().add(barra);
            barras.add(barra);
        }
        grafico.getData().add(medias);

        for (int i = 0; i < barras.size(); i++) {
            barras.get(i).getNode().getStyleClass().add(classeDoStatus(aulas.get(i).getStatusAula()));
        }

        VBox caixa = new VBox(8);
        caixa.getChildren().addAll(grafico, montarLegenda());
        return caixa;
    }

    private PieChart montarGraficoDeStatus() {
        Materia materia = getMateriaAberta();
        PieChart grafico = new PieChart();
        grafico.setAnimated(false);
        grafico.setPrefSize(380, 300);
        grafico.setLabelsVisible(false);
        // A ordem fixa liga cada fatia a cor do status no minddebug.css (default-color0 a 3).
        grafico.getData().add(fatia("Critico", materia.contarAulasComStatus(StatusAula.CRITICO)));
        grafico.getData().add(fatia("Regular", materia.contarAulasComStatus(StatusAula.REGULAR)));
        grafico.getData().add(fatia("Satisfatorio", materia.contarAulasComStatus(StatusAula.SATISFATORIO)));
        grafico.getData().add(fatia("Sem dados", materia.contarAulasComStatus(StatusAula.SEM_DADOS)));
        return grafico;
    }

    private PieChart.Data fatia(String status, int quantidade) {
        return new PieChart.Data(status + ": " + quantidade, quantidade);
    }

    private HBox montarLegenda() {
        HBox legenda = new HBox(8);
        legenda.getChildren().addAll(
                itemDaLegenda("Critico", "legenda-critico"),
                itemDaLegenda("Regular", "legenda-regular"),
                itemDaLegenda("Satisfatorio", "legenda-satisfatorio"),
                itemDaLegenda("Sem dados", "legenda-sem-dados"));
        return legenda;
    }

    private Label itemDaLegenda(String texto, String estilo) {
        Label item = new Label(texto);
        item.getStyleClass().addAll("legenda", estilo);
        return item;
    }

    private TabelaSimples<LinhaAulaDashboard> montarTabela() {
        TabelaSimples<LinhaAulaDashboard> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Aula", "aula");
        tabela.adicionarColuna("Data", "data");
        tabela.adicionarColuna("Participacao", "participacao");
        tabela.adicionarColuna("Media", "media");
        tabela.adicionarColuna("Status", "status");
        tabela.adicionarColuna("Acao pedagogica", "acaoPedagogica");

        int alunos = getMateriaAberta().getEstudantes().size();
        ArrayList<LinhaAulaDashboard> linhas = new ArrayList<>();
        for (Aula aula : getMateriaAberta().getAulas()) {
            linhas.add(new LinhaAulaDashboard(aula, alunos));
        }
        tabela.setItens(linhas);
        return tabela;
    }

    private String classeDoStatus(StatusAula status) {
        switch (status) {
            case CRITICO:
                return "status-critico";
            case REGULAR:
                return "status-regular";
            case SATISFATORIO:
                return "status-satisfatorio";
            default:
                return "status-sem-dados";
        }
    }
}
