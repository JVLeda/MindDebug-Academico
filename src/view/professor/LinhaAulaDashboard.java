package view.professor;

import model.Aula;

/** Uma linha da tabela do dashboard, com os valores da aula ja escritos para a tela. */
public class LinhaAulaDashboard {
    private Aula aula;
    private int totalAlunos;

    public LinhaAulaDashboard(Aula aula, int totalAlunos) {
        this.aula = aula;
        this.totalAlunos = totalAlunos;
    }

    public String getAula() {
        return aula.getTitulo();
    }

    public String getData() {
        return aula.getData();
    }

    public String getParticipacao() {
        return aula.getFeedbacks().size() + " de " + totalAlunos + " (" + aula.getParticipacaoDaTurma(totalAlunos) + ")";
    }

    public String getMedia() {
        if (aula.getFeedbacks().isEmpty()) {
            return "Sem dados";
        }
        return String.format("%.1f", aula.calcularMedia());
    }

    public String getStatus() {
        return aula.getStatus();
    }

    public String getAcaoPedagogica() {
        return aula.getAcaoPedagogica();
    }

    public int getTentativasQuiz() {
        return aula.getQuantidadeTentativasQuiz();
    }

    public String getMediaQuiz() {
        if (aula.getQuantidadeTentativasQuiz() == 0) {
            return "Sem dados";
        }
        return String.format("%.1f%%", aula.calcularMediaAcertosQuiz());
    }
}
