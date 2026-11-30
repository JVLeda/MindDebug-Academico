package view;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.StackPane;
import model.Aula;
import model.Estudante;
import model.Feedback;
import view.professor.LinhaAulaDashboard;
import view.professor.TelaDashboard;

import java.util.ArrayList;

// ES 7: regressao; POO 10: cena e layout; POO 1.7: implementacao de Runnable.
public class GraficoMediasTest implements Runnable {
    private boolean terminou;
    private Throwable falha;

    public static void main(String[] args) throws InterruptedException {
        GraficoMediasTest teste = new GraficoMediasTest();
        boolean iniciou = false;
        try {
            Platform.startup(teste);
            iniciou = true;
        } catch (IllegalStateException e) {
            Platform.runLater(teste);
        }
        synchronized (teste) {
            while (!teste.terminou) {
                teste.wait();
            }
        }
        if (iniciou) {
            Platform.exit();
        }
        if (teste.falha != null) {
            throw new AssertionError("Falha no grafico de medias", teste.falha);
        }
        System.out.println("GraficoMediasTest passou.");
    }

    @Override
    public void run() {
        try {
            verificarGrafico();
        } catch (Throwable e) {
            falha = e;
        } finally {
            synchronized (this) {
                terminou = true;
                notifyAll();
            }
        }
    }

    private void verificarGrafico() {
        ArrayList<Aula> aulas = new ArrayList<>();
        Estudante estudante = new Estudante("Aluno", "aluno@teste", "1", "senha", null);
        int[] notas = {2, 5, 8};
        for (int i = 0; i < 8; i++) {
            Aula aula = new Aula("Topico " + (i + 1)
                    + " - Organizacao de computadores e pseudocodigo: conceitos e exercicios", "30/11/2026", "");
            if (i < 7) {
                aula.registrarFeedback(new Feedback(estudante, notas[i % notas.length], ""));
            }
            aulas.add(aula);
        }
        BarChart<String, Number> grafico = TelaDashboard.criarGraficoDeMedias(aulas);
        StackPane raiz = new StackPane(grafico);
        Scene cena = new Scene(raiz, 520, 300);
        JanelaPrincipal.aplicarEstilo(cena);
        raiz.applyCss();
        raiz.layout();
        Node area = grafico.lookup(".chart-plot-background");
        verificar(area != null, "Area de desenho deve existir.");
        double altura = area.getBoundsInParent().getHeight();
        System.out.println("Altura da area de desenho: " + altura);
        verificar(altura > 100, "Titulos longos nao podem ocupar a area de desenho: " + altura);
        String[] estilos = {"status-critico", "status-regular", "status-satisfatorio"};
        for (int i = 0; i < aulas.size(); i++) {
            XYChart.Data<String, Number> barra = grafico.getData().get(0).getData().get(i);
            verificar(barra.getYValue().doubleValue() == aulas.get(i).calcularMedia(), "Preservar media da aula.");
            verificar(("A" + (i + 1)).equals(barra.getXValue()), "Rotulo curto deve identificar a aula.");
            LinhaAulaDashboard linha = new LinhaAulaDashboard(aulas.get(i), 1, i + 1);
            verificar(linha.getAula().equals(barra.getXValue() + " - " + aulas.get(i).getTitulo()),
                    "Tabela deve ligar numero e titulo completo.");
            Node no = barra.getNode();
            verificar(no != null && no.getStyleClass().contains("chart-bar"), "Aula deve ter no de barra.");
            if (aulas.get(i).calcularMedia() > 0) {
                verificar(no.getBoundsInParent().getHeight() > 1, "Barra com media positiva deve ser visivel.");
                verificar(no.getStyleClass().contains(estilos[i % estilos.length]), "Preservar cor por status.");
            } else {
                verificar(no.getStyleClass().contains("status-sem-dados"), "Aula sem feedback permanece sem dados.");
                verificar("Sem dados".equals(linha.getMedia()), "Nao inventar media sem feedback.");
            }
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
