package view.aluno;

import model.Aula;
import model.Feedback;
import model.Usuario;

/** Uma linha do acompanhamento do aluno: a aula, a nota que ele deu e a media da turma (nunca a de outro aluno). */
public class LinhaMinhaAula {
    private Aula aula;
    private Usuario aluno;

    public LinhaMinhaAula(Aula aula, Usuario aluno) {
        this.aula = aula;
        this.aluno = aluno;
    }

    public String getAula() {
        return aula.getTitulo();
    }

    public String getData() {
        return aula.getData();
    }

    public String getConteudo() {
        return aula.getDescricao();
    }

    public String getMinhaNota() {
        Feedback meu = aula.buscarFeedbackDe(aluno);
        if (meu == null) {
            return "Ainda nao respondi";
        }
        return String.valueOf(meu.getNota());
    }

    public String getMediaDaTurma() {
        if (aula.getFeedbacks().isEmpty()) {
            return "Sem dados";
        }
        return String.format("%.1f", aula.calcularMedia());
    }

    public String getStatus() {
        return aula.getStatus();
    }
}
