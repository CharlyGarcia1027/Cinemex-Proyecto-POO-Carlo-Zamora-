package mx.cinemex.modelo;

/**
 * Un lugar dentro de una sala. No guarda si está ocupado: eso depende de la función,
 * y se averigua revisando los boletos vendidos.
 */
public class Asiento {

    public static final String TIPO_ESTANDAR = "Estandar";
    public static final String TIPO_VIP = "VIP";

    private int idAsiento;
    private String fila;
    private int numero;
    private String tipo;

    public Asiento(int idAsiento, String fila, int numero, String tipo) {
        this.idAsiento = idAsiento;
        this.fila = fila;
        this.numero = numero;
        this.tipo = tipo;
    }

    public String mostrarInformacion() {
        return fila + numero + " (" + tipo + ")";
    }

    /** Solo el nombre del lugar, por ejemplo "C4". */
    public String getEtiqueta() {
        return fila + numero;
    }

    public boolean esVip() {
        return TIPO_VIP.equalsIgnoreCase(tipo);
    }

    public int getIdAsiento() {
        return idAsiento;
    }

    public String getFila() {
        return fila;
    }

    public int getNumero() {
        return numero;
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Asiento a && idAsiento != 0 && idAsiento == a.idAsiento;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idAsiento);
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}
