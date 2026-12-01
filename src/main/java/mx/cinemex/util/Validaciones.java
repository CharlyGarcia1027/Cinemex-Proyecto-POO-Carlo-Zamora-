package mx.cinemex.util;

import mx.cinemex.excepcion.ReglaNegocioException;

import java.util.regex.Pattern;

/** Validaciones de captura que se repiten en varias pantallas y clases. */
public final class Validaciones {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    public static final int LONGITUD_MINIMA_CONTRASENA = 8;

    private Validaciones() {
    }

    /** Quita espacios y verifica que el texto no quede vacío. Devuelve el texto limpio. */
    public static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String correoValido(String correo) {
        String limpio = textoObligatorio(correo, "correo");
        if (!CORREO.matcher(limpio).matches()) {
            throw new ReglaNegocioException("El correo no tiene un formato válido.");
        }
        return limpio.toLowerCase();
    }

    public static void contrasenaValida(String contrasena) {
        if (contrasena == null || contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new ReglaNegocioException("La contraseña debe tener al menos "
                    + LONGITUD_MINIMA_CONTRASENA + " caracteres.");
        }
    }

    public static int enteroNoNegativo(String texto, String campo) {
        int numero;
        try {
            numero = Integer.parseInt(textoObligatorio(texto, campo));
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El campo " + campo + " debe ser un número entero.");
        }
        if (numero < 0) {
            throw new ReglaNegocioException("El campo " + campo + " no puede ser negativo.");
        }
        return numero;
    }

    public static double decimalPositivo(String texto, String campo) {
        double numero;
        try {
            numero = Double.parseDouble(textoObligatorio(texto, campo).replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El campo " + campo + " debe ser un número.");
        }
        if (numero <= 0) {
            throw new ReglaNegocioException("El campo " + campo + " debe ser mayor a cero.");
        }
        return numero;
    }
}
