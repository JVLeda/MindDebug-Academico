package view;

import java.text.SimpleDateFormat;
import java.util.Date;

/** Formatos de exibicao usados pelas telas. */
public class Formato {

    /** Data no formato dd/mm/aaaa; sem data, devolve texto vazio. */
    public static String data(Date data) {
        if (data == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy").format(data);
    }

    /** Percentual sem casas decimais; -1 (sem dados) vira um traco. */
    public static String percentual(double valor) {
        if (valor < 0) {
            return "-";
        }
        return String.format("%.0f%%", valor);
    }

    /** Sim ou Nao, para colunas de tabela. */
    public static String simOuNao(boolean valor) {
        if (valor) {
            return "Sim";
        }
        return "Nao";
    }
}
