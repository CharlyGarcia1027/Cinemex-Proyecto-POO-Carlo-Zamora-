package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Compra;
import mx.cinemex.servicio.ServicioCompra;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Tareas;
import mx.cinemex.util.Validaciones;

/** Ventana de pago simulado. Quien la abre revisa fueAprobado() cuando se cierra. */
public class PagoController {

    @FXML private Label lblResumen;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;
    @FXML private TextField txtTitular;
    @FXML private TextField txtTarjeta;
    @FXML private Button btnPagar;
    @FXML private Button btnCancelar;
    @FXML private ProgressIndicator indicador;

    private Compra compra;
    private ServicioCompra servicioCompra;
    private Cliente cliente;
    private boolean aprobado;

    public void configurar(Compra compra, ServicioCompra servicioCompra, Cliente cliente) {
        this.compra = compra;
        this.servicioCompra = servicioCompra;
        this.cliente = cliente;

        int boletos = compra.getBoletos().size();
        lblResumen.setText(boletos + (boletos == 1 ? " boleto" : " boletos") + " para "
                + compra.getBoletos().get(0).getFuncion().getPelicula().getNombre());
        lblTotal.setText("Total a pagar: " + Formato.moneda(compra.getTotal()));
    }

    public boolean fueAprobado() {
        return aprobado;
    }

    @FXML
    private void pagar() {
        String tarjeta;
        try {
            Validaciones.textoObligatorio(txtTitular.getText(), "titular");
            tarjeta = Validaciones.textoObligatorio(txtTarjeta.getText(), "número de tarjeta");
        } catch (RuntimeException e) {
            Mensajes.mostrarError(lblMensaje, e);
            return;
        }

        bloquear(true);
        Mensajes.limpiar(lblMensaje);
        Tareas.ejecutar(
                () -> servicioCompra.procesarCompra(compra, cliente, tarjeta),
                resultado -> {
                    bloquear(false);
                    if (Compra.CONFIRMADA.equals(resultado.getEstado())) {
                        aprobado = true;
                        cerrar();
                    } else {
                        Mensajes.mostrarError(lblMensaje, "El pago fue rechazado. La compra no se realizó; "
                                + "revisa los datos o prueba con otra tarjeta.");
                    }
                },
                error -> {
                    bloquear(false);
                    Mensajes.mostrarError(lblMensaje, error);
                });
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void bloquear(boolean bloqueado) {
        indicador.setVisible(bloqueado);
        btnPagar.setDisable(bloqueado);
        btnCancelar.setDisable(bloqueado);
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
