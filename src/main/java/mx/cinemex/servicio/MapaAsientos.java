package mx.cinemex.servicio;

import mx.cinemex.modelo.Asiento;

import java.util.List;
import java.util.Set;

/** Todos los asientos de la sala de una función y los ids de los que ya están vendidos. */
public record MapaAsientos(List<Asiento> asientos, Set<Integer> idsVendidos) {

    public boolean estaVendido(Asiento asiento) {
        return idsVendidos.contains(asiento.getIdAsiento());
    }
}
