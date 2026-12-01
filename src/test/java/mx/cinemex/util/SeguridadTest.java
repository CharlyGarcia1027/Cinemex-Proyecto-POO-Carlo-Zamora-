package mx.cinemex.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguridadTest {

    @Test
    void laContrasenaCorrectaSeVerifica() {
        String hash = Seguridad.encriptar("MiClave123");
        assertTrue(Seguridad.verificar("MiClave123", hash));
    }

    @Test
    void laContrasenaIncorrectaSeRechaza() {
        String hash = Seguridad.encriptar("MiClave123");
        assertFalse(Seguridad.verificar("miclave123", hash));
    }

    @Test
    void elHashNoGuardaLaContrasenaEnTextoPlano() {
        String hash = Seguridad.encriptar("MiClave123");
        assertFalse(hash.contains("MiClave123"));
    }

    @Test
    void dosHashesDeLaMismaContrasenaSonDistintosPorLaSal() {
        assertNotEquals(Seguridad.encriptar("MiClave123"), Seguridad.encriptar("MiClave123"));
    }

    @Test
    void unHashConFormatoRaroNoTumbaElProgramaSoloFalla() {
        assertFalse(Seguridad.verificar("x", "esto-no-es-un-hash"));
        assertFalse(Seguridad.verificar("x", null));
    }
}
