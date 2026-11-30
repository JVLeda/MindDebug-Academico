package model;

/**
 * Percepcao anonima sobre um simulado. Nao guarda quem respondeu: no banco, a tabela nao tem
 * chave estrangeira para o aluno, e o resultado so aparece com cinco ou mais respostas.
 */
public class PercepcaoSimulado extends Entidade {
    private int dificuldade;
    private boolean tempoSuficiente;
    private int preparo;
    private String comentario;

    public PercepcaoSimulado(int dificuldade, boolean tempoSuficiente, int preparo, String comentario) {
        this.dificuldade = dificuldade;
        this.tempoSuficiente = tempoSuficiente;
        this.preparo = preparo;
        this.comentario = comentario;
    }

    /** 1 (muito facil) a 5 (muito dificil). */
    public int getDificuldade() {
        return dificuldade;
    }

    public boolean isTempoSuficiente() {
        return tempoSuficiente;
    }

    /** 1 (as aulas nao prepararam) a 5 (prepararam muito bem). */
    public int getPreparo() {
        return preparo;
    }

    public String getComentario() {
        return comentario;
    }
}
