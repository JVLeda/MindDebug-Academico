package controller;

import controller.administrador.UsuarioController;
import controller.aluno.FeedbackController;
import controller.comum.ChatController;
import controller.comum.MaterialController;
import controller.professor.MonitoresDaMateriaController;
import dao.BancoDados;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import model.Aula;
import model.Chat;
import model.Estudante;
import model.Materia;
import model.Material;
import model.Mensagem;
import model.Monitor;
import model.Professor;
import model.Usuario;

public class PermissoesDaDisciplinaSemBancoTest {
    private static BancoDados banco;
    private static Materia materia;
    private static Estudante aluno;
    private static Usuario externo;

    public static void main(String[] args) {
        banco = DadosDeTesteEmMemoria.montar();
        materia = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0);
        aluno = materia.getEstudantes().get(0);
        externo = new Professor("Externo", "externo", "externo@teste.edu", "1234");
        String caso = args.length == 0 ? "todos" : args[0];
        if (caso.equals("todos") || caso.equals("feedback")) {
            testarFeedback();
        }
        if (caso.equals("todos") || caso.equals("chat")) {
            testarEnvio();
        }
        if (caso.equals("todos") || caso.equals("moderacao")) {
            testarModeracao();
        }
        if (caso.equals("todos") || caso.equals("usuarios")) {
            testarListagem();
        }
        if (caso.equals("todos") || caso.equals("monitor")) {
            testarCadastroMonitor();
        }
        if (caso.equals("todos") || caso.equals("material")) {
            testarAdicaoMaterial();
        }
    }

    private static void testarAdicaoMaterial() {
        int antes = materia.getMateriais().size();
        boolean recusou = false;
        try {
            new MaterialController(banco).adicionarMaterial(materia, externo, "Teste", "Link", "Referencia");
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou && materia.getMateriais().size() == antes, "quem nao tem vinculo nao adiciona material");
    }

    private static void testarFeedback() {
        FeedbackController controller = new FeedbackController(banco);
        boolean recusou = false;
        try {
            controller.registrarFeedback(aluno, null, 8, "Teste");
        } catch (DadoInvalidoException esperado) {
            recusou = "Escolha uma aula.".equals(esperado.getMessage());
        }
        verificar(recusou, "feedback exige aula com mensagem do dominio");
        Estudante fora = new Estudante("Fora", "fora@teste.edu", "9999", "1234", aluno.getCurso());
        recusou = false;
        try {
            controller.registrarFeedback(fora, materia.getAulas().get(0), 8, "Teste");
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou, "aluno nao matriculado nao avalia aula");
    }

    private static void testarEnvio() {
        negarEnvio(aluno, materia.getChatEquipe());
        negarEnvio(externo, materia.getChatGeral());
        negarEnvio(externo, materia.getChatEquipe());
        negarEnvio(externo, materia.getAulas().get(0).getChat());
        negarEnvio(new Monitor("Fora", "fora", "fora@teste.edu", "1234", "Bolsista"), materia.getChatEquipe());
        negarEnvio(null, materia.getChatGeral());
        Estudante fora = new Estudante("Fora", "fora@teste.edu", "9999", "1234", aluno.getCurso());
        negarEnvio(fora, materia.getChatGeral());
        negarEnvio(fora, materia.getAulas().get(0).getChat());
    }

    private static void negarEnvio(Usuario autor, Chat chat) {
        int antes = chat.getMensagens().size();
        boolean recusou = false;
        try {
            new ChatController(banco).enviarMensagem(chat, autor, "Teste");
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou && antes == chat.getMensagens().size(), "envio exige vinculo e equipe exclui aluno");
    }

    private static void testarModeracao() {
        negarModeracao(externo);
        negarModeracao(new Monitor("Fora", "fora", "fora@teste.edu", "1234", "Bolsista"));
        negarModeracao(aluno);
        // Nem uma disciplina permitida pode ser usada para remover conteudo de outra.
        Material material = new Material("Teste", "Link", "Referencia", aluno);
        Materia outra = new Materia("Outra", materia.getProfessor());
        boolean recusou = false;
        try {
            new MaterialController(banco).removerMaterial(outra, materia.getProfessor(), material);
        } catch (DadoInvalidoException esperado) {
            recusou = true;
        }
        verificar(recusou, "material deve pertencer a disciplina informada");
    }

    private static void negarModeracao(Usuario usuario) {
        Mensagem mensagem = new Mensagem(materia.getProfessor(), "Teste");
        materia.getChatGeral().adicionarMensagem(mensagem);
        boolean recusou = false;
        try {
            new ChatController(banco).apagarMensagem(materia.getChatGeral(), usuario, mensagem);
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou && materia.getChatGeral().getMensagens().contains(mensagem), "moderador externo nao apaga mensagem");
        Material material = new Material("Teste", "Link", "Referencia", materia.getProfessor());
        materia.adicionarMaterial(material);
        recusou = false;
        try {
            new MaterialController(banco).removerMaterial(materia, usuario, material);
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou && materia.getMateriais().contains(material), "moderador externo nao apaga material");
    }

    private static void testarListagem() {
        UsuarioController controller = new UsuarioController(banco);
        Usuario[] negados = { aluno, externo, materia.getMonitores().get(0), null };
        for (Usuario usuario : negados) {
            boolean recusou = false;
            try {
                controller.listarUsuarios(usuario);
            } catch (AcessoNegadoException esperado) {
                recusou = true;
            }
            verificar(recusou, "listagem geral exige administrador");
        }
        verificar(controller.listarUsuarios(banco.buscarUsuarioPorLogin("admin")).size() == banco.getUsuarios().size(),
                "administrador ainda lista usuarios");
    }

    private static void testarCadastroMonitor() {
        int antes = banco.getUsuarios().size();
        boolean recusou = false;
        try {
            // Nome vazio identifica se o cadastro foi iniciado antes de validar a disciplina.
            new MonitoresDaMateriaController(banco).cadastrarEVincularMonitor(externo, materia,
                    "", "monitor_novo", "novo@teste.edu", "1234", "Bolsista");
        } catch (AcessoNegadoException esperado) {
            recusou = true;
        }
        verificar(recusou && antes == banco.getUsuarios().size(), "permissao da disciplina precede qualquer cadastro");
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
