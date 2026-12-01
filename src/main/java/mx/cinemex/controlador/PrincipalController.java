package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import mx.cinemex.modelo.Usuario;
import mx.cinemex.util.Navegador;
import mx.cinemex.util.Sesion;

/** Controla la barra superior y decide qué botones ve cada tipo de usuario. */
public class PrincipalController {

    @FXML private BorderPane raiz;
    @FXML private Button btnCartelera;
    @FXML private Button btnCatalogo;
    @FXML private Button btnMisCompras;
    @FXML private Button btnAdmin;
    @FXML private Button btnSesion;
    @FXML private Label lblUsuario;

    @FXML
    private void initialize() {
        Navegador.inicializar(raiz);

        // Cada vez que alguien entra o sale se actualiza la barra
        Sesion.usuarioProperty().addListener((observable, anterior, nuevo) -> actualizarBarra(nuevo));
        actualizarBarra(Sesion.getUsuario());

        Navegador.mostrar("cartelera");
    }

    private void actualizarBarra(Usuario usuario) {
        boolean haySesion = usuario != null;
        lblUsuario.setText(haySesion ? usuario.getNombre() : "Visitante");
        btnSesion.setText(haySesion ? "Cerrar sesión" : "Iniciar sesión");
        mostrar(btnMisCompras, Sesion.esCliente());
        mostrar(btnAdmin, Sesion.esAdministrador());
    }

    // Un botón oculto también tiene que dejar de ocupar espacio
    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    @FXML
    private void irCartelera() {
        Navegador.mostrar("cartelera");
    }

    @FXML
    private void irCatalogo() {
        Navegador.mostrar("catalogo");
    }

    @FXML
    private void irMisCompras() {
        Navegador.mostrar("mis_compras");
    }

    @FXML
    private void irAdmin() {
        Navegador.mostrar("admin");
    }

    @FXML
    private void irAcercaDe() {
        Navegador.mostrar("acerca");
    }

    @FXML
    private void alternarSesion() {
        if (Sesion.haySesion()) {
            Sesion.cerrar();
            Navegador.mostrar("cartelera");     // al salir se regresa a una pantalla pública
        } else {
            Navegador.mostrarLogin();
        }
    }
}
