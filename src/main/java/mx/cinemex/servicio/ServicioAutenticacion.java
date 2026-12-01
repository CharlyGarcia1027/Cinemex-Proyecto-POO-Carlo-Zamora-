package mx.cinemex.servicio;

import mx.cinemex.dao.CompraDAO;
import mx.cinemex.dao.UsuarioDAO;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Usuario;
import mx.cinemex.util.Validaciones;

/** Registro e inicio de sesión (RF08 y RF09). */
public class ServicioAutenticacion {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CompraDAO compraDAO = new CompraDAO();

    public Cliente registrarCliente(String nombre, String correo, String contrasena, String confirmacion) {
        String nombreLimpio = Validaciones.textoObligatorio(nombre, "nombre");
        String correoLimpio = Validaciones.correoValido(correo);
        if (contrasena == null || !contrasena.equals(confirmacion)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden.");
        }

        Cliente cliente = new Cliente(0, nombreLimpio, correoLimpio, null);
        cliente.registrarse(contrasena);       // valida la longitud y guarda el hash
        usuarioDAO.insertar(cliente);
        return cliente;
    }

    /** Devuelve el usuario si las credenciales son correctas; si no, lanza una excepción. */
    public Usuario iniciarSesion(String correo, String contrasena) {
        String correoLimpio = Validaciones.textoObligatorio(correo, "correo").toLowerCase();
        Validaciones.textoObligatorio(contrasena, "contraseña");

        // El mensaje es el mismo si falla el correo o la contraseña, para no dar pistas
        Usuario usuario = usuarioDAO.buscarPorCorreo(correoLimpio)
                .filter(u -> u.iniciarSesion(correoLimpio, contrasena))
                .orElseThrow(() -> new ReglaNegocioException("Correo o contraseña incorrectos."));

        if (usuario instanceof Cliente cliente) {
            cliente.setHistorialCompras(compraDAO.listarPorCliente(cliente.getIdUsuario()));
        }
        return usuario;
    }
}
