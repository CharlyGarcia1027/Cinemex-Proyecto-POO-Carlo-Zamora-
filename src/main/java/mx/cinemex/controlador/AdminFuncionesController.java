package mx.cinemex.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.modelo.Sala;
import mx.cinemex.servicio.ServicioAdministracion;
import mx.cinemex.util.Alertas;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;
import mx.cinemex.util.Validaciones;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** CRUD de funciones: se escoge película, sala, fecha, hora y precio (RF16). */
public class AdminFuncionesController {

    // Todo lo que necesita la pantalla, para traerlo en una sola tarea de fondo
    private record Datos(List<Funcion> funciones, List<Pelicula> peliculas, List<Cine> cines, List<Sala> salas) {
    }

    @FXML private TableView<Funcion> tabla;
    @FXML private TableColumn<Funcion, String> colPelicula;
    @FXML private TableColumn<Funcion, String> colCine;
    @FXML private TableColumn<Funcion, String> colSala;
    @FXML private TableColumn<Funcion, String> colFechaHora;
    @FXML private TableColumn<Funcion, String> colPrecio;
    @FXML private TableColumn<Funcion, String> colEstado;
    @FXML private ComboBox<Pelicula> cmbPelicula;
    @FXML private ComboBox<Cine> cmbCine;
    @FXML private ComboBox<Sala> cmbSala;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkDisponible;
    @FXML private Label lblMensaje;
    @FXML private Button btnEliminar;

    private final ServicioAdministracion servicio = new ServicioAdministracion();
    private final Administrador administrador = Sesion.getAdministrador();
    private List<Sala> todasLasSalas = new ArrayList<>();

    @FXML
    private void initialize() {
        colPelicula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPelicula().getNombre()));
        colCine.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSala().getCine().getNombre()));
        colSala.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSala().getNombre()));
        colFechaHora.setCellValueFactory(c -> new SimpleStringProperty(Formato.fechaHora(c.getValue().getFechaHora())));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(Formato.moneda(c.getValue().getPrecio())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDisponible() ? "Habilitada" : "Deshabilitada"));

        // Las salas que se ofrecen dependen del cine elegido
        cmbCine.valueProperty().addListener((observable, anterior, actual) -> filtrarSalas(actual));
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> mostrarFuncion(actual));

        cargarDatos();
    }

    private void cargarDatos() {
        Tareas.ejecutar(
                () -> new Datos(
                        administrador.administrarFunciones(servicio),
                        servicio.listarPeliculas(),
                        administrador.administrarCines(servicio),
                        servicio.listarTodasLasSalas()),
                datos -> {
                    todasLasSalas = datos.salas();
                    tabla.getItems().setAll(datos.funciones());
                    cmbPelicula.getItems().setAll(datos.peliculas());
                    cmbCine.getItems().setAll(datos.cines());
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }

    private void filtrarSalas(Cine cine) {
        cmbSala.getItems().clear();
        if (cine == null) {
            return;
        }
        for (Sala sala : todasLasSalas) {
            if (sala.getCine().equals(cine)) {
                cmbSala.getItems().add(sala);
            }
        }
    }

    private void mostrarFuncion(Funcion funcion) {
        btnEliminar.setDisable(funcion == null);
        if (funcion == null) {
            return;
        }
        cmbPelicula.setValue(funcion.getPelicula());
        cmbCine.setValue(funcion.getSala().getCine());      // esto llena las salas de ese cine
        cmbSala.setValue(funcion.getSala());
        dpFecha.setValue(funcion.getFechaHora().toLocalDate());
        txtHora.setText(Formato.hora(funcion.getFechaHora()));
        txtPrecio.setText(String.valueOf(funcion.getPrecio()));
        chkDisponible.setSelected(funcion.isDisponible());
        Mensajes.limpiar(lblMensaje);
    }

    @FXML
    private void nueva() {
        tabla.getSelectionModel().clearSelection();
        cmbPelicula.setValue(null);
        cmbCine.setValue(null);
        cmbSala.setValue(null);
        dpFecha.setValue(null);
        txtHora.clear();
        txtPrecio.clear();
        chkDisponible.setSelected(true);
        Mensajes.limpiar(lblMensaje);
    }

    @FXML
    private void guardar() {
        Funcion funcion;
        try {
            funcion = leerFormulario();
        } catch (RuntimeException e) {
            Mensajes.mostrarError(lblMensaje, e);
            return;
        }

        Tareas.ejecutarSinResultado(
                () -> servicio.guardarFuncion(funcion),
                () -> {
                    Mensajes.mostrarExito(lblMensaje, "Función guardada.");
                    cargarDatos();
                },
                error -> {
                    Mensajes.mostrarError(lblMensaje, error);
                    cargarDatos();
                });
    }

    /** Valida lo capturado y arma la función (nueva, o la seleccionada con los datos cambiados). */
    private Funcion leerFormulario() {
        Pelicula pelicula = cmbPelicula.getValue();
        Sala sala = cmbSala.getValue();
        LocalDate fecha = dpFecha.getValue();
        if (pelicula == null || sala == null || fecha == null) {
            throw new ReglaNegocioException("Elige la película, la sala y la fecha.");
        }

        LocalTime hora;
        try {
            hora = LocalTime.parse(Validaciones.textoObligatorio(txtHora.getText(), "hora"));
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("La hora debe tener el formato HH:mm, por ejemplo 18:30.");
        }
        double precio = Validaciones.decimalPositivo(txtPrecio.getText(), "precio");
        LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);

        Funcion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return new Funcion(0, pelicula, sala, fechaHora, precio, chkDisponible.isSelected());
        }
        seleccionada.modificarDatos(pelicula, sala, fechaHora, precio, chkDisponible.isSelected());
        return seleccionada;
    }

    @FXML
    private void eliminar() {
        Funcion funcion = tabla.getSelectionModel().getSelectedItem();
        if (!Alertas.confirmar("Eliminar función", "¿Eliminar la función de \""
                + funcion.getPelicula().getNombre() + "\" del " + Formato.fechaHora(funcion.getFechaHora()) + "?")) {
            return;
        }
        Tareas.ejecutarSinResultado(
                () -> servicio.eliminarFuncion(funcion),
                () -> {
                    nueva();
                    Mensajes.mostrarExito(lblMensaje, "Función eliminada.");
                    cargarDatos();
                },
                error -> Mensajes.mostrarError(lblMensaje, error));
    }
}
