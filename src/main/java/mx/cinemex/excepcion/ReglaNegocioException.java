package mx.cinemex.excepcion;

/** Se lanza cuando algo no cumple una regla de negocio (por ejemplo, vender un asiento dos veces). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
