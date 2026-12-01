package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Compra;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.servicio.MapaAsientos;
import mx.cinemex.servicio.ServicioCompra;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Mapa de asientos de una función: el cliente elige sus lugares y pasa al pago (RF07, RF10, RF11). */
public class AsientosController {

    @FXML private Label lblPelicula;
    @FXML private Label lblFuncion;
    @FXML private Label lblMensaje;
    @FXML private Label lblSeleccion;
    @FXML private Label lblTotal;
    @FXML private Button btnComprar;
    @FXML private ProgressIndicator indicador;
    @FXML private VBox contenedorMapa;

    private final ServicioCompra servicioCompra = new ServicioCompra();
    private final List<Asiento> seleccionados = new ArrayList<>();
    private Funcion funcion;

    public void cargar(Funcion funcion) {
        this.funcion = funcion;
        lblPelicula.setText(funcion.getPelicula().getNombre());
        lblFuncion.setText(funcion.getSala().getCine().getNombre() + " · " + funcion.getSala().getNombre()
                + " (" + funcion.getSala().getTipoSala() + ") · " + Formato.fechaHora(funcion.getFechaHora()));

        indicador.setVisible(true);
        seleccionados.clear();
        actualizarResumen();
        Tareas.ejecutar(
                () -> servicioCompra.consultarMapaAsientos(funcion),
                this::dibujarMapa,
                error -> {
                    indicador.setVisible(false);
                    Mensajes.mostrarError(lblMensaje, error);
                });
    }

    private void dibujarMapa(MapaAsientos mapa) {
        indicador.setVisible(false);
        contenedorMapa.getChildren().clear();

        Label pantalla = new Label("PANTALLA");
        pantalla.getStyleClass().add("pantalla-cine");
        pantalla.setPrefSize(420, 26);

        // Los asientos vienen ordenados por fila y número, así que se agrupan por fila en ese orden
        Map<String, List<Asiento>> filas = new LinkedHashMap<>();
        for (Asiento asiento : mapa.asientos()) {
            filas.computeIfAbsent(asiento.getFila(), fila -> new ArrayList<>()).add(asiento);
        }

        GridPane rejilla = new GridPane();
        rejilla.setHgap(6);
        rejilla.setVgap(6);
        rejilla.setAlignment(Pos.CENTER);

        int numeroFila = 0;
        for (Map.Entry<String, List<Asiento>> fila : filas.entrySet()) {
            rejilla.add(new Label(fila.getKey()), 0, numeroFila);
            int columna = 1;
            for (Asiento asiento : fila.getValue()) {
                rejilla.add(crearBoton(asiento, mapa.estaVendido(asiento)), columna++, numeroFila);
            }
            numeroFila++;
        }
        contenedorMapa.getChildren().addAll(pantalla, rejilla);
    }

    private ToggleButton crearBoton(Asiento asiento, boolean vendido) {
        ToggleButton boton = new ToggleButton(String.valueOf(asiento.getNumero()));
        boton.getStyleClass().add("asiento");
        String estiloBase = asiento.esVip() ? "asiento-vip" : "asiento-libre";

        if (vendido) {
            boton.getStyleClass().add("asiento-vendido");
            boton.setDisable(true);
            return boton;
        }

        boton.getStyleClass().add(estiloBase);
        boton.selectedProperty().addListener((observable, antes, ahora) -> {
            if (ahora) {
                seleccionados.add(asiento);
                boton.getStyleClass().add("asiento-seleccionado");
            } else {
                seleccionados.remove(asiento);
                boton.getStyleClass().remove("asiento-seleccionado");
            }
            actualizarResumen();
        });
        return boton;
    }

    private void actualizarResumen() {
        if (seleccionados.isEmpty()) {
            lblSeleccion.setText("Asientos: ninguno");
            lblTotal.setText("Total: " + Formato.moneda(0));
            btnComprar.setDisable(true);
            return;
        }
        double total = 0;
        for (Asiento asiento : seleccionados) {
            total += funcion.calcularPrecio(asiento);
        }
        lblSeleccion.setText("Asientos: " + seleccionados.stream()
                .map(Asiento::getEtiqueta).collect(Collectors.joining(", ")));
        lblTotal.setText("Total: " + Formato.moneda(total));
        btnComprar.setDisable(false);
    }

    @FXML
    private void comprar() {
        Mensajes.limpiar(lblMensaje);

        // Para comprar hay que tener cuenta (RN03). Si es visitante se le abre el inicio de sesión.
        if (!Sesion.haySesion() && !Navegador.mostrarLogin()) {
            return;
        }
        if (!Sesion.esCliente()) {
            Mensajes.mostrarError(lblMensaje, "Los administradores no pueden comprar boletos. "
                    + "Inicia sesión con una cuenta de cliente.");
            return;
        }

        Cliente cliente = Sesion.getCliente();
        List<Asiento> elegidos = new ArrayList<>(seleccionados);
        btnComprar.setDisable(true);

        Tareas.ejecutar(
                () -> cliente.realizarCompra(servicioCompra, funcion, elegidos),
                this::abrirPago,
                error -> {
                    Mensajes.mostrarError(lblMensaje, error);
                    cargar(funcion);        // se refresca el mapa por si cambiaron los asientos
                });
    }

    private void abrirPago(Compra compra) {
        PagoController pago = Navegador.abrirDialogo("pago", "Pago de boletos",
                (PagoController controlador) -> controlador.configurar(compra, servicioCompra, Sesion.getCliente()));

        if (pago.fueAprobado()) {
            ConfirmacionController confirmacion = Navegador.mostrar("confirmacion");
            confirmacion.cargar(compra);
        } else {
            cargar(funcion);    // el usuario canceló o el pago falló: se vuelve a leer el mapa
        }
    }

    @FXML
    private void volver() {
        Navegador.volver();
    }
}
