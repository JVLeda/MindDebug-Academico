package dao;

import controller.SistemaMindDebug;
import controller.administrador.EstruturaAcademicaController;
import excecao.AcessoNegadoException;
import model.Administrador;
import model.Curso;
import model.LogAuditoria;
import model.Materia;
import model.MatrizPermissoes;
import model.NivelCurso;
import model.Perfil;
import model.Periodo;
import model.Permissao;
import model.Professor;
import model.Usuario;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * Aceite da fase 3 no banco real: o administrador cria e edita curso, periodo letivo, disciplina e conta,
 * enturma um aluno e muda a matriz de permissoes; tudo e conferido depois de carregar o banco de novo,
 * e cada acao fica no log de auditoria. Junto com AceiteFase1IntegracaoTest e MenuEIndicadoresTest,
 * cobre o roteiro da prova 2 de ES (e-mail repetido, curso salvo apos reiniciar, troca de professor,
 * aluno sem acesso a administracao).
 * Usa a sigla TESTE14 e logins TESTE14_; no fim apaga tudo e devolve a matriz de permissoes original.
 */
public class AceiteFase3IntegracaoTest {
    private static final String SIGLA = "TESTE14";
    private static final String[] LOGINS = {"TESTE14_aluno", "TESTE14_prof", "TESTE14_admin"};

    public static void main(String[] args) {
        MatrizPermissoes original = new PermissaoDao().carregarMatriz();
        limpar();
        try {
            UsuarioDao usuarioDao = new UsuarioDao();
            usuarioDao.inserir(new Administrador("Administrador de Teste", "TESTE14_admin", "teste14_admin@teste.local", "1234"));
            usuarioDao.inserir(new Professor("Professor de Teste", "TESTE14_prof", "teste14_prof@teste.local", "1234"));
            BancoDados banco = new BancoDao().carregar();
            SistemaMindDebug sistema = new SistemaMindDebug(banco);
            Usuario admin = banco.buscarUsuarioPorLogin("TESTE14_admin");
            Professor professor = professorDeTeste(sistema);
            EstruturaAcademicaController estrutura = sistema.getEstrutura();

            Curso curso = estrutura.criarCurso(admin, "Curso de Aceite", SIGLA, NivelCurso.GRADUACAO, "Teste", 3000, "Coordenacao");
            estrutura.atualizarCurso(admin, curso, "Curso Alterado", SIGLA, NivelCurso.POS_GRADUACAO, "Computacao", 3200,
                    "Nova Coordenacao");
            Periodo periodo = estrutura.criarPeriodoLetivo(admin, curso, 1, "Primeiro", 2026, 2, "03/08/2026", "18/12/2026", true);
            estrutura.atualizarPeriodo(admin, curso, periodo, 1, "Primeiro periodo", 2026, 2, "10/08/2026", "19/12/2026", false);
            Materia materia = estrutura.criarMateria(admin, periodo, "Disciplina de Aceite", "TST001", 60, professor);
            estrutura.atualizarMateria(admin, periodo, materia, "Disciplina Alterada", "TST002", 68);

            Usuario aluno = sistema.getUsuarios().cadastrarUsuarioPeloAdministrador(admin, Perfil.ALUNO, "Aluno de Aceite",
                    "TESTE14_aluno", "teste14_aluno@teste.local", "1234", curso);
            verificar(aluno.isTrocaDeSenhaObrigatoria(), "conta criada pela tela exige troca de senha (RN02J)");
            sistema.getUsuarios().atualizarUsuario(admin, aluno, "Aluno Alterado", "teste14_outro@teste.local", false);
            sistema.getEnturmacao().enturmar(admin, materia, aluno);

            sistema.getPermissoes().salvarPermissoesDoPerfil(admin, Perfil.PROFESSOR, semCadastroDeMonitor());
            verificar(professorNaoCadastraMonitor(sistema, professor), "matriz gravada ja vale: professor sem cadastrar monitor");

            conferirDepoisDeReabrir();

            sistema.getEnturmacao().desenturmar(admin, materia, aluno);
            sistema.getPermissoes().restaurarPadrao(admin);
            BancoDados reaberto = new BancoDao().carregar();
            verificar(materiaDeTeste(reaberto).getEstudantes().isEmpty(), "aluno retirado da turma continua fora apos reabrir");
            verificar(reaberto.getMatriz().permite(Perfil.PROFESSOR, Permissao.CADASTRAR_MONITOR),
                    "matriz padrao restaurada e gravada");

            conferirLog(admin);
        } finally {
            limpar();
            new PermissaoDao().salvarMatriz(original);
        }
        verificar(new CursoDao().buscarPorSigla(SIGLA) == null, "dados de teste apagados no fim");
        verificar(mesmaMatriz(new PermissaoDao().carregarMatriz(), original), "matriz de permissoes original devolvida");
    }

