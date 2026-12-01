package mx.cinemex.util;

import mx.cinemex.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidacionesTest {

    @Test
    void textoObligatorioQuitaEspacios() {
        assertEquals("Hola", Validaciones.textoObligatorio("  Hola ", "saludo"));
    }

    @Test
    void textoVacioSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.textoObligatorio("   ", "nombre"));
    }

    @Test
    void correoValidoSePasaAMinusculas() {
        assertEquals("ana@correo.com", Validaciones.correoValido("Ana@Correo.com"));
    }

    @Test
    void correoSinArrobaSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.correoValido("ana.correo.com"));
    }

    @Test
    void contrasenaCortaSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.contrasenaValida("corta"));
    }

    @Test
    void decimalAceptaComaComoSeparador() {
        assertEquals(85.5, Validaciones.decimalPositivo("85,5", "precio"));
    }

    @Test
    void precioEnCeroSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.decimalPositivo("0", "precio"));
    }
}
