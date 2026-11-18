package view.monitor;

import model.HorarioMonitor;

/** Uma linha da tabela de horarios do proprio monitor. */
public class LinhaMeuHorario {
    private HorarioMonitor horario;

    public LinhaMeuHorario(HorarioMonitor horario) {
        this.horario = horario;
    }

    public String getDisciplina() {
        return horario.getMateria().getNome();
    }

    public String getDia() {
        return horario.getDia().getNome();
    }

    public String getInicio() {
        return horario.getHoraInicio();
    }

    public String getTermino() {
        return horario.getHoraFim();
    }
}
