package view.comum;

import model.Aula;

/** Uma linha da tabela de resultados do quiz, com os valores ja escritos para a tela. */
public class LinhaResultadoQuiz {
    private Aula aula;

    public LinhaResultadoQuiz(Aula aula) {
        this.aula = aula;
    }

    public String getAula() {
        return aula.getTitulo();
    }

    public String getQuiz() {
        if (aula.getQuiz() == null) {
            return "Sem quiz";
        }
        return aula.getQuiz().getTitulo();
    }

    public int getTentativas() {
        return aula.getQuantidadeTentativasQuiz();
    }

    public String getMediaDeAcertos() {
        if (aula.getQuantidadeTentativasQuiz() == 0) {
            return "Sem dados";
        }
        return String.format("%.1f%%", aula.calcularMediaAcertosQuiz());
    }
}
