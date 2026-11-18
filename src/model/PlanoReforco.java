package model;

import excecao.RegraDeNegocioException;

import java.util.Date;

/**
 * Plano de reforco (nova funcionalidade): nasce de um simulado diagnostico em que a turma foi mal num
 * objeto de conhecimento, junta grupo de estudo e revisao, e termina com um simulado de reavaliacao.
 * O antes x depois compara o percentual de acertos da turma nesse objeto nos dois simulados.
 */
public class PlanoReforco extends Entidade {
    private ObjetoConhecimento objeto;
    private Aula aula;
    private GrupoEstudo grupo;
    private Simulado diagnostico;
    private Simulado reavaliacao;
    private String descricao;
    private boolean concluido;
    private Date dataAbertura;
    private Date dataConclusao;

    public PlanoReforco(ObjetoConhecimento objeto, Aula aula, GrupoEstudo grupo, Simulado diagnostico, String descricao,
            Date dataAbertura) {
        this.objeto = objeto;
        this.aula = aula;
        this.grupo = grupo;
        this.diagnostico = diagnostico;
        this.descricao = descricao;
        this.dataAbertura = dataAbertura;
    }

    public void concluir(Simulado simuladoDeReavaliacao, Date data) {
        if (concluido) {
            throw new RegraDeNegocioException("O plano ja foi concluido.");
        }
        carregarConclusao(simuladoDeReavaliacao, data);
    }

    /** Usado tambem pelo DAO ao carregar um plano ja concluido. */
    public void carregarConclusao(Simulado simuladoDeReavaliacao, Date data) {
        reavaliacao = simuladoDeReavaliacao;
        dataConclusao = data;
        concluido = true;
    }

    /** Percentual de acertos da turma no objeto, no simulado diagnostico; -1 sem dados. */
    public double percentualAntes() {
        return diagnostico.mediaNos(diagnostico.itensDoObjeto(objeto));
    }

    /** Percentual de acertos da turma no objeto, no simulado de reavaliacao; -1 sem dados. */
    public double percentualDepois() {
        if (reavaliacao == null) {
            return -1;
        }
        return reavaliacao.mediaNos(reavaliacao.itensDoObjeto(objeto));
    }

    public boolean temGanhoMedido() {
        return percentualAntes() >= 0 && percentualDepois() >= 0;
    }

    /** Diferenca em pontos percentuais entre depois e antes; so vale com temGanhoMedido(). */
    public double calcularGanho() {
        return percentualDepois() - percentualAntes();
    }

    public ObjetoConhecimento getObjeto() {
        return objeto;
    }

    public Aula getAula() {
        return aula;
    }

    public GrupoEstudo getGrupo() {
        return grupo;
    }

    public Simulado getDiagnostico() {
        return diagnostico;
    }

    public Simulado getReavaliacao() {
        return reavaliacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public Date getDataAbertura() {
        return dataAbertura;
    }

    public Date getDataConclusao() {
        return dataConclusao;
    }
}
