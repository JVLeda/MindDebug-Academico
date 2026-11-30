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
}
