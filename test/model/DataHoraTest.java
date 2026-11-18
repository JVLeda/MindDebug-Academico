package model;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public class DataHoraTest {
    public static void main(String[] args) throws ParseException {
        testarHoraDaMensagem();
    }

    private static void testarHoraDaMensagem() throws ParseException {
        Professor autor = new Professor("Professor", "prof", "prof@teste.edu", "1234");
        Mensagem mensagem = new Mensagem(autor, "Bom dia");
        String hora = mensagem.getHora();

        verificar(hora.length() == 5, "A hora da mensagem deve ter o formato HH:mm. Atual: " + hora);
        confirmarFormato("HH:mm", hora);
        verificar(("[" + hora + "] Professor: Bom dia").equals(mensagem.toString()),
                "O texto da mensagem deve mostrar hora, autor e conteudo.");
    }

    private static void confirmarFormato(String formato, String texto) throws ParseException {
        SimpleDateFormat leitor = new SimpleDateFormat(formato);
        leitor.setLenient(false);
        leitor.parse(texto);
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
