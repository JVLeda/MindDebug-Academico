package controller.aluno;

import controller.ControllerBase;
import dao.BancoDados;
import dao.SimuladoDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.Estudante;
import model.ItemAvaliacao;
import model.Materia;
import model.Participacao;
import model.PercepcaoSimulado;
import model.Permissao;
import model.RespostaDiscursiva;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;

/**
 * Simulado ENADE do lado do Aluno: comecar, responder (cada resposta e gravada na hora), finalizar,
 * ver o proprio relatorio e enviar a percepcao anonima. Ninguem ve o resultado individual de outro aluno.
 */
public class SimuladoAlunoController extends ControllerBase {
    private SimuladoDao simuladoDao = new SimuladoDao();

    public SimuladoAlunoController(BancoDados banco) {
        super(banco);
    }

    /** Simulados publicados da disciplina e os encerrados de que o aluno participou. */
    public ArrayList<Simulado> listarSimulados(Usuario usuarioLogado, Materia materia) {
        exigirAlunoDaMateria(usuarioLogado, materia);
        ArrayList<Simulado> lista = new ArrayList<>();
        for (Simulado simulado : materia.getSimulados()) {
            if (simulado.isAberto() || (!simulado.isRascunho() && simulado.buscarParticipacaoDe(usuarioLogado) != null)) {
                lista.add(simulado);
            }
        }
        return lista;
    }

    /** Comeca o simulado ou continua de onde o aluno parou. */
    public Participacao iniciar(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirAlunoDaMateria(usuarioLogado, materia);
        if (simulado == null || !materia.getSimulados().contains(simulado)) {
            throw new DadoInvalidoException("Escolha um simulado da disciplina.");
        }
        Participacao existente = simulado.buscarParticipacaoDe(usuarioLogado);
        if (existente != null) {
            return existente;
        }
        if (!simulado.isAberto()) {
            throw new RegraDeNegocioException("Este simulado nao esta aberto para respostas.");
        }
        Participacao participacao = usuarioLogado.criarParticipacao(simulado, new Date());
        simuladoDao.iniciarParticipacao(participacao);
        simulado.adicionarParticipacao(participacao);
        return participacao;
    }

    public void responderObjetiva(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item,
            AlternativaItem alternativa) {
        exigirParticipacaoAberta(usuarioLogado, participacao, item);
        if (alternativa == null || !item.getAlternativas().contains(alternativa)) {
            throw new DadoInvalidoException("Escolha uma das alternativas da questao.");
        }
        simuladoDao.registrarRespostaObjetiva(participacao, item, alternativa);
        participacao.responderObjetiva(item, alternativa);
    }

    public void responderDiscursiva(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item, String texto) {
        exigirParticipacaoAberta(usuarioLogado, participacao, item);
        if (item.isObjetiva()) {
            throw new DadoInvalidoException("Esta questao e objetiva: escolha uma alternativa.");
        }
        String textoValidado = validador.texto(texto, "Resposta");
        RespostaDiscursiva anterior = participacao.buscarRespostaDiscursiva(item);
        RespostaDiscursiva gravada = new RespostaDiscursiva(item, textoValidado);
        if (anterior != null) {
            gravada.setId(anterior.getId());
        }
        simuladoDao.registrarRespostaDiscursiva(participacao, gravada);
        RespostaDiscursiva resposta = participacao.responderDiscursiva(item, textoValidado);
        resposta.setId(gravada.getId());
    }

    /** Depois de finalizar, as respostas nao mudam mais e o aluno ve o proprio relatorio. */
    public void finalizar(Usuario usuarioLogado, Participacao participacao) {
        exigirDono(usuarioLogado, participacao);
        if (participacao.isFinalizada()) {
            throw new RegraDeNegocioException("O simulado ja foi finalizado.");
        }
        if (!participacao.getSimulado().isAberto()) {
            throw new RegraDeNegocioException("O simulado foi encerrado pelo professor.");
        }
        simuladoDao.finalizar(participacao);
        participacao.finalizar();
    }

    /**
     * Percepcao anonima do simulado: dificuldade e preparo de 1 a 5, se o tempo foi suficiente e um comentario.
     * Fica gravada sem o aluno; a participacao so registra que ele ja respondeu.
     */
    public void enviarPercepcao(Usuario usuarioLogado, Participacao participacao, int dificuldade, boolean tempoSuficiente,
            int preparo, String comentario) {
        exigirDono(usuarioLogado, participacao);
        if (!participacao.isFinalizada()) {
            throw new RegraDeNegocioException("Finalize o simulado antes de enviar a percepcao.");
        }
        if (participacao.isPercepcaoEnviada()) {
            throw new RegraDeNegocioException("Voce ja enviou a percepcao deste simulado.");
        }
        if (dificuldade < 1 || dificuldade > 5 || preparo < 1 || preparo > 5) {
            throw new DadoInvalidoException("Dificuldade e preparo vao de 1 a 5.");
        }
        String texto = "";
        if (comentario != null) {
            texto = comentario.trim();
        }
        PercepcaoSimulado percepcao = new PercepcaoSimulado(dificuldade, tempoSuficiente, preparo, texto);
        simuladoDao.registrarPercepcao(participacao, percepcao);
        participacao.marcarPercepcaoEnviada();
        participacao.getSimulado().adicionarPercepcao(percepcao);
    }

    /** O relatorio so existe depois de finalizar, e so para o proprio aluno. */
    public Participacao buscarRelatorio(Usuario usuarioLogado, Simulado simulado) {
        if (simulado == null) {
            throw new DadoInvalidoException("Escolha um simulado.");
        }
        Participacao participacao = simulado.buscarParticipacaoDe(usuarioLogado);
        if (participacao == null || !participacao.isFinalizada()) {
            throw new RegraDeNegocioException("Finalize o simulado para ver o relatorio.");
        }
        return participacao;
    }

    private void exigirAlunoDaMateria(Usuario usuarioLogado, Materia materia) {
        if (usuarioLogado == null || materia == null) {
            throw new DadoInvalidoException("Dados invalidos.");
        }
        if (!usuarioLogado.podeResponderSimulado() || !matrizPermite(usuarioLogado, Permissao.RESPONDER_SIMULADO)) {
            throw new AcessoNegadoException("Somente aluno responde simulado.");
        }
        boolean matriculado = false;
        for (Estudante estudante : materia.getEstudantes()) {
            if (estudante.ehOMesmoUsuario(usuarioLogado)) {
                matriculado = true;
            }
        }
        if (!matriculado) {
            throw new AcessoNegadoException("Voce nao esta matriculado nesta disciplina.");
        }
    }

    private void exigirDono(Usuario usuarioLogado, Participacao participacao) {
        if (usuarioLogado == null || participacao == null || !participacao.getEstudante().ehOMesmoUsuario(usuarioLogado)) {
            throw new AcessoNegadoException("Esta participacao nao e sua.");
        }
    }

    private void exigirParticipacaoAberta(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item) {
        exigirDono(usuarioLogado, participacao);
        if (participacao.isFinalizada()) {
            throw new RegraDeNegocioException("O simulado ja foi finalizado; as respostas nao mudam mais.");
        }
        if (!participacao.getSimulado().isAberto()) {
            throw new RegraDeNegocioException("O simulado foi encerrado pelo professor.");
        }
        if (item == null || !participacao.getSimulado().getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do simulado.");
        }
    }
}
