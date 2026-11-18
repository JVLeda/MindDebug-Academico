package model;

import java.util.HashMap;

/** O texto do aluno numa questao discursiva e a correcao do professor, criterio por criterio. */
public class RespostaDiscursiva extends Entidade {
    private ItemAvaliacao item;
    private String texto;
    private boolean corrigida;
    private HashMap<CriterioRubrica, Integer> notas = new HashMap<>();
    private String comentario = "";

    public RespostaDiscursiva(ItemAvaliacao item, String texto) {
        this.item = item;
        this.texto = texto;
    }

    public void trocarTexto(String novoTexto) {
        this.texto = novoTexto;
    }

    /** Usado tambem pelo DAO ao carregar uma resposta ja corrigida. */
    public void corrigir(HashMap<CriterioRubrica, Integer> notasPorCriterio, String comentarioGeral) {
        notas = new HashMap<>(notasPorCriterio);
        comentario = comentarioGeral;
        corrigida = true;
    }

    /** Media das notas dos criterios, de 0 a 10; zero enquanto nao foi corrigida. */
    public double calcularNota() {
        if (!corrigida || notas.isEmpty()) {
            return 0;
        }
        int soma = 0;
        for (CriterioRubrica criterio : CriterioRubrica.values()) {
            soma += getNota(criterio);
        }
        return soma / (double) CriterioRubrica.values().length;
    }

    public int getNota(CriterioRubrica criterio) {
        Integer nota = notas.get(criterio);
        if (nota == null) {
            return 0;
        }
        return nota;
    }

    public ItemAvaliacao getItem() {
        return item;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCorrigida() {
        return corrigida;
    }

    public String getComentario() {
        return comentario;
    }
}
