package model;

public class AdministradorTest {
    public static void main(String[] args) {
        Administrador administrador = new Administrador(
                "Administrador do Sistema", "admin", "admin@minddebug.edu.br", "1234"
        );

        verificarIgual(4, administrador.getNivel(), "Administrador deve ter nivel 4.");
        verificarIgual("Administrador do Sistema", administrador.getCargo(), "Cargo exibido incorreto.");
        verificarVerdadeiro(administrador.podeModerar(), "Administrador deve poder moderar.");
        Estudante estudante = new Estudante("Aluno", "aluno@minddebug.edu.br", "2026001", "1234", null);
        verificarVerdadeiro(!administrador.podeApagarConteudoDe(estudante),
                "Administrador nao deve apagar conteudo pedagogico de outro usuario.");
    }

    private static void verificarIgual(Object esperado, Object atual, String mensagem) {
        if (!esperado.equals(atual)) {
            throw new AssertionError(mensagem + " Esperado: " + esperado + ", atual: " + atual);
        }
    }

    private static void verificarVerdadeiro(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
