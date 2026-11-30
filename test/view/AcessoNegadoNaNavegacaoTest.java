package view;

import controller.DadosDeTesteEmMemoria;
import controller.SistemaMindDebug;
import dao.BancoDados;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import model.ItemMenu;
import model.Materia;
import model.Professor;

// ES 7: regressao; POO 10: navegacao; POO 1.7: Runnable.
public class AcessoNegadoNaNavegacaoTest implements Runnable {
    private boolean terminou;
    private Throwable falha;

    public static void main(String[] args) throws InterruptedException {
        AcessoNegadoNaNavegacaoTest teste = new AcessoNegadoNaNavegacaoTest();
        Platform.startup(teste);
        synchronized (teste) {
            while (!teste.terminou) {
                teste.wait();
            }
        }
        Platform.exit();
        if (teste.falha != null) {
            throw new AssertionError("Falha ao abrir resultados de outra disciplina", teste.falha);
        }
        System.out.println("AcessoNegadoNaNavegacaoTest passou.");
    }

    public void run() {
        Stage palco = new Stage();
        try {
            BancoDados banco = DadosDeTesteEmMemoria.montar();
            Materia materia = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0);
            Professor visitante = new Professor("Visitante", "visitante", "visitante@teste", "1234");
            visitante.setId(999999);
            JanelaPrincipal janela = new JanelaPrincipal(palco, new SistemaMindDebug(banco));
            janela.entrar(visitante);
            janela.abrirMateria(materia);
            janela.abrir(ItemMenu.RESULTADOS_SIMULADOS);
            BorderPane raiz = (BorderPane) palco.getScene().getRoot();
            if (!temTexto(raiz.getCenter(), "Acesso nao permitido")) {
                throw new AssertionError("Centro deve mostrar tela de sem permissao.");
            }
            ScrollPane menu = (ScrollPane) raiz.getLeft();
            for (Node no : ((Parent) menu.getContent()).getChildrenUnmodifiable()) {
                if (no.getStyleClass().contains("item-menu-ativo")) {
                    throw new AssertionError("Item recusado nao deve permanecer marcado.");
                }
            }
            janela.abrir(ItemMenu.ABRIR_DISCIPLINA);
            if (!temTexto(raiz.getCenter(), "Abrir disciplina")) {
                throw new AssertionError("Menu deve continuar navegando depois da recusa.");
            }
        } catch (Throwable erro) {
            falha = erro;
        } finally {
            palco.close();
            synchronized (this) {
                terminou = true;
                notifyAll();
            }
        }
    }

    private boolean temTexto(Node no, String texto) {
        if (no instanceof Label && texto.equals(((Label) no).getText())) {
            return true;
        }
        if (no instanceof ScrollPane) {
            return temTexto(((ScrollPane) no).getContent(), texto);
        }
        if (no instanceof Parent) {
            for (Node filho : ((Parent) no).getChildrenUnmodifiable()) {
                if (temTexto(filho, texto)) {
                    return true;
                }
            }
        }
        return false;
    }
}
