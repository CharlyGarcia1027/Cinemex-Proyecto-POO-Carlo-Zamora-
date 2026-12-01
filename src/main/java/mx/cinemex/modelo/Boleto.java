package mx.cinemex.modelo;

import mx.cinemex.util.Formato;

import java.util.UUID;

/** Un lugar comprado para una función específica (RN05). */
public class Boleto {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String VALIDO = "VALIDO";
    public static final String USADO = "USADO";

    private int idBoleto;
    private double precio;
    private String estado;
    private String codigo;
    private final Funcion funcion;
    private final Asiento asiento;

    /** Boleto nuevo: el precio sale de la función y del tipo de asiento. */
    public Boleto(Funcion funcion, Asiento asiento) {
        this.funcion = funcion;
        this.asiento = asiento;
        this.precio = funcion.calcularPrecio(asiento);
        this.estado = PENDIENTE;
    }

    /** Boleto leído de la base de datos. */
    public Boleto(int idBoleto, double precio, String estado, String codigo, Funcion funcion, Asiento asiento) {
        this.idBoleto = idBoleto;
        this.precio = precio;
        this.estado = estado;
        this.codigo = codigo;
        this.funcion = funcion;
        this.asiento = asiento;
    }

    /** Le asigna su código único y lo deja listo para usarse. */
    public void generarBoleto() {
        codigo = "CMX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        estado = VALIDO;
    }

    public String mostrarBoleto() {
        return "BOLETO " + codigo + "\n"
                + "Película: " + funcion.getPelicula().getNombre() + "\n"
                + "Cine: " + funcion.getSala().getCine().getNombre() + " - " + funcion.getSala().getNombre() + "\n"
                + "Función: " + Formato.fechaHora(funcion.getFechaHora()) + "\n"
                + "Asiento: " + asiento.mostrarInformacion() + "\n"
                + "Precio: " + Formato.moneda(precio);
    }

    public int getIdBoleto() {
        return idBoleto;
    }

    public void setIdBoleto(int idBoleto) {
        this.idBoleto = idBoleto;
    }

    public double getPrecio() {
        return precio;
    }

    public String getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public Asiento getAsiento() {
        return asiento;
    }
}
