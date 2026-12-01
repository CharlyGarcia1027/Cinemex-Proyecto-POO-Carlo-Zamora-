package mx.cinemex.modelo;

import mx.cinemex.servicio.ServicioAdministracion;

import java.util.List;

/**
 * Usuario que administra el sistema (RN09: es el único que puede modificar
 * películas, cines, salas y funciones). Los métodos le piden el trabajo a
 * ServicioAdministracion, que es quien habla con la base de datos.
 */
public class Administrador extends Usuario {

    public Administrador(int idUsuario, String nombre, String correo, String contrasena) {
        super(idUsuario, nombre, correo, contrasena);
    }

    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }

    public void registrarPelicula(ServicioAdministracion servicio, Pelicula pelicula) {
        servicio.registrarPelicula(pelicula);
    }

    public void modificarPelicula(ServicioAdministracion servicio, Pelicula pelicula) {
        servicio.actualizarPelicula(pelicula);
    }

    /** No se borra, solo se marca como no disponible para conservar las compras anteriores. */
    public void desactivarPelicula(ServicioAdministracion servicio, Pelicula pelicula) {
        pelicula.cambiarDisponibilidad(false);
        servicio.actualizarPelicula(pelicula);
    }

    public List<Cine> administrarCines(ServicioAdministracion servicio) {
        return servicio.listarCines();
    }

    public List<Sala> administrarSalas(ServicioAdministracion servicio, Cine cine) {
        return servicio.listarSalas(cine);
    }

    public List<Funcion> administrarFunciones(ServicioAdministracion servicio) {
        return servicio.listarFunciones();
    }
}
