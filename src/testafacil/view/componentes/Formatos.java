package testafacil.view.componentes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Formatação de datas e textos para mostrar nas telas.
 */
public final class Formatos {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DIA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private Formatos() {
    }

    /** "hoje 10:40", "ontem 17:12" ou "18/11 09:58". */
    public static String quando(LocalDateTime dataHora) {
        if (dataHora == null) {
            return "";
        }
        LocalDate dia = dataHora.toLocalDate();
        LocalDate hoje = LocalDate.now();
        if (dia.equals(hoje)) {
            return "hoje " + dataHora.format(HORA);
        }
        if (dia.equals(hoje.minusDays(1))) {
            return "ontem " + dataHora.format(HORA);
        }
        return dataHora.format(DIA_HORA);
    }

    /** Passos digitados um por linha viram uma lista numerada em HTML. */
    public static String passosNumerados(String passos) {
        if (passos == null || passos.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int n = 1;
        for (String linha : passos.split("\n")) {
            String limpa = linha.trim().replaceFirst("^\\d+[.)]\\s*", "");
            if (!limpa.isEmpty()) {
                sb.append(n++).append(". ").append(Tema.html(limpa)).append("<br>");
            }
        }
        return sb.toString();
    }

    /** Primeiro nome (ex.: "Jhenifer Christ" vira "Jhenifer"). */
    public static String primeiroNome(String nome) {
        if (nome == null) {
            return "";
        }
        int espaco = nome.indexOf(' ');
        return espaco < 0 ? nome : nome.substring(0, espaco);
    }

    /** Percentual inteiro de parte em total (0 quando total é 0). */
    public static int percentual(int parte, int total) {
        return total == 0 ? 0 : Math.round(parte * 100f / total);
    }
}
