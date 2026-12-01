package mx.cinemex.excepcion;

/** Envuelve los errores de SQL para que las capas de arriba no dependan de java.sql. */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
