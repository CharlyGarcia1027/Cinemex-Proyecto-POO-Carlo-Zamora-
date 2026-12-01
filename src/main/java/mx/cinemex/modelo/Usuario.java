package mx.cinemex.modelo;

import mx.cinemex.util.Seguridad;
import mx.cinemex.util.Validaciones;

/**
 * Datos y operaciones comunes de quien inicia sesión. Es abstracta porque
 * en el sistema solo existen clientes y administradores (el visitante no tiene cuenta).
 */
public abstract class Usuario {

    private int idUsuario;
    private String nombre;
    private String correo;
    private String contrasena;      // aquí se guarda el hash, no la contraseña real
    private boolean sesionActiva;

    protected Usuario(int idUsuario, String nombre, String correo, String contrasena) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
    }

    /** Devuelve el rol tal como se guarda en la base de datos. */
    public abstract String getRol();

    public boolean iniciarSesion(String correoIngresado, String contrasenaIngresada) {
        boolean correoCoincide = correo != null && correo.equalsIgnoreCase(correoIngresado);
        sesionActiva = correoCoincide && Seguridad.verificar(contrasenaIngresada, contrasena);
        return sesionActiva;
    }

    public void cerrarSesion() {
        sesionActiva = false;
    }

    public void actualizarDatos(String nuevoNombre, String nuevoCorreo) {
        this.nombre = Validaciones.textoObligatorio(nuevoNombre, "nombre");
        this.correo = Validaciones.correoValido(nuevoCorreo);
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    protected void setContrasena(String contrasenaEncriptada) {
        this.contrasena = contrasenaEncriptada;
    }

    public boolean isSesionActiva() {
        return sesionActiva;
    }
}
