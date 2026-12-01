package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Cine;
import mx.cinemex.servicio.ServicioAdministracion;
import mx.cinemex.util.Alertas;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;
import mx.cinemex.util.Validaciones;

/** CRUD de cines: tabla a la izquierda y formulario a la derecha. */
public class AdminCinesController {

    @FXML private TableView<Cine> tabla;
    @FXML private TableColumn<Cine, String> colNombre;
    @FXML private TableColumn<Cine, String> colDireccion;
    @FXML private TableColumn<Cine, String> colCiudad;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtCiudad;
    @FXML private Label lblMensaje;
    @FXML private Button btnEliminar;

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Administrador administrador = Sesion.getAdministrador();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDireccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccion()));
        colCiudad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCiudad()));

        tabla.getSelectionModel().selectedItemProperty().addListener((observable, anterior, actual) -> {
            btnEliminar.setDisable(actual == null);
            if (actual != null) {
                txtNombre.setText(actual.getNombre());
                txtDireccion.setText(actual.getDireccion());
                txtCiudad.setText(actual.getCiudad());
                Mensajes.limpiar(lblMensaje);
            }
        });
        cargarCines();
    }

    private void cargarCines() {
        Tareas.ejecutar(
                () -> administrador.administrarCines(servicio),
                cines -> tabla.getItems().setAll(cines),
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    @FXML
    private void nuevo() {
        tabla.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDireccion.clear();
        txtCiudad.clear();
        Mensajes.limpiar(lblMensaje);
    }

    /** Si hay un cine seleccionado se actualiza; si no, se crea uno nuevo. */
    @FXML
    private void guardar() {
        Cine cine;
        try {
            String nombre = Validaciones.textoObligatorio(txtNombre.getText(), "nombre");
            String direccion = Validaciones.textoObligatorio(txtDireccion.getText(), "dirección");
            String ciudad = Validaciones.textoObligatorio(txtCiudad.getText(), "ciudad");

            cine = tabla.getSelectionModel().getSelectedItem();
            if (cine == null) {
                cine = new Cine(0, nombre, direccion, ciudad);
            } else {
                cine.modificarDatos(nombre, direccion, ciudad);
            }
        } catch (RuntimeException e) {
            Mensajes.mostrarError(lblMensaje, e);
            return;
        }

        Cine paraGuardar = cine;
        Tareas.ejecutarSinResultado(
                () -> servicio.guardarCine(paraGuardar),
                () -> {
                    Mensajes.mostrarExito(lblMensaje, "Cine guardado.");
                    cargarCines();
                },
                error -> {
                    Mensajes.mostrarError(lblMensaje, error);
                    cargarCines();
                });
    }

    @FXML
    private void eliminar() {
        Cine cine = tabla.getSelectionModel().getSelectedItem();
        if (!Alertas.confirmar("Eliminar cine", "Se eliminará \"" + cine.getNombre()
                + "\" junto con sus salas y asientos. ¿Continuar?")) {
            return;
        }
        Tareas.ejecutarSinResultado(
                () -> servicio.eliminarCine(cine),
                () -> {
                    nuevo();
                    Mensajes.mostrarExito(lblMensaje, "Cine eliminado.");
                    cargarCines();
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }
}
