package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.modelo.tmdb.DetallePelicula;
import mx.cinemex.servicio.ServicioAdministracion;
import mx.cinemex.servicio.ServicioCartelera;
import mx.cinemex.tmdb.TmdbCliente;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;

/**
 * Detalle de una película: sinopsis, duración, géneros, póster y clasificación (RF03).
 * Los datos salen de TMDB; si no hay internet pero la película ya está en nuestra
 * base de datos, se muestra lo que tenemos guardado.
 */
public class DetalleController {

    @FXML private ImageView imgPoster;
    @FXML private Label lblTitulo;
    @FXML private Label lblDatos;
    @FXML private Label lblGeneros;
    @FXML private Label lblSinopsis;
    @FXML private Label lblEstado;
    @FXML private Label lblMensaje;
    @FXML private Button btnVerFunciones;
    @FXML private Button btnImportar;
    @FXML private ProgressIndicator indicador;

    private final TmdbCliente tmdb = new TmdbCliente();
    private final ServicioCartelera servicioCartelera = new ServicioCartelera();
    private final ServicioAdministracion servicioAdministracion = new ServicioAdministracion();

    private Pelicula peliculaLocal;         // null si todavía no está importada
    private DetallePelicula detalleTmdb;    // null si TMDB no respondió

    /** La pantalla anterior pasa el id de TMDB de la película que quiere mostrar. */
    public void cargar(int tmdbId) {
        indicador.setVisible(true);
        // Primero se revisa si ya está en nuestra base de datos y luego se pide el detalle a TMDB
        Tareas.ejecutar(
                () -> servicioCartelera.buscarPorTmdbId(tmdbId),
                local -> {
                    peliculaLocal = local.orElse(null);
                    pedirDetalle(tmdbId);
                },
                error -> pedirDetalle(tmdbId));
    }

    private void pedirDetalle(int tmdbId) {
        Tareas.ejecutar(
                () -> tmdb.obtenerDetalle(tmdbId),
                detalle -> {
                    detalleTmdb = detalle;
                    indicador.setVisible(false);
                    pintar(detalle.getTitulo(), detalle.getPosterPath(), detalle.getDuracion(),
                            detalle.getClasificacion(), detalle.getGenerosTexto(), detalle.getSinopsis());
                    actualizarBotones();
                },
                error -> {
                    indicador.setVisible(false);
                    Mensajes.mostrarError(lblMensaje, error);
                    if (peliculaLocal != null) {
                        pintar(peliculaLocal.getNombre(), peliculaLocal.getPosterPath(), peliculaLocal.getDuracion(),
                                peliculaLocal.getClasificacion(), peliculaLocal.getGenero(), peliculaLocal.getSinopsis());
                    }
                    actualizarBotones();
                });
    }

    private void pintar(String titulo, String posterPath, int duracion, String clasificacion,
                        String generos, String sinopsis) {
        lblTitulo.setText(titulo);
        lblDatos.setText("Clasificación " + clasificacion + "  ·  " + Formato.duracion(duracion));
        lblGeneros.setText(generos == null || generos.isBlank() ? "" : "Géneros: " + generos);
        lblSinopsis.setText(sinopsis);
        if (posterPath != null && !posterPath.isBlank()) {
            imgPoster.setImage(new Image(TmdbCliente.URL_IMAGEN + posterPath, true));
        }
    }

    private void actualizarBotones() {
        boolean enCartelera = peliculaLocal != null && peliculaLocal.isDisponible();
        boolean puedeImportar = Sesion.esAdministrador() && peliculaLocal == null && detalleTmdb != null;

        mostrar(btnVerFunciones, enCartelera);
        mostrar(btnImportar, puedeImportar);

        if (peliculaLocal != null) {
            lblEstado.setText(peliculaLocal.isDisponible()
                    ? "Disponible en nuestra cartelera."
                    : "Esta película está desactivada y no tiene funciones a la venta.");
        } else {
            lblEstado.setText("Todavía no está en nuestra cartelera.");
        }
    }

    private void mostrar(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    @FXML
    private void verFunciones() {
        FuncionesController controlador = Navegador.avanzar("funciones");
        controlador.cargar(peliculaLocal);
    }

    @FXML
    private void importar() {
        btnImportar.setDisable(true);
        Pelicula nueva = Pelicula.desdeTmdb(detalleTmdb);
        Tareas.ejecutarSinResultado(
                () -> Sesion.getAdministrador().registrarPelicula(servicioAdministracion, nueva),
                () -> {
                    peliculaLocal = nueva;
                    btnImportar.setDisable(false);
                    actualizarBotones();
                    Mensajes.mostrarExito(lblMensaje, "Película importada. Ya puedes programarle funciones en Administración.");
                },
                error -> {
                    btnImportar.setDisable(false);
                    Mensajes.mostrarError(lblMensaje, error);
                });
    }

    @FXML
    private void volver() {
        Navegador.volver();
    }
}
