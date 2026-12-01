package mx.cinemex.excepcion;

/** Errores al hablar con la API de TMDB. El mensaje ya esta pensado para mostrarse al usuario. */
public class TmdbException extends RuntimeException {

    public TmdbException(String mensaje) {
        super(mensaje);
    }

    public TmdbException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
