package dao;

import excecao.PersistenciaException;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.Conexao;

public class CargaDemonstracaoIntegracaoTest {
    public static void main(String[] args) throws SQLException {
        DadosDemonstracaoDao carga = new DadosDemonstracaoDao();
        carga.carregar(new File("test/dao/dados/arquivo_ausente.sql"));
        verificarFalha(carga, "test/dao/dados/demonstracao_erro.sql", "INSERT INTO tabela_inexistente_da_carga");
        verificarFalha(carga, "test/dao/dados/demonstracao_incompleta.sql", "Falta ponto e virgula");
    }

    private static void verificarFalha(DadosDemonstracaoDao carga, String caminho, String detalhe) throws SQLException {
        boolean recusou = false;
        try {
            carga.carregar(new File(caminho));
        } catch (PersistenciaException esperado) {
            recusou = esperado.getMessage().contains("comando 2") && esperado.getMessage().contains(detalhe);
        }
        if (!recusou) {
            throw new AssertionError("Deve indicar o segundo comando e seu erro: " + caminho);
        }
        Connection conexao = Conexao.getConnection();
        try {
            PreparedStatement consulta = conexao.prepareStatement("SELECT id FROM cursos WHERE sigla='TESTE_CARGA' OR sigla='TESTE_CARGA2'");
            try {
                ResultSet resultado = consulta.executeQuery();
                try {
                    if (resultado.next()) {
                        throw new AssertionError("A falha deve desfazer todos os comandos do arquivo.");
                    }
                } finally {
                    resultado.close();
                }
            } finally {
                consulta.close();
            }
        } finally {
            conexao.close();
        }
    }
}
