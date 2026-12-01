package mx.cinemex.util;

import javafx.scene.control.Label;
import mx.cinemex.excepcion.ConfiguracionException;
import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.excepcion.TmdbException;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Convierte excepciones en mensajes para el usuario y los pinta en las etiquetas de las vistas. */
public final class Mensajes {

    private static final Logger LOG = Logger.getLogger(Mensajes.class.getName());
    private static final String ESTILO_ERROR = "mensaje-error";
    private static final String ESTILO_EXITO = "mensaje-exito";

    private Mensajes() {
    }

    public static String paraUsuario(Throwable error) {
        if (error instanceof TmdbException || error instanceof ReglaNegocioException
                || error instanceof ConfiguracionException) {
            return error.getMessage();
        }
        if (error instanceof DatosException) {
            LOG.log(Level.FINE, "Error de base de datos", error);
            return error.getMessage() + " Verifica que MySQL esté en ejecución y que config.properties sea correcto.";
        }
        // Esto sí no se esperaba: se deja en el log para poder revisarlo
        LOG.log(Level.SEVERE, "Error inesperado", error);
        return "Ocurrió un error inesperado. Intenta de nuevo.";
    }

    public static void mostrarError(Label etiqueta, Throwable error) {
        mostrarError(etiqueta, paraUsuario(error));
    }

    public static void mostrarError(Label etiqueta, String texto) {
        aplicar(etiqueta, texto, ESTILO_ERROR);
    }

    public static void mostrarExito(Label etiqueta, String texto) {
        aplicar(etiqueta, texto, ESTILO_EXITO);
    }

    public static void limpiar(Label etiqueta) {
        etiqueta.setText("");
    }

    private static void aplicar(Label etiqueta, String texto, String estilo) {
        etiqueta.getStyleClass().removeAll(ESTILO_ERROR, ESTILO_EXITO);
        etiqueta.getStyleClass().add(estilo);
        etiqueta.setText(texto);
    }
}
