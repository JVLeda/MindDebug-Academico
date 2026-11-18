package view.administrador;

import model.LogAuditoria;
import view.Formato;

/** Uma linha da tabela de ultimas acoes do log de auditoria. */
public class LinhaLog {
    private LogAuditoria log;

    public LinhaLog(LogAuditoria log) {
        this.log = log;
    }

    public String getQuando() {
        return Formato.data(log.getData()) + " " + log.getHora();
    }

    public String getUsuario() {
        if (log.getUsuario() == null) {
            return "";
        }
        return log.getUsuario().getNome();
    }

    public String getAcao() {
        return log.getAcao();
    }

    public String getDetalhes() {
        return log.getDetalhes();
    }
}
