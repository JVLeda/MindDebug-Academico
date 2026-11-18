package controller;

import controller.administrador.EnturmacaoController;
import controller.administrador.EstruturaAcademicaController;
import controller.administrador.PainelAdministradorController;
import controller.administrador.PermissaoController;
import controller.administrador.UsuarioController;
import controller.comum.ChatController;
import controller.professor.AulaController;
import dao.BancoDados;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Curso;
import model.Materia;
import model.MatrizPermissoes;
import model.Mensagem;
import model.NivelCurso;
import model.Perfil;
import model.Periodo;
import model.Permissao;
import model.Professor;
import model.Usuario;

import java.util.ArrayList;

/**
 * Regras da fase 3 (Administrador) conferidas sem o MySQL: todas as recusas acontecem antes do DAO.
 * Cobre a matriz de permissoes (so restringe), a protecao da gestao do administrador, a enturmacao
 * e a edicao de cursos, periodos e usuarios.
 */
public class AdministradorSemBancoTest {
    private static BancoDados banco;
    private static Usuario admin;
    private static Professor professor;
    private static Usuario monitor;
    private static Usuario aluno;
    private static Materia materia;

    public static void main(String[] args) {
        banco = DadosDeTesteEmMemoria.montar();
        admin = banco.buscarUsuarioPorLogin("admin");
        professor = new UsuarioController(banco).listarProfessores().get(0);
        monitor = banco.buscarUsuarioPorLogin("monitor");
        aluno = banco.buscarUsuarioPorLogin("2026001");
        materia = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0);

