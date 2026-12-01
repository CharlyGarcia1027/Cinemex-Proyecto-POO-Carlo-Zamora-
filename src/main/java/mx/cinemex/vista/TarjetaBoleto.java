package mx.cinemex.vista;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import mx.cinemex.modelo.Boleto;
import mx.cinemex.util.Formato;

/** Boleto digital: muestra los datos de la función, el asiento y el código. */
public class TarjetaBoleto extends VBox {

    public TarjetaBoleto(Boleto boleto) {
        getStyleClass().add("boleto");
        setSpacing(3);
        setPrefWidth(300);

        Label pelicula = new Label(boleto.getFuncion().getPelicula().getNombre());
        pelicula.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        pelicula.setWrapText(true);

        Label cine = new Label(boleto.getFuncion().getSala().getCine().getNombre()
                + " · " + boleto.getFuncion().getSala().getNombre());
        Label fecha = new Label(Formato.fechaHora(boleto.getFuncion().getFechaHora()));
        Label asiento = new Label("Asiento " + boleto.getAsiento().mostrarInformacion()
                + "  ·  " + Formato.moneda(boleto.getPrecio()));

        Label codigo = new Label(boleto.getCodigo());
        codigo.getStyleClass().add("boleto-codigo");

        getChildren().addAll(pelicula, cine, fecha, asiento, codigo);
    }
}
