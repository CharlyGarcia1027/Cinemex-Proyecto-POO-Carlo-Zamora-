package mx.cinemex;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Punto de entrada de la aplicación JavaFX. */
public class App extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/vista/principal.fxml"));
        Scene escena = new Scene(cargador.load(), 1150, 760);
        escena.getStylesheets().add(App.class.getResource("/estilos/cinemex.css").toExternalForm());

        ventana.setTitle("Cinemex - Proyecto final de POO");
        ventana.setMinWidth(950);
        ventana.setMinHeight(620);
        ventana.setScene(escena);
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
