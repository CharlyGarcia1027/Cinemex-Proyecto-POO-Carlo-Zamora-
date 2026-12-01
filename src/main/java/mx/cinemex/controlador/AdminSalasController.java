package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Sala;
import mx.cinemex.servicio.ServicioAdministracion;
import mx.cinemex.util.Alertas;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;
import mx.cinemex.util.Validaciones;

/** CRUD de salas de un cine. Al crear una sala se generan sus asientos automáticamente. */
public class AdminSalasController {

    @FXML private ComboBox<Cine> cmbCine;
    @FXML private TableView<Sala> tabla;
    @FXML private TableColumn<Sala, String> colNombre;
    @FXML private TableColumn<Sala, String> colTipo;
    @FXML private TableColumn<Sala, String> colCapacidad;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Spinner<Integer> spnFilas;
    @FXML private Spinner<Integer> spnPorFila;
    @FXML private Label lblAyuda;
    @FXML private Label lblMensaje;
    @FXML private Button btnEliminar;

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Administrador administrador = Sesion.getAdministrador();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoSala()));
        colCapacidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCapacidad())));

        cmbTipo.getItems().addAll("Tradicional", "VIP", "3D", "IMAX");
        cmbTipo.setValue("Tradicional");
        spnFilas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 26, 5));
        spnPorFila.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 8));

        cmbCine.valueProperty().addListener((observable, anterior, actual) -> cargarSalas(actual));
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> mostrarSala(actual));

        Tareas.ejecutar(
                () -> administrador.administrarCines(servicio),
                cines -> {
                    cmbCine.getItems().setAll(cines);
                    if (!cines.isEmpty()) {
                        cmbCine.getSelectionModel().selectFirst();
                    }
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void cargarSalas(Cine cine) {
        tabla.getItems().clear();
        if (cine == null) {
            return;
        }
        Tareas.ejecutar(
                () -> administrador.administrarSalas(servicio, cine),
                salas -> tabla.getItems().setAll(salas),
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void mostrarSala(Sala sala) {
        btnEliminar.setDisable(sala == null);
        boolean existente = sala != null;
        // Filas y asientos solo se eligen al crear la sala
        spnFilas.setDisable(existente);
        spnPorFila.setDisable(existente);
        if (existente) {
            txtNombre.setText(sala.getNombre());
            cmbTipo.setValue(sala.getTipoSala());
            Mensajes.limpiar(lblMensaje);
        }
    }

    @FXML
    private void nueva() {
        tabla.getSelectionModel().clearSelection();
        txtNombre.clear();
        cmbTipo.setValue("Tradicional");
        Mensajes.limpiar(lblMensaje);
    }

    @FXML
    private void guardar() {
        Cine cine = cmbCine.getValue();
        if (cine == null) {
            Mensajes.mostrarError(lblMensaje, "Primero selecciona un cine.");
            return;
        }

        String nombre;
        try {
            nombre = Validaciones.textoObligatorio(txtNombre.getText(), "nombre");
        } catch (RuntimeException e) {
            Mensajes.mostrarError(lblMensaje, e);
            return;
        }
        String tipo = cmbTipo.getValue();
        Sala existente = tabla.getSelectionModel().getSelectedItem();

        if (existente == null) {
            int filas = spnFilas.getValue();
            int porFila = spnPorFila.getValue();
            Tareas.ejecutar(
                    () -> servicio.crearSala(cine, nombre, tipo, filas, porFila),
                    sala -> {
                        Mensajes.mostrarExito(lblMensaje, "Sala creada con " + sala.getCapacidad() + " asientos.");
                        cargarSalas(cine);
                    },
                    error -> Mensajes.mostrarError(lblMensaje, error));
        } else {
            existente.modificarDatos(nombre, tipo);
            Tareas.ejecutarSinResultado(
                    () -> servicio.actualizarSala(existente),
                    () -> {
                        Mensajes.mostrarExito(lblMensaje, "Sala actualizada.");
                        cargarSalas(cine);
                    },
                    error -> {
                        Mensajes.mostrarError(lblMensaje, error);
                        cargarSalas(cine);
                    });
        }
    }

    @FXML
    private void eliminar() {
        Sala sala = tabla.getSelectionModel().getSelectedItem();
        Cine cine = cmbCine.getValue();
        if (!Alertas.confirmar("Eliminar sala", "Se eliminará \"" + sala.getNombre() + "\" y todos sus asientos. ¿Continuar?")) {
            return;
        }
        Tareas.ejecutarSinResultado(
                () -> servicio.eliminarSala(sala),
                () -> {
                    nueva();
                    Mensajes.mostrarExito(lblMensaje, "Sala eliminada.");
                    cargarSalas(cine);
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }
}
