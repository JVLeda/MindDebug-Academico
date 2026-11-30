package dao;

import model.Curso;
import model.Periodo;
import model.Materia;

// ES 7: regressao de integracao; leitura da demonstracao sem alterar dados compartilhados.
public class CoberturaMatrizPorAreaIntegracaoTest {
    public static void main(String[] args) {
        BancoDados banco = new BancoDao().carregar();
        // Cada curso ve 12 objetos de Formacao Geral e 20 da propria area.
        boolean ec = false;
        boolean bio = false;
        for (Curso curso : banco.getCursos()) {
            int esperado = 0;
            if ("EC".equals(curso.getSigla())) {
                esperado = 32;
                ec = true;
            } else if ("BIO".equals(curso.getSigla())) {
                esperado = 32;
                bio = true;
            }
            if (esperado > 0) {
                int disciplinas = 0;
                for (Periodo periodo : curso.getPeriodos()) {
                    for (Materia materia : periodo.getMaterias()) {
                        int quantidade = new PainelSimuladoDao().coberturaDaMatriz(materia).size();
                        if (quantidade != esperado) {
                            throw new AssertionError(curso.getSigla() + ": esperado " + esperado + ", obtido " + quantidade);
                        }
                        disciplinas++;
                    }
                }
                if (disciplinas == 0) {
                    throw new AssertionError("Demonstracao deve ter disciplinas de " + curso.getSigla());
                }
            }
        }
        if (!ec || !bio) {
            throw new AssertionError("Demonstracao deve conter EC e BIO.");
        }
        System.out.println("CoberturaMatrizPorAreaIntegracaoTest passou.");
    }
}
