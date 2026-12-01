package mx.cinemex.util;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Usuario;

/**
 * Guarda quién tiene la sesión iniciada. Es una propiedad de JavaFX para que la barra
 * superior se actualice sola cuando alguien entra o sale. Si no hay usuario, quien usa
 * la aplicación es un visitante.
 */
public final class Sesion {

    private static final ObjectProperty<Usuario> usuarioActual = new SimpleObjectProperty<>();

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        usuarioActual.set(usuario);
    }

    public static void cerrar() {
        Usuario usuario = usuarioActual.get();
        if (usuario != null) {
            usuario.cerrarSesion();
        }
        usuarioActual.set(null);
    }

    public static Usuario getUsuario() {
        return usuarioActual.get();
    }

    public static ReadOnlyObjectProperty<Usuario> usuarioProperty() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        return usuarioActual.get() != null;
    }

    public static boolean esCliente() {
        return usuarioActual.get() instanceof Cliente;
    }

    public static boolean esAdministrador() {
        return usuarioActual.get() instanceof Administrador;
    }

    public static Cliente getCliente() {
        return usuarioActual.get() instanceof Cliente cliente ? cliente : null;
    }

    public static Administrador getAdministrador() {
        return usuarioActual.get() instanceof Administrador admin ? admin : null;
    }
}
