package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.servicio.ServicioCartelera;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Tareas;

/** El usuario elige un cine y ve las funciones disponibles de la película (RF04 a RF06). */
public class FuncionesController {

    @FXML private Label lblPelicula;
    @FXML private Label lblMensaje;
    @FXML private ComboBox<Cine> cmbCine;
    @FXML private ProgressIndicator indicador;
    @FXML private TableView<Funcion> tablaFunciones;
    @FXML private TableColumn<Funcion, String> colFecha;
    @FXML private TableColumn<Funcion, String> colHora;
    @FXML private TableColumn<Funcion, String> colSala;
    @FXML private TableColumn<Funcion, String> colTipo;
    @FXML private TableColumn<Funcion, String> colPrecio;
    @FXML private Button btnAsientos;

    private final ServicioCartelera servicioCartelera = new ServicioCartelera();
    private Pelicula pelicula;

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(Formato.fecha(c.getValue().getFechaHora())));
        colHora.setCellValueFactory(c -> new SimpleStringProperty(Formato.hora(c.getValue().getFechaHora())));
        colSala.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSala().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSala().getTipoSala()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getPrecio())));

        tablaFunciones.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> btnAsientos.setDisable(actual == null));
        cmbCine.valueProperty().addListener((observable, anterior, actual) -> {
            if (actual != null) {
                cargarFunciones(actual);
            }
        });
    }

    public void cargar(Pelicula pelicula) {
        this.pelicula = pelicula;
        lblPelicula.setText("Funciones de " + pelicula.getNombre());

        Tareas.ejecutar(
                servicioCartelera::listarCines,
                cines -> {
                    cmbCine.getItems().setAll(cines);
                    if (cines.isEmpty()) {
                        Mensajes.mostrarError(lblMensaje, "No hay cines registrados.");
                    }
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void cargarFunciones(Cine cine) {
        indicador.setVisible(true);
        Mensajes.limpiar(lblMensaje);
        tablaFunciones.getItems().clear();
        Tareas.ejecutar(
                () -> servicioCartelera.consultarFunciones(pelicula, cine),
                funciones -> {
                    indicador.setVisible(false);
                    tablaFunciones.getItems().setAll(funciones);
                    if (funciones.isEmpty()) {
                        lblMensaje.getStyleClass().remove("mensaje-error");
                        lblMensaje.setText("No hay funciones disponibles en este cine. Prueba con otro.");
                    }
                },
                error -> {
                    indicador.setVisible(false);
                    Mensajes.mostrarError(lblMensaje, error);
                });
    }

    @FXML
    private void seleccionarAsientos() {
        Funcion funcion = tablaFunciones.getSelectionModel().getSelectedItem();
        if (funcion == null) {
            return;
        }
        AsientosController controlador = Navegador.avanzar("asientos");
        controlador.cargar(funcion);
    }

    @FXML
    private void volver() {
        Navegador.volver();
    }
}
