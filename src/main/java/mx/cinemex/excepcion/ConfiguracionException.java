package mx.cinemex.excepcion;

/** Falta el archivo config.properties o alguna de sus claves. */
public class ConfiguracionException extends RuntimeException {

    public ConfiguracionException(String mensaje) {
        super(mensaje);
    }

    public ConfiguracionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
