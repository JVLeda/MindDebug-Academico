package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import model.Usuario;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaComBusca;
import view.TelaBase;

import java.util.ArrayList;

/** Redefinicao de senha pelo administrador. A senha nova e provisoria (RN02J). */
public class TelaSenhas extends TelaBase {
    private TabelaComBusca<LinhaUsuario> usuarios;
    private PasswordField novaSenha;

    public TelaSenhas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Redefinir senhas";
    }

    @Override
    protected Node montarConteudo() {
        usuarios = new TabelaComBusca<>("Buscar por nome, login ou perfil");
        usuarios.adicionarColuna("Nome", "nome");
        usuarios.adicionarColuna("Login", "login");
        usuarios.adicionarColuna("Perfil", "perfil");
        usuarios.adicionarColuna("Situacao", "situacao");

        novaSenha = new PasswordField();
        Button redefinir = new Button("Redefinir senha");
        redefinir.getStyleClass().add("botao-principal");
        redefinir.setOnAction(new AcaoRedefinirSenha(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Senha provisoria", novaSenha);
        formulario.adicionarBotoes(redefinir);

        HBox conteudo = ladoALado(cartao("Usuarios", usuarios), cartao("Nova senha", formulario));
        atualizar();
        return conteudo;
    }

    public void redefinir() {
        LinhaUsuario linha = usuarios.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um usuario na tabela.");
            return;
        }
        try {
            getSistema().getUsuarios().redefinirSenhaDeUsuario(getUsuarioLogado(), linha.getUsuario(), novaSenha.getText());
            novaSenha.setText("");
            atualizar();
            mostrarSucesso("Senha de " + linha.getNome() + " redefinida. Ela sera trocada no proximo acesso.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        ArrayList<LinhaUsuario> linhas = new ArrayList<>();
        for (Usuario usuario : getSistema().getUsuarios().listarUsuarios()) {
            linhas.add(new LinhaUsuario(usuario));
        }
        usuarios.setItens(linhas);
    }
}
