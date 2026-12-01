package mx.cinemex.modelo;

import mx.cinemex.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompraTest {

    private Funcion funcion;
    private Asiento estandar;
    private Asiento vip;

    @BeforeEach
    void preparar() {
        Cine cine = new Cine(1, "Cinemex Prueba", "Calle 1", "Toluca");
        Sala sala = new Sala(1, "Sala 1", 2, "Tradicional");
        cine.agregarSala(sala);
        estandar = new Asiento(1, "A", 1, Asiento.TIPO_ESTANDAR);
        vip = new Asiento(2, "A", 2, Asiento.TIPO_VIP);
        sala.agregarAsiento(estandar);
        sala.agregarAsiento(vip);
        Pelicula pelicula = new Pelicula(1, 550, "Película de prueba", "Sinopsis", 120, "B", "Drama", null, true);
        funcion = new Funcion(1, pelicula, sala, LocalDateTime.now().plusDays(1), 80.0, true);
    }

    @Test
    void elTotalEsLaSumaDeLosBoletos() {
        Compra compra = new Compra();
        compra.agregarBoleto(new Boleto(funcion, estandar));   // 80
        compra.agregarBoleto(new Boleto(funcion, vip));        // 80 * 1.25 = 100
        assertEquals(180.0, compra.getTotal());
    }

    @Test
    void noSeConfirmaSinPagoAprobado() {
        Compra compra = new Compra();
        compra.agregarBoleto(new Boleto(funcion, estandar));
        compra.setPago(new Pago(compra.getTotal()));
        assertThrows(ReglaNegocioException.class, compra::confirmarCompra);
    }

    @Test
    void conPagoAprobadoSeConfirma() {
        Compra compra = new Compra();
        compra.agregarBoleto(new Boleto(funcion, estandar));
        Pago pago = new Pago(compra.getTotal());
        pago.procesarPago("4111111111111111");
        compra.setPago(pago);
        compra.confirmarCompra();
        assertEquals(Compra.CONFIRMADA, compra.getEstado());
    }

    @Test
    void unaCompraSinBoletosNoSePuedeConfirmar() {
        Compra compra = new Compra();
        compra.setPago(new Pago(0));
        assertThrows(ReglaNegocioException.class, compra::confirmarCompra);
    }
}
