package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import mx.cinemex.modelo.tmdb.GeneroTmdb;
import mx.cinemex.modelo.tmdb.PaginaPeliculas;
import mx.cinemex.modelo.tmdb.PeliculaTmdb;
import mx.cinemex.servicio.ServicioGeneros;
import mx.cinemex.tmdb.TmdbCliente;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Tareas;
import mx.cinemex.vista.TarjetaPelicula;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de TMDB: populares, en cartelera, próximos estrenos, búsqueda por título,
 * filtro por género y paginación. Todas las peticiones corren en segundo plano.
 */
public class CatalogoController {

    private enum Modo { POPULARES, EN_CARTELERA, PROXIMAMENTE, BUSQUEDA }

    private static final GeneroTmdb TODOS_LOS_GENEROS = new GeneroTmdb(0, "Todos los géneros");

    @FXML private Button btnPopulares;
    @FXML private Button btnEnCartelera;
    @FXML private Button btnProximamente;
    @FXML private Button btnAnterior;
    @FXML private Button btnSiguiente;
    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<GeneroTmdb> cmbGenero;
    @FXML private FlowPane panelPeliculas;
    @FXML private Label lblMensaje;
    @FXML private Label lblPagina;
    @FXML private ProgressIndicator indicador;

    private final TmdbCliente tmdb = new TmdbCliente();
    private final ServicioGeneros servicioGeneros = new ServicioGeneros(tmdb);

    private Modo modo = Modo.POPULARES;
    private String textoBusqueda = "";
    private int pagina = 1;
    private int totalPaginas = 1;
    private PaginaPeliculas ultimaRespuesta;

    @FXML
    private void initialize() {
        cmbGenero.getItems().add(TODOS_LOS_GENEROS);
        cmbGenero.setValue(TODOS_LOS_GENEROS);
        cmbGenero.valueProperty().addListener((observable, anterior, nuevo) -> pintarResultados());

        cargarGeneros();
        resaltarPestana(btnPopulares);
        cargarPagina();
    }

    // ---------- Cambio de sección ----------

    @FXML
    private void verPopulares() {
        cambiarModo(Modo.POPULARES, btnPopulares);
    }

    @FXML
    private void verEnCartelera() {
        cambiarModo(Modo.EN_CARTELERA, btnEnCartelera);
    }

    @FXML
    private void verProximamente() {
        cambiarModo(Modo.PROXIMAMENTE, btnProximamente);
    }

    @FXML
    private void buscar() {
        String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim();
        if (texto.isEmpty()) {
            Mensajes.mostrarError(lblMensaje, "Escribe el título de la película que quieres buscar.");
            return;
        }
        textoBusqueda = texto;
        modo = Modo.BUSQUEDA;
        pagina = 1;
        resaltarPestana(null);
        cargarPagina();
    }

    private void cambiarModo(Modo nuevoModo, Button pestana) {
        modo = nuevoModo;
        pagina = 1;
        txtBusqueda.clear();
        resaltarPestana(pestana);
        cargarPagina();
    }

    private void resaltarPestana(Button activa) {
        for (Button boton : List.of(btnPopulares, btnEnCartelera, btnProximamente)) {
            boton.getStyleClass().remove("boton-activo");
        }
        if (activa != null) {
            activa.getStyleClass().add("boton-activo");
        }
    }

    // ---------- Paginación ----------

    @FXML
    private void paginaAnterior() {
        if (pagina > 1) {
            pagina--;
            cargarPagina();
        }
    }

    @FXML
    private void paginaSiguiente() {
        if (pagina < totalPaginas) {
            pagina++;
            cargarPagina();
        }
    }

    // ---------- Llamadas a la API ----------

    private void cargarPagina() {
        indicador.setVisible(true);
        btnAnterior.setDisable(true);
        btnSiguiente.setDisable(true);
        Mensajes.limpiar(lblMensaje);

        // Se copian a variables locales porque el hilo de fondo no debe leer los campos de la vista
        Modo modoPedido = modo;
        int paginaPedida = pagina;
        String consulta = textoBusqueda;

        Tareas.ejecutar(
                () -> pedirAlApi(modoPedido, paginaPedida, consulta),
                this::mostrarRespuesta,
                this::mostrarError);
    }

