package dao;

import controller.DadosIniciais;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.Conexao;

// Integridade da carga: BD 8 (JOIN, subconsultas e agregacao), ES 7 (testes).
public class DadosDemonstracaoIntegracaoTest {
    public static void main(String[] args) throws SQLException {
        BancoDados banco = new BancoDao().carregar();
        new DadosIniciais().gravarSeVazio(banco);
        Connection conexao = Conexao.getConnection();
        try {
            exigirSemLinhas(conexao,
                    "SELECT i.id FROM itens_avaliacao i LEFT JOIN alternativas_item a ON a.item_id=i.id "
                    + "WHERE i.tipo='Objetiva' GROUP BY i.id HAVING COUNT(a.id)<>5 OR SUM(a.correta)<>1",
                    "Todo item objetivo deve ter cinco alternativas e exatamente uma correta.");
            exigirSemLinhas(conexao,
                    "SELECT id FROM alternativas_item WHERE justificativa IS NULL OR TRIM(justificativa)=''",
                    "Toda alternativa deve ter justificativa.");
            exigirSemLinhas(conexao,
                    "SELECT s.id FROM simulados s LEFT JOIN questoes_simulado q ON q.simulado_id=s.id "
                    + "GROUP BY s.id HAVING COUNT(q.item_id)=0",
                    "Todo simulado deve ter pelo menos uma questao.");
            exigirSemLinhas(conexao,
                    "SELECT m.id FROM materias m WHERE m.professor_id IS NULL AND ("
                    + "EXISTS (SELECT id FROM aulas WHERE materia_id=m.id) OR "
                    + "EXISTS (SELECT id FROM materiais WHERE materia_id=m.id) OR "
                    + "EXISTS (SELECT id FROM itens_avaliacao WHERE materia_id=m.id) OR "
                    + "EXISTS (SELECT id FROM simulados WHERE materia_id=m.id))",
                    "Toda disciplina com conteudo deve ter professor.");
            exigirSemLinhas(conexao,
                    "SELECT i.id FROM itens_avaliacao i INNER JOIN materias m ON m.id=i.materia_id "
                    + "INNER JOIN periodos p ON p.id=m.periodo_id INNER JOIN cursos c ON c.id=p.curso_id "
                    + "INNER JOIN competencias_enade ce ON ce.id=i.competencia_id "
                    + "INNER JOIN fontes_normativas fc ON fc.id=ce.fonte_id "
                    + "INNER JOIN objetos_conhecimento o ON o.id=i.objeto_id "
                    + "INNER JOIN fontes_normativas fo ON fo.id=o.fonte_id "
                    + "WHERE (fc.area IS NOT NULL AND fc.area<>c.area) OR (fo.area IS NOT NULL AND fo.area<>c.area) "
                    + "OR (fc.area IS NULL AND ce.componente<>'Formacao Geral') "
                    + "OR (fo.area IS NULL AND o.componente<>'Formacao Geral')",
                    "Competencias e objetos devem ser de Formacao Geral ou da area do curso.");
            exigirSemLinhas(conexao,
                    "SELECT mt.id FROM materiais mt INNER JOIN aulas a ON a.id=mt.aula_id WHERE a.materia_id<>mt.materia_id",
                    "O material e a aula devem ser da mesma disciplina.");
            verificarArquivos(conexao);
        } finally {
            conexao.close();
        }
        System.out.println("DadosDemonstracaoIntegracaoTest: integridade conferida.");
    }

    private static void exigirSemLinhas(Connection conexao, String sql, String mensagem) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(sql);
        try {
            ResultSet resultado = consulta.executeQuery();
            try {
                if (resultado.next()) {
                    throw new AssertionError(mensagem + " Registro: " + resultado.getInt(1));
                }
            } finally {
                resultado.close();
            }
        } finally {
            consulta.close();
        }
    }

    private static void verificarArquivos(Connection conexao) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT referencia, tipo, aula_id FROM materiais");
        try {
            ResultSet resultado = consulta.executeQuery();
            try {
                while (resultado.next()) {
                    String referencia = resultado.getString("referencia");
                    if (resultado.getInt("aula_id") > 0 || "Texto de aula".equals(resultado.getString("tipo")) || referencia.startsWith("docs/aulas/")) {
                        File arquivo = new File(referencia);
                        String raiz = new File("docs/aulas").getAbsolutePath() + File.separator;
                        if (!referencia.startsWith("docs/aulas/") || referencia.contains("..")
                                || !arquivo.getAbsolutePath().startsWith(raiz) || !arquivo.isFile()) {
                            throw new AssertionError("Arquivo de aula ausente ou fora de docs/aulas/: " + referencia);
                        }
                    }
                }
            } finally {
                resultado.close();
            }
        } finally {
            consulta.close();
        }
    }
}
