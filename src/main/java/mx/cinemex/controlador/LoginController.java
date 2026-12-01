package mx.cinemex.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import mx.cinemex.modelo.Usuario;
import mx.cinemex.servicio.ServicioAutenticacion;
import mx.cinemex.util.Mensajes;
import mx.cinemex.util.Sesion;
import mx.cinemex.util.Tareas;

/** Ventana con el inicio de sesión y el registro de clientes (RF08 y RF09). */
public class LoginController {

    @FXML private TextField txtCorreoLogin;
    @FXML private PasswordField txtContrasenaLogin;
    @FXML private Label lblErrorLogin;
    @FXML private Button btnEntrar;

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreoRegistro;
    @FXML private PasswordField txtContrasenaRegistro;
    @FXML private PasswordField txtConfirmacion;
    @FXML private Label lblErrorRegistro;
    @FXML private Button btnRegistrar;

    private final ServicioAutenticacion servicioAutenticacion = new ServicioAutenticacion();

    @FXML
    private void iniciarSesion() {
        String correo = txtCorreoLogin.getText();
        String contrasena = txtContrasenaLogin.getText();

        btnEntrar.setDisable(true);
        Mensajes.limpiar(lblErrorLogin);
        Tareas.ejecutar(
                () -> servicioAutenticacion.iniciarSesion(correo, contrasena),
                this::entrar,
                error -> {
                    btnEntrar.setDisable(false);
                    Mensajes.mostrarError(lblErrorLogin, error);
                });
    }

    @FXML
    private void registrar() {
        String nombre = txtNombre.getText();
        String correo = txtCorreoRegistro.getText();
        String contrasena = txtContrasenaRegistro.getText();
        String confirmacion = txtConfirmacion.getText();

        btnRegistrar.setDisable(true);
        Mensajes.limpiar(lblErrorRegistro);
        // Se crea la cuenta y enseguida se inicia sesión con ella
        Tareas.ejecutar(
                () -> {
                    servicioAutenticacion.registrarCliente(nombre, correo, contrasena, confirmacion);
                    return servicioAutenticacion.iniciarSesion(correo, contrasena);
                },
                this::entrar,
                error -> {
                    btnRegistrar.setDisable(false);
                    Mensajes.mostrarError(lblErrorRegistro, error);
                });
    }

    private void entrar(Usuario usuario) {
        Sesion.iniciar(usuario);
        ((Stage) btnEntrar.getScene().getWindow()).close();
    }
}
