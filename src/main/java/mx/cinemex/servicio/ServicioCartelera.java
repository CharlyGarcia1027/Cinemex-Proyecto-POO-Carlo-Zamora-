package mx.cinemex.servicio;

import mx.cinemex.dao.CineDAO;
import mx.cinemex.dao.FuncionDAO;
import mx.cinemex.dao.PeliculaDAO;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pelicula;

import java.util.List;
import java.util.Optional;

/** Consultas de la cartelera de nuestro cine: películas, búsqueda y funciones. */
public class ServicioCartelera {

    private final PeliculaDAO peliculaDAO = new PeliculaDAO();
    private final FuncionDAO funcionDAO = new FuncionDAO();
    private final CineDAO cineDAO = new CineDAO();

    /** RF01: películas que están disponibles en la cartelera. */
    public List<Pelicula> listarPeliculas() {
        return peliculaDAO.listarDisponibles();
    }

    /** RF02: búsqueda por nombre. Si el texto está vacío regresa toda la cartelera. */
    public List<Pelicula> buscarPelicula(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarPeliculas();
        }
        return peliculaDAO.buscarPorNombre(texto.trim());
    }

    public Optional<Pelicula> buscarPorTmdbId(int tmdbId) {
        return peliculaDAO.buscarPorTmdbId(tmdbId);
    }

    /** RF04 */
    public List<Cine> listarCines() {
        return cineDAO.listar();
    }

    /** RF06: funciones habilitadas de una película en el cine elegido. */
    public List<Funcion> consultarFunciones(Pelicula pelicula, Cine cine) {
        return funcionDAO.listarDisponibles(pelicula.getIdPelicula(), cine.getIdCine());
    }
}
