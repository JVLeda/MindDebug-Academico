package controller;

import controller.professor.AulaController;
import controller.professor.BancoDeQuestoesController;
import dao.BancoDados;
import excecao.RegraDeNegocioException;
import model.*;
import java.util.Date;

// ES 7: regressao; POO 1.9: excecao antes da persistencia.
public class AulaPorAreaSemBancoTest {
    public static void main(String[] args) {
        BancoDados banco = DadosDeTesteEmMemoria.montar();
        Curso curso = banco.getCursos().get(0);
        Materia materia = curso.getPeriodos().get(0).getMaterias().get(0);
        curso.copiarDadosDe(new Curso("Biologia", "BIO", "Biologia", 3000, "Coordenacao"));
        FonteNormativa fonte = new FonteNormativa("EC", "", "", "", new Date());
        fonte.setArea("Engenharia de Computacao");
        ObjetoConhecimento externo = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 1,
                "Sistemas operacionais", fonte);
        banco.getMatrizEnade().adicionarObjeto(externo);
        Aula aula = materia.getAulas().get(0);
        try {
            new AulaController(banco).vincularObjeto(materia.getProfessor(), materia, aula, externo);
            throw new AssertionError("Deve recusar objeto de EC na aula de BIO.");
        } catch (RegraDeNegocioException esperado) {
            if (!esperado.getMessage().contains("area do curso")) {
                throw new AssertionError("Deve recusar pela area antes do DAO.", esperado);
            }
        }
        if (aula.getObjetos().contains(externo)) {
            throw new AssertionError("Recusa deve preservar objetos da aula.");
        }
        FonteNormativa geral = new FonteNormativa("FG", "", "", "", new Date());
        ObjetoConhecimento fg = new ObjetoConhecimento(2026, ComponenteEnade.FORMACAO_GERAL, 1, "Etica", geral);
        fonte = new FonteNormativa("BIO", "", "", "", new Date());
        fonte.setArea(curso.getArea());
        ObjetoConhecimento local = new ObjetoConhecimento(2026, ComponenteEnade.ESPECIFICO, 1, "Celulas", fonte);
        banco.getMatrizEnade().adicionarObjeto(fg);
        banco.getMatrizEnade().adicionarObjeto(local);
        BancoDeQuestoesController questoes = new BancoDeQuestoesController(banco);
        if (!questoes.listarObjetos(materia, ComponenteEnade.FORMACAO_GERAL).contains(fg)
                || !questoes.listarObjetos(materia, ComponenteEnade.ESPECIFICO).contains(local)
                || questoes.listarObjetos(materia, ComponenteEnade.ESPECIFICO).contains(externo)) {
            throw new AssertionError("Lista deve oferecer FG e BIO, sem EC.");
        }
        System.out.println("AulaPorAreaSemBancoTest passou.");
    }
}
