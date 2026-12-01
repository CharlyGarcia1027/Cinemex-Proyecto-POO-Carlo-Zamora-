package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;

/** Pantalla "Acerca de" con la atribución que exige TMDB. */
public class AcercaDeController {

    private static final String ATRIBUCION =
            "This product uses the TMDB API but is not endorsed or certified by TMDB.";
    private static final String RUTA_LOGO = "/imagenes/tmdb_logo.png";

    @FXML private ImageView imgLogoTmdb;
    @FXML private Label lblAtribucion;

    @FXML
    private void initialize() {
        lblAtribucion.setText(ATRIBUCION);

        // El logo oficial se descarga de themoviedb.org y se coloca en resources/imagenes
        try (InputStream logo = getClass().getResourceAsStream(RUTA_LOGO)) {
            if (logo != null) {
                imgLogoTmdb.setImage(new Image(logo));
            }
        } catch (java.io.IOException e) {
            // Sin logo la pantalla solo muestra el texto de atribución
        }
    }
}
