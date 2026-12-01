package mx.cinemex.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/**
 * Cambia la vista que se muestra en el centro de la ventana principal.
 * Hay dos formas de navegar:
 *  - mostrar(): para las secciones del menú (borra el historial).
 *  - avanzar(): para pantallas que se abren desde otra; guarda la anterior para que volver()
 *    la regrese tal como estaba (con su búsqueda, su página, etc.).
 */
public final class Navegador {

    private static BorderPane raiz;
    private static final Deque<Node> historial = new ArrayDeque<>();

    private Navegador() {
    }

    public static void inicializar(BorderPane contenedor) {
        raiz = contenedor;
    }

    /** Carga una vista y regresa su controlador para poder pasarle datos. */
    public static <T> T mostrar(String vista) {
        historial.clear();
        return cargar(vista);
    }

    public static <T> T avanzar(String vista) {
        if (raiz.getCenter() != null) {
            historial.push(raiz.getCenter());
        }
        return cargar(vista);
    }

    public static void volver() {
        if (historial.isEmpty()) {
            mostrar("cartelera");
        } else {
            raiz.setCenter(historial.pop());
        }
    }

    /**
     * Abre una vista en una ventana modal y espera a que se cierre.
     * Antes de mostrarla se llama a "configurar" con su controlador, y al final se
     * regresa el mismo controlador por si hay que leer algún resultado.
     */
    public static <T> T abrirDialogo(String vista, String titulo, Consumer<T> configurar) {
        FXMLLoader cargador = crearCargador(vista);
        try {
            Parent contenido = cargador.load();
            T controlador = cargador.getController();
            if (configurar != null) {
                configurar.accept(controlador);
            }
            Stage ventana = new Stage();
            ventana.initOwner(raiz.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(titulo);
            Scene escena = new Scene(contenido);
            escena.getStylesheets().addAll(raiz.getScene().getStylesheets());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();
            return controlador;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo abrir la ventana " + vista, e);
        }
    }

    /** Muestra la ventana de inicio de sesión y dice si al final hay alguien con sesión. */
    public static boolean mostrarLogin() {
        abrirDialogo("login", "Mi cuenta", null);
        return Sesion.haySesion();
    }

    private static <T> T cargar(String vista) {
        FXMLLoader cargador = crearCargador(vista);
        try {
            Parent contenido = cargador.load();
            raiz.setCenter(contenido);
            return cargador.getController();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + vista, e);
        }
    }

    private static FXMLLoader crearCargador(String vista) {
        return new FXMLLoader(Navegador.class.getResource("/vista/" + vista + ".fxml"));
    }
}
