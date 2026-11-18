package view;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Tabela de leitura com uma linha selecionavel. Cada coluna mostra o valor de um metodo get
 * do objeto da linha: a coluna "titulo" chama getTitulo().
 */
public class TabelaSimples<T> extends TableView<T> {

    public TabelaSimples() {
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        setPrefHeight(260);
        setPlaceholder(new Label("Nenhum registro."));
    }

    public void adicionarColuna(String titulo, String propriedade) {
        TableColumn<T, Object> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(new PropertyValueFactory<T, Object>(propriedade));
        coluna.setSortable(false);
        // Largura minima para o titulo caber: uma coluna de texto longo nao espreme as outras ate sumirem.
        coluna.setMinWidth(Math.max(50, titulo.length() * 8));
        getColumns().add(coluna);
    }

    public void setItens(List<T> itens) {
        getItems().setAll(itens);
    }

    public T getSelecionado() {
        return getSelectionModel().getSelectedItem();
    }
}
