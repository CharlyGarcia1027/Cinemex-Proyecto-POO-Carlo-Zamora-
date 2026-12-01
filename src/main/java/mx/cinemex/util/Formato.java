package mx.cinemex.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de fecha y dinero para mostrar en pantalla. */
public final class Formato {

    private static final Locale MEXICO = Locale.forLanguageTag("es-MX");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy", MEXICO);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", MEXICO);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", MEXICO);

    private Formato() {
    }

    public static String fecha(LocalDateTime valor) {
        return valor == null ? "" : valor.format(FECHA);
    }

    public static String hora(LocalDateTime valor) {
        return valor == null ? "" : valor.format(HORA);
    }

    public static String fechaHora(LocalDateTime valor) {
        return valor == null ? "" : valor.format(FECHA_HORA);
    }

    public static String moneda(double cantidad) {
        return String.format(MEXICO, "$%,.2f", cantidad);
    }

    public static String duracion(int minutos) {
        if (minutos <= 0) {
            return "Duración no disponible";
        }
        return (minutos / 60) + " h " + (minutos % 60) + " min";
    }
}
