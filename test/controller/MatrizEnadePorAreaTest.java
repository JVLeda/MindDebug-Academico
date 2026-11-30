package controller;

import controller.professor.BancoDeQuestoesController;
import controller.professor.SimuladoController;
import dao.BancoDados;
import excecao.RegraDeNegocioException;
import model.*;
import java.util.Date;

public class MatrizEnadePorAreaTest {
    public static void main(String[] args) {
        BancoDados banco = new BancoDados();
        new DadosIniciais().montar(banco);
        Curso curso = banco.getCursos().get(0);
        Materia materia = curso.getPeriodos().get(0).getMaterias().get(0);
        Professor professor = materia.getProfessor();
        FonteNormativa geral = new FonteNormativa("Geral", "", "Rascunho", "", new Date());
        FonteNormativa local = new FonteNormativa("EC", "", "Rascunho", "", new Date());
        local.setArea(curso.getArea());
        FonteNormativa outra = new FonteNormativa("Outra area", "", "Rascunho", "", new Date());
        outra.setArea("Matematica");
        CompetenciaEnade ce = new CompetenciaEnade(2026, ComponenteEnade.ESPECIFICO, "CE1", "EC", local);
        CompetenciaEnade externa = new CompetenciaEnade(2026, ComponenteEnade.ESPECIFICO, "CE1", "Outra", outra);
        CompetenciaEnade fg = new CompetenciaEnade(2026, ComponenteEnade.FORMACAO_GERAL, "FG1", "Geral", geral);
        ObjetoConhecimento objeto = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 1, "EC", local);
        ObjetoConhecimento externo = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 1, "Outra", outra);
        banco.getMatrizEnade().adicionarCompetencia(ce);
        banco.getMatrizEnade().adicionarCompetencia(externa);
        banco.getMatrizEnade().adicionarCompetencia(fg);
        banco.getMatrizEnade().adicionarObjeto(objeto);
        banco.getMatrizEnade().adicionarObjeto(externo);
        BancoDeQuestoesController controller = new BancoDeQuestoesController(banco);
        verificar(controller.listarCompetencias(materia, ComponenteEnade.ESPECIFICO).size()==1, "filtra competencias");
        verificar(controller.listarObjetos(materia, ComponenteEnade.ESPECIFICO).size()==1, "filtra objetos");
        verificar(controller.listarCompetencias(materia, ComponenteEnade.FORMACAO_GERAL).contains(fg), "mantem FG");
        controller.exigirArea(materia, ce, objeto);
        verificar(!geral.permiteArea(curso.getArea(), ComponenteEnade.ESPECIFICO),
                "fonte sem area so vale para Formacao Geral");
        boolean recusou = false;
        try {
            controller.cadastrarDiscursiva(professor, materia, externa, objeto, Dificuldade.FACIL, "", "Teste", "");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "recusa competencia de outra area antes de gravar");
        recusou = false;
        try {
            controller.cadastrarObjetiva(professor, materia, ce, externo, Dificuldade.FACIL, "", "Teste", "", null, null, 0);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "recusa objeto de outra area antes de gravar");
        QuestaoObjetiva item = new QuestaoObjetiva(professor, externa, externo, Dificuldade.FACIL, "", "Teste", "");
        for (int i=0; i<5; i++) {
            item.adicionarAlternativa(new AlternativaItem((char)('A'+i), "Texto", "Explicacao", i==0));
        }
        item.aprovar();
        materia.getItens().add(item);
        Simulado simulado = new Simulado("Teste", FinalidadeSimulado.REVISAO_TEMATICA, new Date());
        materia.getSimulados().add(simulado);
        SimuladoController simulados = new SimuladoController(banco);
        verificar(simulados.listarQuestoesDisponiveis(materia, simulado).isEmpty(), "simulado filtra area");
        recusou = false;
        try {
            simulados.adicionarQuestao(professor, materia, simulado, item);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "simulado recusa item de outra area");
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
