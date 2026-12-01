package mx.cinemex.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Un establecimiento donde se pueden ver películas. Contiene sus salas (composición). */
public class Cine {

    private int idCine;
    private String nombre;
    private String direccion;
    private String ciudad;
    private final ArrayList<Sala> salas = new ArrayList<>();

    public Cine(int idCine, String nombre, String direccion, String ciudad) {
        this.idCine = idCine;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
    }

    public void agregarSala(Sala sala) {
        salas.add(sala);
        sala.setCine(this);
    }

    public List<Sala> consultarSalas() {
        return Collections.unmodifiableList(salas);
    }

    public int getIdCine() {
        return idCine;
    }

    public void setIdCine(int idCine) {
        this.idCine = idCine;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void modificarDatos(String nombre, String direccion, String ciudad) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Cine c && idCine != 0 && idCine == c.idCine;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idCine);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
