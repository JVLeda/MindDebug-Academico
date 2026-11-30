package model;

import excecao.RegraDeNegocioException;

import java.util.ArrayList;
import java.util.Date;

/**
 * Simulado ENADE da disciplina. O professor monta com questoes aprovadas e publica; depois de publicado,
 * as questoes e a finalidade nao mudam. Os resultados sao chamados de "desempenho no simulado",
 * nunca de Conceito Enade.
 */
public class Simulado extends Entidade {
    public static final int MINIMO_PERCEPCOES = 5;

    private String titulo;
    private FinalidadeSimulado finalidade;
    private SituacaoSimulado situacao = SituacaoSimulado.RASCUNHO;
    private Date dataCriacao;
    private ArrayList<ItemAvaliacao> itens = new ArrayList<>();
    private ArrayList<Participacao> participacoes = new ArrayList<>();
    private ArrayList<PercepcaoSimulado> percepcoes = new ArrayList<>();

    public Simulado(String titulo, FinalidadeSimulado finalidade, Date dataCriacao) {
        this.titulo = titulo;
        this.finalidade = finalidade;
        this.dataCriacao = dataCriacao;
    }

    public void adicionarItem(ItemAvaliacao item) {
        exigirRascunho();
        if (!item.isAprovado()) {
            throw new RegraDeNegocioException("So questoes aprovadas entram no simulado.");
        }
        if (itens.contains(item)) {
            throw new RegraDeNegocioException("A questao ja esta no simulado.");
        }
        itens.add(item);
    }

    public void removerItem(ItemAvaliacao item) {
        exigirRascunho();
        itens.remove(item);
    }

    /** Usado pelo DAO ao carregar, na ordem gravada. */
    public void carregarItem(ItemAvaliacao item) {
        itens.add(item);
    }

    public void publicar() {
        exigirRascunho();
        if (itens.isEmpty()) {
            throw new RegraDeNegocioException("Adicione pelo menos uma questao antes de publicar.");
        }
        situacao = SituacaoSimulado.PUBLICADO;
    }

    public void encerrar() {
        if (situacao != SituacaoSimulado.PUBLICADO) {
            throw new RegraDeNegocioException("So um simulado publicado pode ser encerrado.");
        }
        situacao = SituacaoSimulado.ENCERRADO;
    }

    /** Usado pelo DAO ao carregar. */
    public void definirSituacao(SituacaoSimulado situacao) {
        this.situacao = situacao;
    }

    public boolean isAberto() {
        return situacao == SituacaoSimulado.PUBLICADO;
    }

    public boolean isRascunho() {
        return situacao == SituacaoSimulado.RASCUNHO;
    }

    private void exigirRascunho() {
        if (situacao != SituacaoSimulado.RASCUNHO) {
            throw new RegraDeNegocioException("O simulado ja foi publicado: as questoes e a finalidade nao mudam mais.");
        }
    }

    public ArrayList<ItemAvaliacao> itensDoComponente(ComponenteEnade componente) {
        ArrayList<ItemAvaliacao> lista = new ArrayList<>();
        for (ItemAvaliacao item : itens) {
            if (item.getComponente() == componente) {
                lista.add(item);
            }
        }
        return lista;
    }

    public ArrayList<ItemAvaliacao> itensDaCompetencia(CompetenciaEnade competencia) {
        ArrayList<ItemAvaliacao> lista = new ArrayList<>();
        for (ItemAvaliacao item : itens) {
            if (item.getCompetencia() == competencia) {
                lista.add(item);
            }
        }
        return lista;
    }

    public ArrayList<ItemAvaliacao> itensDoObjeto(ObjetoConhecimento objeto) {
        ArrayList<ItemAvaliacao> lista = new ArrayList<>();
        for (ItemAvaliacao item : itens) {
            if (item.getObjeto() == objeto) {
                lista.add(item);
            }
        }
        return lista;
    }

    public Participacao buscarParticipacaoDe(Usuario estudante) {
        for (Participacao participacao : participacoes) {
            if (participacao.getEstudante().ehOMesmoUsuario(estudante)) {
                return participacao;
            }
        }
        return null;
    }

    /** Media dos percentuais de acerto dos alunos que finalizaram, nas questoes da lista; -1 sem dados. */
    public double mediaNos(ArrayList<ItemAvaliacao> lista) {
        double soma = 0;
        int quantidade = 0;
        for (Participacao participacao : participacoes) {
            double percentual = participacao.percentualNos(lista);
            if (participacao.isFinalizada() && percentual >= 0) {
                soma += percentual;
                quantidade++;
            }
        }
        if (quantidade == 0) {
            return -1;
        }
        return soma / quantidade;
    }

    public int contarFinalizadas() {
        int quantidade = 0;
        for (Participacao participacao : participacoes) {
            if (participacao.isFinalizada()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    /** A percepcao da turma so aparece com pelo menos 5 respostas, para nao identificar ninguem. */
    public boolean temPercepcoesSuficientes() {
        return percepcoes.size() >= MINIMO_PERCEPCOES;
    }

    /** Media da dificuldade percebida (1 a 5). */
    public double mediaDaDificuldadePercebida() {
        if (percepcoes.isEmpty()) {
            return -1;
        }
        int soma = 0;
        for (PercepcaoSimulado percepcao : percepcoes) {
            soma += percepcao.getDificuldade();
        }
        return soma * 1.0 / percepcoes.size();
    }

    /** Media do preparo que os alunos disseram ter (1 a 5). */
    public double mediaDoPreparoPercebido() {
        if (percepcoes.isEmpty()) {
            return -1;
        }
        int soma = 0;
        for (PercepcaoSimulado percepcao : percepcoes) {
            soma += percepcao.getPreparo();
        }
        return soma * 1.0 / percepcoes.size();
    }

    /** Percentual dos alunos que acharam o tempo suficiente. */
    public double percentualTempoSuficiente() {
        if (percepcoes.isEmpty()) {
            return -1;
        }
        int sim = 0;
        for (PercepcaoSimulado percepcao : percepcoes) {
            if (percepcao.isTempoSuficiente()) {
                sim++;
            }
        }
        return sim * 100.0 / percepcoes.size();
    }

    public void adicionarParticipacao(Participacao participacao) {
        participacoes.add(participacao);
    }

    public void adicionarPercepcao(PercepcaoSimulado percepcao) {
        percepcoes.add(percepcao);
    }

    public String getTitulo() {
        return titulo;
    }

    public FinalidadeSimulado getFinalidade() {
        return finalidade;
    }

    public SituacaoSimulado getSituacao() {
        return situacao;
    }

    public Date getDataCriacao() {
        return dataCriacao;
    }

    public ArrayList<ItemAvaliacao> getItens() {
        return itens;
    }

    public ArrayList<Participacao> getParticipacoes() {
        return participacoes;
    }

    public ArrayList<PercepcaoSimulado> getPercepcoes() {
        return percepcoes;
    }

    @Override
    public String toString() {
        return titulo + " (" + finalidade.getNome() + ", " + situacao.getNome() + ")";
    }
}
