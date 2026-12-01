package mx.cinemex.vista;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import mx.cinemex.tmdb.TmdbCliente;

/** Tarjeta con el póster y el título de una película. Al hacer clic ejecuta la acción recibida. */
public class TarjetaPelicula extends VBox {

    private static final double ANCHO_POSTER = 150;
    private static final double ALTO_POSTER = 225;

    public TarjetaPelicula(String titulo, String posterPath, String subtitulo, Runnable alSeleccionar) {
        getStyleClass().add("tarjeta-pelicula");
        setAlignment(Pos.TOP_CENTER);
        setSpacing(6);
        setPrefWidth(ANCHO_POSTER + 16);
        setMaxWidth(ANCHO_POSTER + 16);
        setCursor(Cursor.HAND);

        Label etiquetaTitulo = new Label(titulo);
        etiquetaTitulo.getStyleClass().add("titulo-tarjeta");
        etiquetaTitulo.setWrapText(true);
        etiquetaTitulo.setMaxWidth(ANCHO_POSTER);
        etiquetaTitulo.setAlignment(Pos.CENTER);

        Label etiquetaSubtitulo = new Label(subtitulo);
        etiquetaSubtitulo.getStyleClass().add("subtitulo");

        getChildren().addAll(crearPoster(posterPath), etiquetaTitulo, etiquetaSubtitulo);
        setOnMouseClicked(evento -> alSeleccionar.run());
    }

    /**
     * Si la película no tiene póster, o la imagen no carga (por ejemplo sin internet),
     * se queda visible el texto "Sin póster" que está detrás de la imagen.
     */
    private StackPane crearPoster(String posterPath) {
        StackPane contenedor = new StackPane(new Label("Sin póster"));
        contenedor.getStyleClass().add("poster-vacio");
        contenedor.setMinSize(ANCHO_POSTER, ALTO_POSTER);
        contenedor.setPrefSize(ANCHO_POSTER, ALTO_POSTER);
        contenedor.setMaxSize(ANCHO_POSTER, ALTO_POSTER);

        if (posterPath != null && !posterPath.isBlank()) {
            // El último parámetro (true) hace que la imagen cargue en segundo plano
            Image imagen = new Image(TmdbCliente.URL_IMAGEN + posterPath, ANCHO_POSTER, ALTO_POSTER, true, true, true);
            ImageView vista = new ImageView(imagen);
            vista.setFitWidth(ANCHO_POSTER);
            vista.setFitHeight(ALTO_POSTER);
            contenedor.getChildren().add(vista);
        }
        return contenedor;
    }
}
