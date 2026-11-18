package controller.administrador;

import controller.ControllerBase;
import dao.BancoDados;
import dao.ParticipanteDao;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Materia;
import model.Usuario;

import java.util.ArrayList;

/**
 * Gestao de Enturmacao (RF05J): quais alunos e monitores fazem parte da turma de cada disciplina.
 * O professor nao e enturmado aqui; ele e designado na Gestao de Disciplinas.
 */
public class EnturmacaoController extends ControllerBase {
    private ParticipanteDao participanteDao = new ParticipanteDao();

    public EnturmacaoController(BancoDados banco) {
        super(banco);
    }

    /** Alunos e monitores ativos que podem entrar numa turma (o perfil decide, polimorfismo). */
    public ArrayList<Usuario> listarEnturmaveis() {
        ArrayList<Usuario> enturmaveis = new ArrayList<>();
        for (Usuario usuario : banco.getUsuarios()) {
            if (usuario.podeSerEnturmado() && usuario.isAtivo()) {
                enturmaveis.add(usuario);
            }
        }
        return enturmaveis;
    }

    public ArrayList<Usuario> listarIntegrantes(Materia materia) {
        ArrayList<Usuario> integrantes = new ArrayList<>();
        if (materia == null) {
            return integrantes;
        }
        integrantes.addAll(materia.getEstudantes());
        integrantes.addAll(materia.getMonitores());
        return integrantes;
    }

    public void enturmar(Usuario usuarioLogado, Materia materia, Usuario usuario) {
        exigirGestaoDaEstrutura(usuarioLogado, "enturmar");
        exigirDados(materia, usuario);
        if (!usuario.podeSerEnturmado()) {
            throw new RegraDeNegocioException("So aluno e monitor entram na turma. O professor e definido na Gestao de Disciplinas.");
        }
        if (listarIntegrantes(materia).contains(usuario)) {
            throw new RegraDeNegocioException(usuario.getNome() + " ja faz parte desta turma.");
        }
        participanteDao.adicionar(materia, usuario);
        materia.adicionarParticipante(usuario);
        registrarAuditoria(usuarioLogado, "Enturmar", usuario.getNome() + " em " + materia.getNome());
    }

    public void desenturmar(Usuario usuarioLogado, Materia materia, Usuario usuario) {
        exigirGestaoDaEstrutura(usuarioLogado, "retirar da turma");
        exigirDados(materia, usuario);
        if (!listarIntegrantes(materia).contains(usuario)) {
            throw new RegraDeNegocioException(usuario.getNome() + " nao faz parte desta turma.");
        }
        participanteDao.remover(materia, usuario);
        materia.removerParticipante(usuario);
        registrarAuditoria(usuarioLogado, "Retirar da turma", usuario.getNome() + " de " + materia.getNome());
    }

    private void exigirDados(Materia materia, Usuario usuario) {
        if (materia == null) {
            throw new DadoInvalidoException("Selecione uma disciplina.");
        }
        if (usuario == null) {
            throw new DadoInvalidoException("Selecione um usuario.");
        }
    }
}
