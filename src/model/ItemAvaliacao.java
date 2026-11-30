package model;

import excecao.RegraDeNegocioException;

import java.util.ArrayList;

/**
 * Questao do banco de itens, ligada a matriz ENADE: componente, competencia e objeto de conhecimento.
 * So entra em simulado depois de aprovada. Cada tipo de questao (objetiva ou discursiva) e uma subclasse.
 */
public abstract class ItemAvaliacao extends Entidade {
    private Usuario autor;
    private CompetenciaEnade competencia;
    private ObjetoConhecimento objeto;
    private Dificuldade dificuldade;
    private String textoBase;
    private String enunciado;
    private String fonte;
    private boolean aprovado;

    public ItemAvaliacao(Usuario autor, CompetenciaEnade competencia, ObjetoConhecimento objeto, Dificuldade dificuldade,
            String textoBase, String enunciado, String fonte) {
        this.autor = autor;
        this.competencia = competencia;
        this.objeto = objeto;
        this.dificuldade = dificuldade;
        this.textoBase = textoBase;
        this.enunciado = enunciado;
        this.fonte = fonte;
    }

    /** "Objetiva" ou "Discursiva". */
    public abstract String getTipo();

    /** As alternativas da questao; a discursiva nao tem. */
    public abstract ArrayList<AlternativaItem> getAlternativas();

    /** Acrescenta a proxima alternativa (A, B, C...); a questao discursiva recusa. */
    public abstract void adicionarAlternativa(AlternativaItem alternativa);

    /** Confere se a questao esta completa para ser aprovada; cada tipo tem a sua regra. */
    protected abstract void validarParaAprovacao();

    public boolean isObjetiva() {
        return !getAlternativas().isEmpty();
    }

    public void aprovar() {
        validarParaAprovacao();
        aprovado = true;
    }

    /** Usado so pelo DAO, ao carregar uma questao ja aprovada. */
    public void marcarAprovado() {
        aprovado = true;
    }

    public void voltarParaRascunho() {
        aprovado = false;
    }

    protected void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new RegraDeNegocioException(mensagem);
        }
    }

    public ComponenteEnade getComponente() {
        return competencia.getComponente();
    }

    public Usuario getAutor() {
        return autor;
    }

    public CompetenciaEnade getCompetencia() {
        return competencia;
    }

    public ObjetoConhecimento getObjeto() {
        return objeto;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public String getTextoBase() {
        return textoBase;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public String getFonte() {
        return fonte;
    }

    public boolean isAprovado() {
        return aprovado;
    }

    public String getSituacao() {
        if (aprovado) {
            return "Aprovado";
        }
        return "Rascunho";
    }

    @Override
    public String toString() {
        String resumo = enunciado;
        if (resumo.length() > 60) {
            resumo = resumo.substring(0, 57) + "...";
        }
        return "[" + getTipo() + "] " + resumo;
    }
}
