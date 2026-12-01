package mx.cinemex.util;

import mx.cinemex.excepcion.ConfiguracionException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Lee las credenciales de config.properties (que no se sube a GitHub).
 * El archivo se busca en la carpeta desde donde se ejecuta la aplicacion.
 */
public final class Configuracion {

    private static final String ARCHIVO = "config.properties";
    private static Properties propiedades;

    private Configuracion() {
    }

    /** Devuelve la clave o lanza una excepcion si no existe o esta vacia. */
    public static String obtener(String clave) {
        String valor = obtenerOpcional(clave);
        if (valor == null) {
            throw new ConfiguracionException("Falta la clave '" + clave + "' en " + ARCHIVO + ".");
        }
        return valor;
    }

    /** Devuelve la clave, o null si no esta configurada. */
    public static String obtenerOpcional(String clave) {
        String valor = cargar().getProperty(clave);
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private static synchronized Properties cargar() {
        if (propiedades == null) {
            Properties leidas = new Properties();
            try (InputStream entrada = new FileInputStream(ARCHIVO)) {
                leidas.load(entrada);
            } catch (IOException e) {
                throw new ConfiguracionException("No se encontró el archivo " + ARCHIVO
                        + ". Copia config.properties.example como " + ARCHIVO + " y llena tus datos.", e);
            }
            propiedades = leidas;
        }
        return propiedades;
    }
}
