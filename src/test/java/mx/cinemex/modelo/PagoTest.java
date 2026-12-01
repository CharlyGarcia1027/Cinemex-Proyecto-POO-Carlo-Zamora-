package mx.cinemex.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagoTest {

    @Test
    void tarjetaValidaSeAprueba() {
        Pago pago = new Pago(150);
        assertTrue(pago.procesarPago("4111 1111 1111 1111"));
        assertEquals(Pago.APROBADO, pago.consultarEstado());
    }

    @Test
    void tarjetaQueNoPasaLuhnSeRechaza() {
        Pago pago = new Pago(150);
        assertFalse(pago.procesarPago("1234 5678 9012 3456"));
        assertEquals(Pago.RECHAZADO, pago.consultarEstado());
    }

    @Test
    void tarjetaTerminadaEn0002SeRechazaAunqueSeaValida() {
        assertFalse(new Pago(150).procesarPago("4000000000000002"));
    }

    @Test
    void tarjetaCortaOVaciaSeRechaza() {
        assertFalse(new Pago(150).procesarPago("4111"));
        assertFalse(new Pago(150).procesarPago(null));
    }

    @Test
    void pagoNuevoEmpiezaPendiente() {
        assertEquals(Pago.PENDIENTE, new Pago(100).consultarEstado());
    }
}
