package mx.cinemex.servicio;

import mx.cinemex.dao.CineDAO;
import mx.cinemex.dao.FuncionDAO;
import mx.cinemex.dao.PeliculaDAO;
import mx.cinemex.dao.SalaDAO;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.modelo.Sala;
import mx.cinemex.util.Sesion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Altas, bajas y cambios de películas, cines, salas y funciones (RF15 y RF16).
 * Todas las operaciones piden que haya un administrador con sesión iniciada (RN09).
 */
public class ServicioAdministracion {

    private static final int MINUTOS_LIMPIEZA = 20;
    private static final int MAXIMO_FILAS = 26;       // de la A a la Z
    private static final int MAXIMO_ASIENTOS_POR_FILA = 30;

    private final PeliculaDAO peliculaDAO = new PeliculaDAO();
    private final CineDAO cineDAO = new CineDAO();
    private final SalaDAO salaDAO = new SalaDAO();
    private final FuncionDAO funcionDAO = new FuncionDAO();

    // ---------- Películas ----------

    public List<Pelicula> listarPeliculas() {
        exigirAdministrador();
        return peliculaDAO.listarTodas();
    }

    /** Guarda una película importada de TMDB. El tmdb_id no se puede repetir. */
    public void registrarPelicula(Pelicula pelicula) {
        exigirAdministrador();
        if (peliculaDAO.buscarPorTmdbId(pelicula.getTmdbId()).isPresent()) {
            throw new ReglaNegocioException("Esa película ya está importada en la cartelera.");
        }
        peliculaDAO.insertar(pelicula);
    }

    public void actualizarPelicula(Pelicula pelicula) {
        exigirAdministrador();
        peliculaDAO.actualizar(pelicula);
    }

    public void eliminarPelicula(Pelicula pelicula) {
        exigirAdministrador();
        peliculaDAO.eliminar(pelicula.getIdPelicula());
    }

    // ---------- Cines ----------

    public List<Cine> listarCines() {
        exigirAdministrador();
        return cineDAO.listar();
    }

    /** Inserta el cine si es nuevo (id 0) o lo actualiza si ya existe. */
    public void guardarCine(Cine cine) {
        exigirAdministrador();
        if (cine.getIdCine() == 0) {
            cineDAO.insertar(cine);
        } else {
            cineDAO.actualizar(cine);
        }
    }

    public void eliminarCine(Cine cine) {
        exigirAdministrador();
        cineDAO.eliminar(cine.getIdCine());
    }

    // ---------- Salas ----------

    public List<Sala> listarSalas(Cine cine) {
        exigirAdministrador();
        return salaDAO.listarPorCine(cine.getIdCine());
    }

    public List<Sala> listarTodasLasSalas() {
        exigirAdministrador();
        return salaDAO.listarTodas();
    }

    /**
     * Crea la sala y genera sus asientos: una letra por fila (A, B, C...) y
     * los números de cada fila. En las salas VIP todos los asientos son VIP.
     */
    public Sala crearSala(Cine cine, String nombre, String tipoSala, int filas, int asientosPorFila) {
        exigirAdministrador();
        if (filas < 1 || filas > MAXIMO_FILAS) {
            throw new ReglaNegocioException("El número de filas debe estar entre 1 y " + MAXIMO_FILAS + ".");
        }
        if (asientosPorFila < 1 || asientosPorFila > MAXIMO_ASIENTOS_POR_FILA) {
            throw new ReglaNegocioException("Los asientos por fila deben estar entre 1 y " + MAXIMO_ASIENTOS_POR_FILA + ".");
        }

        Sala sala = new Sala(0, nombre, filas * asientosPorFila, tipoSala);
        cine.agregarSala(sala);

        String tipoAsiento = "VIP".equalsIgnoreCase(tipoSala) ? Asiento.TIPO_VIP : Asiento.TIPO_ESTANDAR;
        for (int f = 0; f < filas; f++) {
            String fila = String.valueOf((char) ('A' + f));
            for (int numero = 1; numero <= asientosPorFila; numero++) {
                sala.agregarAsiento(new Asiento(0, fila, numero, tipoAsiento));
            }
        }
        salaDAO.insertar(sala);
        return sala;
    }

    /** Solo se pueden cambiar el nombre y el tipo; los asientos ya creados no se tocan. */
    public void actualizarSala(Sala sala) {
        exigirAdministrador();
        salaDAO.actualizar(sala);
    }

    public void eliminarSala(Sala sala) {
        exigirAdministrador();
        salaDAO.eliminar(sala.getIdSala());
    }

    // ---------- Funciones ----------

    public List<Funcion> listarFunciones() {
        exigirAdministrador();
        return funcionDAO.listarTodas();
    }

    public void guardarFuncion(Funcion funcion) {
        exigirAdministrador();
        if (funcion.getPrecio() <= 0) {
            throw new ReglaNegocioException("El precio debe ser mayor a cero.");
        }
        boolean esNueva = funcion.getIdFuncion() == 0;
        if (esNueva && !funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La función debe programarse en una fecha y hora futuras.");
        }

        // RN01: una sala no puede tener dos funciones al mismo tiempo
        LocalDateTime inicio = funcion.getFechaHora();
        LocalDateTime fin = inicio.plusMinutes(funcion.getPelicula().getDuracion() + MINUTOS_LIMPIEZA);
        if (funcionDAO.hayTraslape(funcion.getSala().getIdSala(), inicio, fin, funcion.getIdFuncion())) {
            throw new ReglaNegocioException("Esa sala ya tiene otra función que se empalma con ese horario.");
        }

        if (esNueva) {
            funcionDAO.insertar(funcion);
        } else {
            funcionDAO.actualizar(funcion);
        }
    }

    public void eliminarFuncion(Funcion funcion) {
        exigirAdministrador();
        funcionDAO.eliminar(funcion.getIdFuncion());
    }

    // RN09: solo el administrador puede modificar la información del sistema
    private void exigirAdministrador() {
        if (!Sesion.esAdministrador()) {
            throw new ReglaNegocioException("Solo un administrador puede realizar esta operación.");
        }
    }
}
