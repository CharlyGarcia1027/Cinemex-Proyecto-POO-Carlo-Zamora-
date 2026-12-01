package mx.cinemex.dao;

import java.sql.SQLException;

/** Códigos de error de MySQL que necesitamos distinguir para dar mensajes claros. */
final class ErroresSql {

    private static final int LLAVE_DUPLICADA = 1062;
    private static final int HIJO_REFERENCIADO = 1451;   // se quiso borrar algo que otra tabla usa
    private static final int PADRE_INEXISTENTE = 1452;

    private ErroresSql() {
    }

    static boolean esDuplicado(SQLException e) {
        return e.getErrorCode() == LLAVE_DUPLICADA;
    }

    static boolean esLlaveForanea(SQLException e) {
        return e.getErrorCode() == HIJO_REFERENCIADO || e.getErrorCode() == PADRE_INEXISTENTE;
    }
}
