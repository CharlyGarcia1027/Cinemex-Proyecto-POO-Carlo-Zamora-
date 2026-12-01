package mx.cinemex.servicio;

import mx.cinemex.dao.GeneroDAO;
import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.TmdbException;
import mx.cinemex.modelo.tmdb.GeneroTmdb;
import mx.cinemex.tmdb.TmdbCliente;

import java.util.List;

/**
 * Obtiene el catálogo de géneros de TMDB y lo guarda en la base de datos.
 * Si no hay internet se usan los géneros que ya se habían guardado.
 */
public class ServicioGeneros {

    private final TmdbCliente tmdb;
    private final GeneroDAO generoDAO = new GeneroDAO();

    public ServicioGeneros(TmdbCliente tmdb) {
        this.tmdb = tmdb;
    }

    public List<GeneroTmdb> obtenerGeneros() {
        try {
            List<GeneroTmdb> generos = tmdb.obtenerGeneros();
            try {
                generoDAO.guardarTodos(generos);
            } catch (DatosException e) {
                // Si falla el guardado igual podemos mostrar los géneros que ya llegaron
            }
            return generos;
        } catch (TmdbException e) {
            return generoDAO.listar();
        }
    }
}
