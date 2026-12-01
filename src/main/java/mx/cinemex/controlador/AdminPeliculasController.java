package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.servicio.ServicioAdministracion;
import mx.cinemex.util.Alertas;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;
import mx.cinemex.util.Validaciones;

/**
 * CRUD de películas. Crear = importar desde TMDB (se hace en la pantalla de detalle),
 * Leer = esta tabla, Actualizar = el formulario, Eliminar/Desactivar = los botones.
 */
public class AdminPeliculasController {

    @FXML private TableView<Pelicula> tabla;
    @FXML private TableColumn<Pelicula, String> colTmdb;
    @FXML private TableColumn<Pelicula, String> colNombre;
    @FXML private TableColumn<Pelicula, String> colDuracion;
    @FXML private TableColumn<Pelicula, String> colClasificacion;
    @FXML private TableColumn<Pelicula, String> colDisponible;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtClasificacion;
    @FXML private TextField txtGenero;
    @FXML private TextArea txtSinopsis;
    @FXML private CheckBox chkDisponible;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnDesactivar;
    @FXML private Button btnEliminar;

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Administrador administrador = Sesion.getAdministrador();

    @FXML
    private void initialize() {
        colTmdb.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTmdbId())));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDuracion.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDuracion())));
        colClasificacion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClasificacion()));
        colDisponible.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDisponible() ? "Sí" : "No"));

        tabla.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> llenarFormulario(actual));
        cargarPeliculas();
    }

    private void cargarPeliculas() {
        Tareas.ejecutar(
                servicio::listarPeliculas,
                peliculas -> tabla.getItems().setAll(peliculas),
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void llenarFormulario(Pelicula pelicula) {
        boolean haySeleccion = pelicula != null;
        btnGuardar.setDisable(!haySeleccion);
        btnDesactivar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        if (!haySeleccion) {
            return;
        }
        txtNombre.setText(pelicula.getNombre());
        txtDuracion.setText(String.valueOf(pelicula.getDuracion()));
        txtClasificacion.setText(pelicula.getClasificacion());
        txtGenero.setText(pelicula.getGenero());
        txtSinopsis.setText(pelicula.getSinopsis());
        chkDisponible.setSelected(pelicula.isDisponible());
        Mensajes.limpiar(lblMensaje);
    }

    @FXML
    private void guardar() {
        Pelicula pelicula = tabla.getSelectionModel().getSelectedItem();
        try {
            int duracion = Validaciones.enteroNoNegativo(txtDuracion.getText(), "duración");
            pelicula.modificarInformacion(txtNombre.getText(), txtSinopsis.getText(), duracion,
                    txtClasificacion.getText(), txtGenero.getText());
            pelicula.cambiarDisponibilidad(chkDisponible.isSelected());
        } catch (RuntimeException e) {
            Mensajes.mostrarError(lblMensaje, e);
            return;
        }
        Tareas.ejecutarSinResultado(
                () -> administrador.modificarPelicula(servicio, pelicula),
                () -> {
                    tabla.refresh();
                    Mensajes.mostrarExito(lblMensaje, "Película actualizada.");
                },
                error -> {
                    Mensajes.mostrarError(lblMensaje, error);
                    cargarPeliculas();      // se vuelve a leer la BD porque el objeto ya se había modificado
                });
    }

    @FXML
    private void desactivar() {
        Pelicula pelicula = tabla.getSelectionModel().getSelectedItem();
        Tareas.ejecutarSinResultado(
                () -> administrador.desactivarPelicula(servicio, pelicula),
                () -> {
                    chkDisponible.setSelected(false);
                    tabla.refresh();
                    Mensajes.mostrarExito(lblMensaje, "Película desactivada. Ya no aparece en la cartelera.");
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    @FXML
    private void eliminar() {
        Pelicula pelicula = tabla.getSelectionModel().getSelectedItem();
        if (!Alertas.confirmar("Eliminar película", "¿Eliminar \"" + pelicula.getNombre() + "\" de la base de datos?")) {
            return;
        }
        Tareas.ejecutarSinResultado(
                () -> servicio.eliminarPelicula(pelicula),
                () -> {
                    tabla.getItems().remove(pelicula);
                    Mensajes.mostrarExito(lblMensaje, "Película eliminada.");
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    @FXML
    private void irCatalogo() {
        Navegador.mostrar("catalogo");
    }
}
