package controller.administrador;

import controller.ControllerBase;
import dao.BancoDados;
import dao.LogAuditoriaDao;
import dao.PerfilDao;
import model.Curso;
import model.LogAuditoria;
import model.Materia;
import model.Perfil;
import model.Periodo;
import model.PlanoReforco;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Painel inicial do Administrador: indicadores do sistema e as ultimas acoes do log de auditoria.
 * So leitura; a contagem por perfil vem do banco (LEFT JOIN com GROUP BY), as demais da memoria.
 */
public class PainelAdministradorController extends ControllerBase {
    private PerfilDao perfilDao = new PerfilDao();
    private LogAuditoriaDao logAuditoriaDao = new LogAuditoriaDao();

    public PainelAdministradorController(BancoDados banco) {
        super(banco);
    }

    public HashMap<Perfil, Integer> contarUsuariosPorPerfil(Usuario usuarioLogado) {
        exigirGestaoDaEstrutura(usuarioLogado, "ver o painel");
        return perfilDao.contarUsuariosPorPerfil();
    }

    public int contarCursos() {
        return banco.getCursos().size();
    }

    public int contarDisciplinas() {
        return listarDisciplinas().size();
    }

    public int contarDisciplinasSemProfessor() {
        int quantidade = 0;
        for (Materia materia : listarDisciplinas()) {
            if (materia.getProfessor() == null) {
                quantidade++;
            }
        }
        return quantidade;
    }

    public int contarContasDesativadas() {
        int quantidade = 0;
        for (Usuario usuario : banco.getUsuarios()) {
            if (!usuario.isAtivo()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    public int contarTrocasDeSenhaPendentes() {
        int quantidade = 0;
        for (Usuario usuario : banco.getUsuarios()) {
            if (usuario.isAtivo() && usuario.isTrocaDeSenhaObrigatoria()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    /** Simulados ENADE ja publicados (ou encerrados) em todas as disciplinas. */
    public int contarSimuladosAplicados() {
        int quantidade = 0;
        for (Materia materia : listarDisciplinas()) {
            for (Simulado simulado : materia.getSimulados()) {
                if (!simulado.isRascunho()) {
                    quantidade++;
                }
            }
        }
        return quantidade;
    }

    /** Planos de reforco abertos (concluido = false) ou concluidos (concluido = true). */
    public int contarPlanos(boolean concluido) {
        int quantidade = 0;
        for (Materia materia : listarDisciplinas()) {
            for (PlanoReforco plano : materia.getPlanos()) {
                if (plano.isConcluido() == concluido) {
                    quantidade++;
                }
            }
        }
        return quantidade;
    }

    /**
     * Media do ganho (depois - antes, em pontos percentuais) dos planos com antes x depois medido.
     * So agregados: o administrador nao ve o resultado de nenhum aluno. Sem planos medidos, devolve 0
     * e o painel usa contarPlanosComGanhoMedido() para mostrar "sem dados".
     */
    public double calcularGanhoMedioDosPlanos() {
        double soma = 0;
        int quantidade = 0;
        for (Materia materia : listarDisciplinas()) {
            for (PlanoReforco plano : materia.getPlanos()) {
                if (plano.temGanhoMedido()) {
                    soma += plano.calcularGanho();
                    quantidade++;
                }
            }
        }
        if (quantidade == 0) {
            return 0;
        }
        return soma / quantidade;
    }

    public int contarPlanosComGanhoMedido() {
        int quantidade = 0;
        for (Materia materia : listarDisciplinas()) {
            for (PlanoReforco plano : materia.getPlanos()) {
                if (plano.temGanhoMedido()) {
                    quantidade++;
                }
            }
        }
        return quantidade;
    }

    /** As acoes mais recentes do log, da mais nova para a mais antiga. */
    public ArrayList<LogAuditoria> listarUltimasAcoes(Usuario usuarioLogado, int limite) {
        exigirGestaoDaEstrutura(usuarioLogado, "ver o log de auditoria");
        ArrayList<LogAuditoria> todas = logAuditoriaDao.listar();
        ArrayList<LogAuditoria> ultimas = new ArrayList<>();
        for (int i = 0; i < todas.size() && i < limite; i++) {
            ultimas.add(todas.get(i));
        }
        return ultimas;
    }

    private ArrayList<Materia> listarDisciplinas() {
        ArrayList<Materia> disciplinas = new ArrayList<>();
        for (Curso curso : banco.getCursos()) {
            for (Periodo periodo : curso.getPeriodos()) {
                disciplinas.addAll(periodo.getMaterias());
            }
        }
        return disciplinas;
    }
}
