package mx.cinemex.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Proyección de una película en una sala, en una fecha y hora (RN01). */
public class Funcion {

    // Los asientos VIP cuestan 25% más que el precio base de la función
    public static final double RECARGO_VIP = 1.25;

    private int idFuncion;
    private Pelicula pelicula;
    private Sala sala;
    private LocalDateTime fechaHora;
    private double precio;
    private boolean disponible;

    public Funcion(int idFuncion, Pelicula pelicula, Sala sala, LocalDateTime fechaHora,
                   double precio, boolean disponible) {
        this.idFuncion = idFuncion;
        this.pelicula = pelicula;
        this.sala = sala;
        this.fechaHora = fechaHora;
        this.precio = precio;
        this.disponible = disponible;
    }

    /** Asientos de la sala que todavía no se han vendido para esta función. */
    public List<Asiento> consultarAsientosDisponibles(Set<Integer> idsAsientosVendidos) {
        List<Asiento> libres = new ArrayList<>();
        for (Asiento asiento : sala.consultarAsientos()) {
            if (!idsAsientosVendidos.contains(asiento.getIdAsiento())) {
                libres.add(asiento);
            }
        }
        return libres;
    }

    /** RN06 y RNF06: solo se vende si está habilitada, no ha empezado y la película sigue activa. */
    public boolean verificarDisponibilidad() {
        return disponible && pelicula.isDisponible() && fechaHora.isAfter(LocalDateTime.now());
    }

    public double calcularPrecio(Asiento asiento) {
        double total = asiento.esVip() ? precio * RECARGO_VIP : precio;
        return Math.round(total * 100.0) / 100.0;
    }

    public int getIdFuncion() {
        return idFuncion;
    }

    public void setIdFuncion(int idFuncion) {
        this.idFuncion = idFuncion;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public double getPrecio() {
        return precio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void modificarDatos(Pelicula pelicula, Sala sala, LocalDateTime fechaHora,
                               double precio, boolean disponible) {
        this.pelicula = pelicula;
        this.sala = sala;
        this.fechaHora = fechaHora;
        this.precio = precio;
        this.disponible = disponible;
    }
}