    private static void conferirDepoisDeReabrir() {
        BancoDados banco = new BancoDao().carregar();
        Curso curso = cursoDeTeste(banco);
        verificar(curso.getNome().equals("Curso Alterado") && curso.getNivel() == NivelCurso.POS_GRADUACAO
                && curso.getArea().equals("Computacao") && curso.getCargaHoraria() == 3200,
                "curso editado continua gravado apos reabrir");

        Periodo periodo = curso.getPeriodos().get(0);
        verificar(periodo.getNome().equals("Primeiro periodo") && periodo.getAno() == 2026 && periodo.getSemestre() == 2,
                "nome, ano e semestre do periodo gravados");
        verificar(data(periodo.getDataInicio()).equals("10/08/2026") && data(periodo.getDataFim()).equals("19/12/2026"),
                "datas do periodo gravadas");
        verificar(!periodo.isAtivo(), "periodo inativo gravado");

        Materia materia = periodo.getMaterias().get(0);
        verificar(materia.getNome().equals("Disciplina Alterada") && materia.getCodigo().equals("TST002")
                && materia.getCargaHoraria() == 68, "nome, codigo e carga horaria da disciplina gravados");

        Usuario aluno = banco.buscarUsuarioPorLogin("TESTE14_aluno");
        verificar(aluno.getNome().equals("Aluno Alterado") && aluno.getEmail().equals("teste14_outro@teste.local")
                && !aluno.isTrocaDeSenhaObrigatoria(), "conta editada gravada");
        verificar(materia.getEstudantes().contains(aluno), "aluno enturmado gravado");
        verificar(!banco.getMatriz().permite(Perfil.PROFESSOR, Permissao.CADASTRAR_MONITOR)
                && banco.getMatriz().permite(Perfil.PROFESSOR, Permissao.GERENCIAR_MATERIA),
                "matriz alterada gravada so no que mudou");
    }

    private static void conferirLog(Usuario admin) {
        ArrayList<LogAuditoria> registros = new LogAuditoriaDao().listarDoUsuario(admin);
        String[] esperadas = {"Cadastrar curso", "Alterar curso", "Cadastrar periodo", "Alterar periodo",
                "Cadastrar disciplina", "Alterar disciplina", "Cadastrar usuario", "Alterar usuario", "Enturmar",
                "Alterar permissoes", "Retirar da turma", "Restaurar permissoes"};
        for (String acao : esperadas) {
            verificar(temAcao(registros, acao), "log de auditoria registra: " + acao);
        }
        verificar(registros.size() == esperadas.length, "uma linha de log por acao: " + registros.size());
        verificar(registros.get(0).getAcao().equals("Restaurar permissoes"), "log listado do mais novo para o mais antigo");
    }

    private static boolean professorNaoCadastraMonitor(SistemaMindDebug sistema, Professor professor) {
        try {
            sistema.getUsuarios().cadastrarMonitor(professor, "Monitor Negado", "TESTE14_negado",
                    "teste14_negado@teste.local", "1234", "Bolsista");
            return false;
        } catch (AcessoNegadoException esperado) {
            return true;
        }
    }

    private static ArrayList<Permissao> semCadastroDeMonitor() {
        ArrayList<Permissao> permissoes = new ArrayList<>();
        permissoes.add(Permissao.GERENCIAR_MATERIA);
        permissoes.add(Permissao.ATENDER_MONITORIA);
        permissoes.add(Permissao.MODERAR_CONTEUDO);
        return permissoes;
    }

    private static Professor professorDeTeste(SistemaMindDebug sistema) {
        for (Professor professor : sistema.getUsuarios().listarProfessores()) {
            if (professor.getLogin().equals("TESTE14_prof")) {
                return professor;
            }
        }
        throw new AssertionError("FALHOU: professor de teste nao foi carregado");
    }

    private static Curso cursoDeTeste(BancoDados banco) {
        for (Curso curso : banco.getCursos()) {
            if (curso.getSigla().equals(SIGLA)) {
                return curso;
            }
        }
        throw new AssertionError("FALHOU: curso de teste nao foi carregado");
    }

    private static Materia materiaDeTeste(BancoDados banco) {
        return cursoDeTeste(banco).getPeriodos().get(0).getMaterias().get(0);
    }

    private static boolean temAcao(ArrayList<LogAuditoria> registros, String acao) {
        for (LogAuditoria registro : registros) {
            if (registro.getAcao().equals(acao)) {
                return true;
            }
        }
        return false;
    }

    private static boolean mesmaMatriz(MatrizPermissoes uma, MatrizPermissoes outra) {
        for (Perfil perfil : Perfil.values()) {
            for (Permissao permissao : Permissao.values()) {
                if (uma.permite(perfil, permissao) != outra.permite(perfil, permissao)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static String data(Date data) {
        return new SimpleDateFormat("dd/MM/yyyy").format(data);
    }

    /** Ordem: disciplinas (levam os participantes), contas e o log delas, e por fim o curso. */
    private static void limpar() {
        CursoDao cursoDao = new CursoDao();
        UsuarioDao usuarioDao = new UsuarioDao();
        Curso curso = cursoDao.buscarPorSigla(SIGLA);
        if (curso != null) {
            for (Periodo periodo : new PeriodoDao().listarDoCurso(curso)) {
                for (Materia materia : new MateriaDao().listarDoPeriodo(periodo)) {
                    new MateriaDao().remover(materia);
                }
            }
        }
        for (String login : LOGINS) {
            Usuario usuario = usuarioDao.buscarPorLogin(login);
            if (usuario != null) {
                new LogAuditoriaDao().removerDoUsuario(usuario);
                usuarioDao.remover(usuario);
            }
        }
        if (curso != null) {
            cursoDao.remover(curso);
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
