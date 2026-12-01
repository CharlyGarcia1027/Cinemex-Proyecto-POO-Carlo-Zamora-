package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import mx.cinemex.modelo.Boleto;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Compra;
import mx.cinemex.servicio.ServicioCompra;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;
import mx.cinemex.vista.TarjetaBoleto;

/** Historial de compras del cliente con sesión iniciada (RF14). */
public class MisComprasController {

    @FXML private Label lblMensaje;
    @FXML private TableView<Compra> tablaCompras;
    @FXML private TableColumn<Compra, String> colNumero;
    @FXML private TableColumn<Compra, String> colFecha;
    @FXML private TableColumn<Compra, String> colPelicula;
    @FXML private TableColumn<Compra, String> colBoletos;
    @FXML private TableColumn<Compra, String> colTotal;
    @FXML private TableColumn<Compra, String> colEstado;
    @FXML private FlowPane panelBoletos;

    private final ServicioCompra servicioCompra = new ServicioCompra();

    @FXML
    private void initialize() {
        colNumero.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdCompra())));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(Formato.fechaHora(c.getValue().getFecha())));
        colPelicula.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getBoletos().get(0).getFuncion().getPelicula().getNombre()));
        colBoletos.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getBoletos().size())));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getTotal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        tablaCompras.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> mostrarBoletos(actual));

        cargarCompras();
    }

    private void cargarCompras() {
        Cliente cliente = Sesion.getCliente();
        if (cliente == null) {
            Mensajes.mostrarError(lblMensaje, "Inicia sesión como cliente para ver tus compras.");
            return;
        }
        Tareas.ejecutar(
                () -> servicioCompra.cargarHistorial(cliente),
                compras -> {
                    tablaCompras.getItems().setAll(compras);
                    if (!compras.isEmpty()) {
                        tablaCompras.getSelectionModel().selectFirst();
                    }
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void mostrarBoletos(Compra compra) {
        panelBoletos.getChildren().clear();
        if (compra == null) {
            return;
        }
        for (Boleto boleto : compra.getBoletos()) {
            panelBoletos.getChildren().add(new TarjetaBoleto(boleto));
        }
    }
}
