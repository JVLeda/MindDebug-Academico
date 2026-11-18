package controller.professor;

import controller.ControllerBase;
import dao.BancoDados;
import dao.ItemDao;
import excecao.DadoInvalidoException;
import excecao.MindDebugException;
import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.Dificuldade;
import model.ItemAvaliacao;
import model.Materia;
import model.ObjetoConhecimento;
import model.QuestaoDiscursiva;
import model.QuestaoObjetiva;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;

/**
 * Banco de questoes da disciplina, ligado a matriz ENADE (nova funcionalidade, modulo do Professor).
 * Toda questao tem competencia e objeto de conhecimento do mesmo componente; so a aprovada entra em simulado.
 */
public class BancoDeQuestoesController extends ControllerBase {
    private ItemDao itemDao = new ItemDao();

    public BancoDeQuestoesController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<CompetenciaEnade> listarCompetencias(ComponenteEnade componente) {
        return banco.getMatrizEnade().competenciasDo(componente);
    }

    public ArrayList<ObjetoConhecimento> listarObjetos(ComponenteEnade componente) {
        return banco.getMatrizEnade().objetosDo(componente);
    }

    /** Todos os objetos de conhecimento da matriz (formacao geral e componente especifico). */
    public ArrayList<ObjetoConhecimento> listarTodosOsObjetos() {
        return banco.getMatrizEnade().getObjetos();
    }

    /** Questao objetiva com cinco alternativas (A a E), a justificativa de cada uma e o indice da correta (0 a 4). */
    public QuestaoObjetiva cadastrarObjetiva(Usuario usuarioLogado, Materia materia, CompetenciaEnade competencia,
            ObjetoConhecimento objeto, Dificuldade dificuldade, String textoBase, String enunciado, String fonte,
            String[] alternativas, String[] justificativas, int indiceCorreta) {
        exigirProfessorDaMateria(usuarioLogado, materia, "cadastrar questao");
        validarClassificacao(competencia, objeto, dificuldade);
        if (alternativas == null || justificativas == null || alternativas.length != QuestaoObjetiva.ALTERNATIVAS
                || justificativas.length != QuestaoObjetiva.ALTERNATIVAS) {
            throw new DadoInvalidoException("Preencha as cinco alternativas e as justificativas.");
        }
        if (indiceCorreta < 0 || indiceCorreta >= QuestaoObjetiva.ALTERNATIVAS) {
            throw new DadoInvalidoException("Escolha a alternativa correta.");
        }
        QuestaoObjetiva questao = new QuestaoObjetiva(usuarioLogado, competencia, objeto, dificuldade, textoOuVazio(textoBase),
                validador.texto(enunciado, "Enunciado"), textoOuVazio(fonte));
        for (int i = 0; i < QuestaoObjetiva.ALTERNATIVAS; i++) {
            char letra = (char) ('A' + i);
            questao.adicionarAlternativa(new AlternativaItem(letra, validador.texto(alternativas[i], "Alternativa " + letra),
                    validador.texto(justificativas[i], "Justificativa da alternativa " + letra), i == indiceCorreta));
        }
        itemDao.inserir(materia, questao);
        materia.getItens().add(questao);
        return questao;
    }

    public QuestaoDiscursiva cadastrarDiscursiva(Usuario usuarioLogado, Materia materia, CompetenciaEnade competencia,
            ObjetoConhecimento objeto, Dificuldade dificuldade, String textoBase, String enunciado, String fonte) {
        exigirProfessorDaMateria(usuarioLogado, materia, "cadastrar questao");
        validarClassificacao(competencia, objeto, dificuldade);
        QuestaoDiscursiva questao = new QuestaoDiscursiva(usuarioLogado, competencia, objeto, dificuldade,
                textoOuVazio(textoBase), validador.texto(enunciado, "Enunciado"), textoOuVazio(fonte));
        itemDao.inserir(materia, questao);
        materia.getItens().add(questao);
        return questao;
    }

    /** A questao e conferida (cinco alternativas, uma correta) antes de ser aprovada. */
    public void aprovar(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "aprovar questao");
        exigirQuestaoDaMateria(materia, item);
        item.aprovar();
        try {
            itemDao.definirAprovado(item, true);
        } catch (MindDebugException erro) {
            item.voltarParaRascunho();
            throw erro;
        }
    }

    /** Questao que esta num simulado ja publicado continua aprovada. */
    public void voltarParaRascunho(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "voltar questao para rascunho");
        exigirQuestaoDaMateria(materia, item);
        for (Simulado simulado : materia.getSimulados()) {
            if (!simulado.isRascunho() && simulado.getItens().contains(item)) {
                throw new RegraDeNegocioException("A questao esta num simulado publicado e nao volta para rascunho.");
            }
        }
        itemDao.definirAprovado(item, false);
        item.voltarParaRascunho();
    }

    /** Questao que ja esta em algum simulado nao e excluida; o banco recusa. */
    public void remover(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "remover questao");
        exigirQuestaoDaMateria(materia, item);
        itemDao.remover(item);
        materia.getItens().remove(item);
    }

    private void validarClassificacao(CompetenciaEnade competencia, ObjetoConhecimento objeto, Dificuldade dificuldade) {
        if (competencia == null || objeto == null) {
            throw new DadoInvalidoException("Escolha a competencia e o objeto de conhecimento da matriz.");
        }
        if (competencia.getComponente() != objeto.getComponente()) {
            throw new RegraDeNegocioException("A competencia e o objeto precisam ser do mesmo componente da prova.");
        }
        if (dificuldade == null) {
            throw new DadoInvalidoException("Escolha a dificuldade.");
        }
    }

    private void exigirQuestaoDaMateria(Materia materia, ItemAvaliacao item) {
        if (item == null || !materia.getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do banco da disciplina.");
        }
    }

    private String textoOuVazio(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim();
    }
}
