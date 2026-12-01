package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import mx.cinemex.modelo.Boleto;
import mx.cinemex.modelo.Compra;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Navegador;
import mx.cinemex.vista.TarjetaBoleto;

/** Muestra los boletos digitales de la compra recién confirmada (RF13). */
public class ConfirmacionController {

    @FXML private Label lblResumen;
    @FXML private FlowPane panelBoletos;

    public void cargar(Compra compra) {
        lblResumen.setText("Compra #" + compra.getIdCompra() + " · " + Formato.fechaHora(compra.getFecha())
                + " · Total pagado: " + Formato.moneda(compra.getTotal()));
        panelBoletos.getChildren().clear();
        for (Boleto boleto : compra.getBoletos()) {
            panelBoletos.getChildren().add(new TarjetaBoleto(boleto));
        }
    }

    @FXML
    private void verMisCompras() {
        Navegador.mostrar("mis_compras");
    }

    @FXML
    private void irCartelera() {
        Navegador.mostrar("cartelera");
    }
}