        testarMatrizSoRestringe();
        testarProtecaoDaGestao();
        testarEnturmacao();
        testarEdicaoDaEstrutura();
        testarEdicaoDeUsuario();
        testarPainelSoParaAdministrador();
    }

    private static void testarMatrizSoRestringe() {
        UsuarioController usuarios = new UsuarioController(banco);
        banco.getMatriz().revogar(Perfil.PROFESSOR, Permissao.CADASTRAR_MONITOR);
        boolean negouCadastro = false;
        try {
            // login que ja existe em memoria: se a matriz deixar passar, para em "ja cadastrado" antes do banco
            usuarios.cadastrarMonitor(professor, "Novo", "monitor", "novomon@minddebug.edu.br", "1234", "Bolsista");
        } catch (AcessoNegadoException esperado) {
            negouCadastro = true;
        }
        verificar(negouCadastro, "sem a permissao na matriz, professor nao cadastra monitor");
        banco.getMatriz().conceder(Perfil.PROFESSOR, Permissao.CADASTRAR_MONITOR);

        banco.getMatriz().revogar(Perfil.PROFESSOR, Permissao.MODERAR_CONTEUDO);
        Mensagem doAluno = materia.getChatGeral().enviar(aluno, "Mensagem do aluno");
        boolean negou = false;
        try {
            new ChatController(banco).apagarMensagem(materia.getChatGeral(), professor, doAluno);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "sem moderar conteudo, professor nao apaga mensagem do aluno");
        banco.getMatriz().conceder(Perfil.PROFESSOR, Permissao.MODERAR_CONTEUDO);

        banco.getMatriz().conceder(Perfil.ALUNO, Permissao.GERENCIAR_MATERIA);
        negou = false;
        try {
            new AulaController(banco).criarAula(aluno, materia, "Aula do aluno", "01/04/2026");
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "marcar na matriz nao libera ao aluno uma acao que o perfil nao faz");
        banco.getMatriz().revogar(Perfil.ALUNO, Permissao.GERENCIAR_MATERIA);

        MatrizPermissoes copia = banco.getMatriz().copiar();
        copia.revogar(Perfil.MONITOR, Permissao.ATENDER_MONITORIA);
        verificar(banco.getMatriz().permite(Perfil.MONITOR, Permissao.ATENDER_MONITORIA),
                "mudar a copia nao muda a matriz vigente");
    }

    private static void testarProtecaoDaGestao() {
        boolean recusou = false;
        try {
            banco.getMatriz().copiar().revogar(Perfil.ADMINISTRADOR, Permissao.GERENCIAR_ESTRUTURA);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "a matriz nao deixa o administrador perder a gestao da estrutura");

        // Mesmo se a regra de acesso falhasse, o perfil receberia as permissoes que ja tem.
        ArrayList<Permissao> doAluno = banco.getMatriz().listar(Perfil.ALUNO);
        boolean negou = false;
        try {
            new PermissaoController(banco).salvarPermissoesDoPerfil(professor, Perfil.ALUNO, doAluno);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "professor nao altera permissoes");
    }

    private static void testarEnturmacao() {
        EnturmacaoController enturmacao = new EnturmacaoController(banco);
        verificar(!enturmacao.listarEnturmaveis().contains(professor) && enturmacao.listarEnturmaveis().contains(aluno),
                "so aluno e monitor aparecem para enturmar");
        verificar(recusouEnturmar(enturmacao, admin, professor), "professor nao e enturmado; vem da disciplina");
        verificar(recusouEnturmar(enturmacao, admin, aluno), "aluno que ja e da turma nao entra de novo");

        boolean negou = false;
        try {
            enturmacao.enturmar(professor, materia, monitor);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "professor nao usa a enturmacao do administrador");

        Usuario foraDaTurma = new UsuarioController(banco).listarMonitores().get(0);
        materia.removerParticipante(foraDaTurma);
        boolean recusou = false;
        try {
            enturmacao.desenturmar(admin, materia, foraDaTurma);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "quem nao e da turma nao e retirado");
        materia.adicionarParticipante(foraDaTurma);
    }

    private static void testarEdicaoDaEstrutura() {
        EstruturaAcademicaController estrutura = new EstruturaAcademicaController(banco);
        Curso curso = banco.getCursos().get(0);
        Curso outro = new Curso("Outro curso", "OUT", "Area", 3000, "Coordenador");
        banco.adicionarCurso(outro);
        boolean recusou = false;
        try {
            estrutura.atualizarCurso(admin, curso, "Engenharia", "out", NivelCurso.GRADUACAO, "Area", 3600, "Coord");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && curso.getSigla().equals("EC"), "sigla de outro curso e recusada na edicao e nada muda");
        banco.removerCurso(outro);

        Periodo primeiro = curso.getPeriodos().get(0);
        recusou = false;
        try {
            estrutura.atualizarPeriodo(admin, curso, primeiro, 2, "Repetido", 2026, 1, "01/03/2026", "30/06/2026", true);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && primeiro.getNumero() == 1, "numero de outro periodo do curso e recusado na edicao");

        recusou = false;
        try {
            estrutura.criarPeriodoLetivo(admin, curso, 99, "Datas trocadas", 2026, 2, "30/12/2026", "01/08/2026", true);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "termino antes do inicio e recusado");

        boolean dadoInvalido = false;
        try {
            estrutura.criarPeriodoLetivo(admin, curso, 99, "Data invalida", 2026, 3, "01/08/2026", "30/12/2026", true);
        } catch (DadoInvalidoException esperado) {
            dadoInvalido = true;
        }
        verificar(dadoInvalido, "semestre diferente de 1 ou 2 e recusado");
        verificar(curso.getPeriodos().size() == 10, "nenhum periodo foi criado pelas tentativas recusadas");
    }

    private static void testarEdicaoDeUsuario() {
        UsuarioController usuarios = new UsuarioController(banco);
        String emailAnterior = aluno.getEmail();
        boolean recusou = false;
        try {
            usuarios.atualizarUsuario(admin, aluno, "Outro Nome", professor.getEmail().toUpperCase(), false);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && aluno.getEmail().equals(emailAnterior) && !aluno.getNome().equals("Outro Nome"),
                "e-mail de outra conta e recusado na edicao e a conta nao muda");

        recusou = false;
        try {
            usuarios.cadastrarUsuarioPeloAdministrador(admin, Perfil.ADMINISTRADOR, "Outro admin", "admin2",
                    "admin2@minddebug.edu.br", "1234", null);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "conta de administrador nao e criada pela tela");
    }

    private static void testarPainelSoParaAdministrador() {
        boolean negou = false;
        try {
            new PainelAdministradorController(banco).listarUltimasAcoes(aluno, 10);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "aluno nao ve o log de auditoria");
    }

    private static boolean recusouEnturmar(EnturmacaoController enturmacao, Usuario quem, Usuario usuario) {
        try {
            enturmacao.enturmar(quem, materia, usuario);
            return false;
        } catch (RegraDeNegocioException esperado) {
            return true;
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
