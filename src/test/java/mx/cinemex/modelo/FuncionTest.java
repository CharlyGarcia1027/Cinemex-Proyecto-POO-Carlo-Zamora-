package mx.cinemex.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuncionTest {

    private Sala sala;
    private Pelicula pelicula;

    @BeforeEach
    void preparar() {
        sala = new Sala(1, "Sala 1", 3, "Tradicional");
        sala.agregarAsiento(new Asiento(1, "A", 1, Asiento.TIPO_ESTANDAR));
        sala.agregarAsiento(new Asiento(2, "A", 2, Asiento.TIPO_ESTANDAR));
        sala.agregarAsiento(new Asiento(3, "A", 3, Asiento.TIPO_VIP));
        pelicula = new Pelicula(1, 550, "Película de prueba", "Sinopsis", 120, "B", "Drama", null, true);
    }

    @Test
    void losAsientosVendidosNoAparecenComoDisponibles() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusDays(1), 70, true);
        List<Asiento> libres = funcion.consultarAsientosDisponibles(Set.of(1, 3));
        assertEquals(1, libres.size());
        assertEquals(2, libres.get(0).getIdAsiento());
    }

    @Test
    void unaFuncionFuturaYHabilitadaEstaDisponible() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusHours(3), 70, true);
        assertTrue(funcion.verificarDisponibilidad());
    }

    @Test
    void unaFuncionPasadaNoEstaDisponible() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().minusHours(1), 70, true);
        assertFalse(funcion.verificarDisponibilidad());
    }

    @Test
    void unaFuncionDeshabilitadaNoEstaDisponible() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusHours(3), 70, false);
        assertFalse(funcion.verificarDisponibilidad());
    }

    @Test
    void siLaPeliculaSeDesactivaLaFuncionDejaDeVenderse() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusHours(3), 70, true);
        pelicula.cambiarDisponibilidad(false);
        assertFalse(funcion.verificarDisponibilidad());
    }

    @Test
    void elAsientoVipCuestaMas() {
        Funcion funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusDays(1), 80, true);
        assertEquals(80.0, funcion.calcularPrecio(sala.consultarAsientos().get(0)));
        assertEquals(100.0, funcion.calcularPrecio(sala.consultarAsientos().get(2)));
    }
}
