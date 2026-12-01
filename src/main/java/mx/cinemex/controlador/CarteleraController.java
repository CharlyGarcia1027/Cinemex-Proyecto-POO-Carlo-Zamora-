package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.servicio.ServicioCartelera;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Tareas;
import mx.cinemex.vista.TarjetaPelicula;

import java.util.List;

/** Muestra las películas que están en la base de datos del cine (RF01 y RF02). */
public class CarteleraController {

    @FXML private TextField txtBusqueda;
    @FXML private FlowPane panelPeliculas;
    @FXML private Label lblMensaje;
    @FXML private ProgressIndicator indicador;

    private final ServicioCartelera servicioCartelera = new ServicioCartelera();

    @FXML
    private void initialize() {
        cargarPeliculas("");
    }

    @FXML
    private void buscar() {
        cargarPeliculas(txtBusqueda.getText());
    }

    @FXML
    private void verTodas() {
        txtBusqueda.clear();
        cargarPeliculas("");
    }

    private void cargarPeliculas(String texto) {
        indicador.setVisible(true);
        Mensajes.limpiar(lblMensaje);
        Tareas.ejecutar(
                () -> servicioCartelera.buscarPelicula(texto),
                peliculas -> mostrarPeliculas(peliculas, texto),
                error -> {
                    indicador.setVisible(false);
                    Mensajes.mostrarError(lblMensaje, error);
                });
    }

    private void mostrarPeliculas(List<Pelicula> peliculas, String texto) {
        indicador.setVisible(false);
        panelPeliculas.getChildren().clear();

        if (peliculas.isEmpty()) {
            lblMensaje.getStyleClass().remove("mensaje-error");
            lblMensaje.setText(texto.isBlank()
                    ? "Todavía no hay películas en la cartelera. El administrador debe importarlas desde TMDB."
                    : "No se encontraron películas con \"" + texto.trim() + "\".");
            return;
        }
        for (Pelicula pelicula : peliculas) {
            panelPeliculas.getChildren().add(new TarjetaPelicula(
                    pelicula.getNombre(), pelicula.getPosterPath(),
                    pelicula.getClasificacion() + " · " + Formato.duracion(pelicula.getDuracion()),
                    () -> abrirDetalle(pelicula)));
        }
    }

    private void abrirDetalle(Pelicula pelicula) {
        DetalleController detalle = Navegador.avanzar("detalle");
        detalle.cargar(pelicula.getTmdbId());
    }
}