    private PaginaPeliculas pedirAlApi(Modo modoPedido, int paginaPedida, String consulta) {
        return switch (modoPedido) {
            case POPULARES -> tmdb.obtenerPopulares(paginaPedida);
            case EN_CARTELERA -> tmdb.obtenerEnCartelera(paginaPedida);
            case PROXIMAMENTE -> tmdb.obtenerProximosEstrenos(paginaPedida);
            case BUSQUEDA -> tmdb.buscarPelicula(consulta, paginaPedida);
        };
    }

    private void cargarGeneros() {
        Tareas.ejecutar(
                servicioGeneros::obtenerGeneros,
                generos -> {
                    cmbGenero.getItems().setAll(TODOS_LOS_GENEROS);
                    cmbGenero.getItems().addAll(generos);
                    cmbGenero.setValue(TODOS_LOS_GENEROS);
                },
                error -> { /* sin géneros el filtro simplemente queda con "Todos" */ });
    }

    private void mostrarRespuesta(PaginaPeliculas respuesta) {
        indicador.setVisible(false);
        ultimaRespuesta = respuesta;
        totalPaginas = Math.max(1, respuesta.getTotalPaginas());
        lblPagina.setText("Página " + pagina + " de " + totalPaginas);
        btnAnterior.setDisable(pagina <= 1);
        btnSiguiente.setDisable(pagina >= totalPaginas);

        if (respuesta.getResultados().isEmpty()) {
            panelPeliculas.getChildren().clear();
            lblMensaje.getStyleClass().remove("mensaje-error");
            lblMensaje.setText(modo == Modo.BUSQUEDA
                    ? "No se encontraron películas para \"" + textoBusqueda + "\"."
                    : "TMDB no devolvió películas en esta sección.");
            return;
        }
        pintarResultados();
    }

    private void mostrarError(Throwable error) {
        indicador.setVisible(false);
        // Si falla la página nueva, se deja la anterior y se regresa el contador
        btnAnterior.setDisable(pagina <= 1);
        btnSiguiente.setDisable(pagina >= totalPaginas);
        Mensajes.mostrarError(lblMensaje, error);
    }

    // ---------- Dibujar las tarjetas ----------

    /** Muestra las películas de la página actual; si hay un género elegido solo las de ese género. */
    private void pintarResultados() {
        if (ultimaRespuesta == null || ultimaRespuesta.getResultados().isEmpty()) {
            return;
        }
        GeneroTmdb genero = cmbGenero.getValue();
        boolean filtrar = genero != null && genero.getId() != 0;

        List<PeliculaTmdb> visibles = new ArrayList<>();
        for (PeliculaTmdb pelicula : ultimaRespuesta.getResultados()) {
            if (!filtrar || pelicula.getIdsGenero().contains(genero.getId())) {
                visibles.add(pelicula);
            }
        }

        panelPeliculas.getChildren().clear();
        for (PeliculaTmdb pelicula : visibles) {
            String anio = pelicula.getAnioEstreno();
            String subtitulo = String.format("%s  ★ %.1f", anio.isEmpty() ? "s/f" : anio, pelicula.getCalificacion());
            panelPeliculas.getChildren().add(new TarjetaPelicula(
                    pelicula.getTitulo(), pelicula.getPosterPath(), subtitulo, () -> abrirDetalle(pelicula)));
        }

        if (visibles.isEmpty()) {
            lblMensaje.getStyleClass().remove("mensaje-error");
            lblMensaje.setText("Ninguna película de esta página es del género " + genero + ". "
                    + "Prueba con otra página u otro género.");
        } else {
            Mensajes.limpiar(lblMensaje);
        }
    }

    private void abrirDetalle(PeliculaTmdb pelicula) {
        DetalleController detalle = Navegador.avanzar("detalle");
        detalle.cargar(pelicula.getId());
    }
}
