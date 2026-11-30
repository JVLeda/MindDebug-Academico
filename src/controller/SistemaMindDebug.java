package controller;

import controller.administrador.EnturmacaoController;
import controller.administrador.EstruturaAcademicaController;
import controller.administrador.PainelAdministradorController;
import controller.administrador.PermissaoController;
import controller.administrador.UsuarioController;
import controller.aluno.CandidaturaController;
import controller.aluno.EntregaController;
import controller.aluno.FeedbackController;
import controller.aluno.MatriculaController;
import controller.comum.AutenticacaoController;
import controller.comum.ChatController;
import controller.comum.MaterialController;
import controller.comum.QuizController;
import controller.monitor.HorarioMonitorController;
import controller.monitor.SolicitacaoController;
import controller.professor.AtividadeController;
import controller.professor.AulaController;
import controller.professor.GrupoEstudoController;
import controller.professor.MonitoresDaMateriaController;
import dao.BancoDados;

/**
 * Ponto de entrada das telas: grava os dados de demonstracao num banco vazio e
 * entrega o controller de cada modulo. As telas chamam direto o controller do ator,
 * por exemplo getAulas().criarAula(...).
 */
public class SistemaMindDebug {
    private AutenticacaoController autenticacao;
    private UsuarioController usuarios;
    private EstruturaAcademicaController estrutura;
    private AulaController aulas;
    private MonitoresDaMateriaController monitoresDaMateria;
    private GrupoEstudoController grupos;
    private FeedbackController feedbacks;
    private MatriculaController matriculas;
    private SolicitacaoController solicitacoes;
    private ChatController chats;
    private MaterialController materiais;
    private QuizController quizzes;
    private PermissaoController permissoes;
    private EnturmacaoController enturmacao;
    private PainelAdministradorController painelAdministrador;
    private HorarioMonitorController horarios;
    private AtividadeController atividades;
    private EntregaController entregas;
    private CandidaturaController candidaturas;

    public SistemaMindDebug(BancoDados banco) {
        new DadosIniciais().gravarSeVazio(banco);
        autenticacao = new AutenticacaoController(banco);
        usuarios = new UsuarioController(banco);
        estrutura = new EstruturaAcademicaController(banco);
        aulas = new AulaController(banco);
        monitoresDaMateria = new MonitoresDaMateriaController(banco);
        grupos = new GrupoEstudoController(banco);
        feedbacks = new FeedbackController(banco);
        matriculas = new MatriculaController(banco);
        solicitacoes = new SolicitacaoController(banco);
        chats = new ChatController(banco);
        materiais = new MaterialController(banco);
        quizzes = new QuizController(banco);
        permissoes = new PermissaoController(banco);
        enturmacao = new EnturmacaoController(banco);
        painelAdministrador = new PainelAdministradorController(banco);
        horarios = new HorarioMonitorController(banco);
        atividades = new AtividadeController(banco);
        entregas = new EntregaController(banco);
        candidaturas = new CandidaturaController(banco);
    }

    public AutenticacaoController getAutenticacao() {
        return autenticacao;
    }

    public UsuarioController getUsuarios() {
        return usuarios;
    }

    public EstruturaAcademicaController getEstrutura() {
        return estrutura;
    }

    public AulaController getAulas() {
        return aulas;
    }

    public MonitoresDaMateriaController getMonitoresDaMateria() {
        return monitoresDaMateria;
    }

    public GrupoEstudoController getGrupos() {
        return grupos;
    }

    public FeedbackController getFeedbacks() {
        return feedbacks;
    }

    public MatriculaController getMatriculas() {
        return matriculas;
    }

    public SolicitacaoController getSolicitacoes() {
        return solicitacoes;
    }

    public ChatController getChats() {
        return chats;
    }

    public MaterialController getMateriais() {
        return materiais;
    }

    public QuizController getQuizzes() {
        return quizzes;
    }

    public PermissaoController getPermissoes() {
        return permissoes;
    }

    public EnturmacaoController getEnturmacao() {
        return enturmacao;
    }

    public PainelAdministradorController getPainelAdministrador() {
        return painelAdministrador;
    }

    public HorarioMonitorController getHorarios() {
        return horarios;
    }

    public AtividadeController getAtividades() {
        return atividades;
    }

    public EntregaController getEntregas() {
        return entregas;
    }

    public CandidaturaController getCandidaturas() {
        return candidaturas;
    }
}
