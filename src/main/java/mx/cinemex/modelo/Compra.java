package mx.cinemex.modelo;

import mx.cinemex.excepcion.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Agrupa los boletos que un cliente adquiere en una sola operación (RN04). */
public class Compra {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String RECHAZADA = "RECHAZADA";

    private int idCompra;
    private LocalDateTime fecha;
    private double total;
    private String estado;
    private final ArrayList<Boleto> boletos = new ArrayList<>();
    private Pago pago;

    /** Compra nueva, todavía sin confirmar. */
    public Compra() {
        this.fecha = LocalDateTime.now();
        this.estado = PENDIENTE;
    }

    /** Compra leída de la base de datos. */
    public Compra(int idCompra, LocalDateTime fecha, double total, String estado) {
        this.idCompra = idCompra;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
    }

    public void agregarBoleto(Boleto boleto) {
        boletos.add(boleto);
        calcularTotal();
    }

    /** RN10: el total es la suma de los precios de los boletos. */
    public double calcularTotal() {
        double suma = 0;
        for (Boleto boleto : boletos) {
            suma += boleto.getPrecio();
        }
        total = Math.round(suma * 100.0) / 100.0;
        return total;
    }

    /** RN07: solo se confirma si el pago fue aprobado. */
    public void confirmarCompra() {
        if (boletos.isEmpty()) {
            throw new ReglaNegocioException("La compra debe tener al menos un boleto.");
        }
        if (pago == null || !pago.estaAprobado()) {
            throw new ReglaNegocioException("La compra solo se confirma cuando el pago es aprobado.");
        }
        estado = CONFIRMADA;
    }

    public void rechazarCompra() {
        estado = RECHAZADA;
    }

    public int getIdCompra() {
        return idCompra;
    }

    public void setIdCompra(int idCompra) {
        this.idCompra = idCompra;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public List<Boleto> getBoletos() {
        return Collections.unmodifiableList(boletos);
    }

    public Pago getPago() {
        return pago;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }
}
