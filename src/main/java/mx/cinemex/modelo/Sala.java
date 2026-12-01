package mx.cinemex.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Sala de un cine. Contiene sus asientos (composición). */
public class Sala {

    private int idSala;
    private String nombre;
    private int capacidad;
    private String tipoSala;
    private Cine cine;      // a qué cine pertenece (se asigna con Cine.agregarSala)
    private final ArrayList<Asiento> asientos = new ArrayList<>();

    public Sala(int idSala, String nombre, int capacidad, String tipoSala) {
        this.idSala = idSala;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.tipoSala = tipoSala;
    }

    public void agregarAsiento(Asiento asiento) {
        asientos.add(asiento);
    }

    public List<Asiento> consultarAsientos() {
        return Collections.unmodifiableList(asientos);
    }

    public int getIdSala() {
        return idSala;
    }

    public void setIdSala(int idSala) {
        this.idSala = idSala;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String getTipoSala() {
        return tipoSala;
    }

    public void modificarDatos(String nombre, String tipoSala) {
        this.nombre = nombre;
        this.tipoSala = tipoSala;
    }

    public Cine getCine() {
        return cine;
    }

    public void setCine(Cine cine) {
        this.cine = cine;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Sala s && idSala != 0 && idSala == s.idSala;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idSala);
    }

    @Override
    public String toString() {
        return nombre + " (" + tipoSala + ")";
    }
}
