package view;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Tabela com um campo de busca em cima. A busca compara o texto digitado com o toString()
 * de cada linha, sem diferenciar maiusculas.
 */
public class TabelaComBusca<T> extends VBox {
    private TextField campoBusca;
    private TabelaSimples<T> tabela;
    private ArrayList<T> todos = new ArrayList<>();

    public TabelaComBusca(String dica) {
        super(8);
        campoBusca = new TextField();
        campoBusca.setPromptText(dica);
        campoBusca.setOnAction(new AcaoBuscarNaTabela(this));

        Button buscar = new Button("Buscar");
        buscar.setOnAction(new AcaoBuscarNaTabela(this));
        Button limpar = new Button("Limpar busca");
        limpar.setOnAction(new AcaoLimparBusca(this));

        HBox barra = new HBox(8);
        barra.getChildren().addAll(campoBusca, buscar, limpar);
        HBox.setHgrow(campoBusca, Priority.ALWAYS);

        tabela = new TabelaSimples<>();
        getChildren().addAll(barra, tabela);
    }

    public void adicionarColuna(String titulo, String propriedade) {
        tabela.adicionarColuna(titulo, propriedade);
    }

    public void setItens(List<T> itens) {
        todos = new ArrayList<>(itens);
        filtrar();
    }

    public void filtrar() {
        String busca = campoBusca.getText().trim().toLowerCase();
        ArrayList<T> encontrados = new ArrayList<>();
        for (T item : todos) {
            if (busca.isEmpty() || item.toString().toLowerCase().contains(busca)) {
                encontrados.add(item);
            }
        }
        tabela.setItens(encontrados);
    }

    public void limparBusca() {
        campoBusca.setText("");
        filtrar();
    }

    public T getSelecionado() {
        return tabela.getSelecionado();
    }
}
