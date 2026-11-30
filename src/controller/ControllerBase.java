package controller;

import dao.BancoDados;
import dao.LogAuditoriaDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Aula;
import model.LogAuditoria;
import model.Materia;
import model.Permissao;
import model.Usuario;
import util.Validador;

/**
 * Base dos controllers por ator. Guarda os dados carregados do banco e as verificacoes
 * usadas por mais de um modulo. Cada controller filho recebe as acoes das telas de um modulo,
 * confere permissoes e regras, grava pelo DAO e so depois muda os objetos em memoria.
 *
 * Permissao em duas camadas: a regra do codigo (metodos pode... de cada perfil) diz o que o perfil
 * pode fazer, e a matriz de permissoes do administrador so restringe. Uma acao passa quando as duas permitem.
 */
public abstract class ControllerBase {
    protected BancoDados banco;
    protected Validador validador = new Validador();
    private LogAuditoriaDao logAuditoriaDao = new LogAuditoriaDao();

    protected ControllerBase(BancoDados banco) {
        this.banco = banco;
    }

    /** A matriz vigente libera esta permissao para o perfil do usuario? */
    protected boolean matrizPermite(Usuario usuario, Permissao permissao) {
        return banco.getMatriz().permite(usuario.getPerfil(), permissao);
    }

    protected void exigirGestaoDaEstrutura(Usuario usuario, String acao) {
        if (usuario == null || !usuario.podeGerenciarEstrutura()
                || !matrizPermite(usuario, Permissao.GERENCIAR_ESTRUTURA)) {
            negarAcesso(acao);
        }
    }

    /** Aulas, grupos de estudo, questoes e simulados: so o professor da materia (RN01J). */
    protected void exigirProfessorDaMateria(Usuario usuario, Materia materia, String acao) {
        exigirDados(usuario, materia);
        if (!gerenciaAMateria(usuario, materia)) {
            negarAcesso(acao);
        }
    }

    /** Monitores da materia: o professor da materia ou o administrador, que cuida da enturmacao (RF05J). */
    protected void exigirProfessorDaMateriaOuAdministrador(Usuario usuario, Materia materia, String acao) {
        exigirDados(usuario, materia);
        boolean administrador = usuario.podeGerenciarEstrutura() && matrizPermite(usuario, Permissao.GERENCIAR_ESTRUTURA);
        if (!gerenciaAMateria(usuario, materia) && !administrador) {
            negarAcesso(acao);
        }
    }

    /** O autor sempre apaga o que e dele; o conteudo de outra pessoa exige a permissao de moderar. */
    protected boolean podeApagar(Usuario usuario, Usuario autor) {
        if (usuario == null || !usuario.podeApagarConteudoDe(autor)) {
            return false;
        }
        return usuario.ehOMesmoUsuario(autor) || matrizPermite(usuario, Permissao.MODERAR_CONTEUDO);
    }

    protected void negarAcesso(String acao) {
        throw new AcessoNegadoException("Sem permissao para " + acao + ".");
    }

    protected void validarAulaDaMateria(Materia materia, Aula aula) {
        if (materia == null || aula == null || !materia.getAulas().contains(aula)) {
            throw new RegraDeNegocioException("A aula nao pertence a esta materia.");
        }
    }

    /** Grava quem fez a acao, quando e o que mudou. Chamado so depois que a acao foi gravada. */
    protected void registrarAuditoria(Usuario usuario, String acao, String detalhes) {
        logAuditoriaDao.registrar(new LogAuditoria(usuario, acao, detalhes));
    }

    private boolean gerenciaAMateria(Usuario usuario, Materia materia) {
        return usuario.podeGerenciarMateria(materia) && matrizPermite(usuario, Permissao.GERENCIAR_MATERIA);
    }

    private void exigirDados(Usuario usuario, Materia materia) {
        if (usuario == null || materia == null) {
            throw new DadoInvalidoException("Dados invalidos.");
        }
    }
}
