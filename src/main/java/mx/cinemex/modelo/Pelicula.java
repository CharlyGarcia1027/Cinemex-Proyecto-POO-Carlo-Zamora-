package mx.cinemex.modelo;

import mx.cinemex.modelo.tmdb.DetallePelicula;
import mx.cinemex.util.Formato;
import mx.cinemex.util.Validaciones;

/** Película guardada en la cartelera de nuestro cine (viene de TMDB, pero vive en MySQL). */
public class Pelicula {

    private int idPelicula;
    private int tmdbId;
    private String nombre;
    private String sinopsis;
    private int duracion;
    private String clasificacion;
    private String genero;
    private String posterPath;
    private boolean disponible;

    public Pelicula(int idPelicula, int tmdbId, String nombre, String sinopsis, int duracion,
                    String clasificacion, String genero, String posterPath, boolean disponible) {
        this.idPelicula = idPelicula;
        this.tmdbId = tmdbId;
        this.nombre = nombre;
        this.sinopsis = sinopsis;
        this.duracion = duracion;
        this.clasificacion = clasificacion;
        this.genero = genero;
        this.posterPath = posterPath;
        this.disponible = disponible;
    }

    /** Arma una película nueva (todavía sin id) a partir del detalle que regresó TMDB. */
    public static Pelicula desdeTmdb(DetallePelicula detalle) {
        return new Pelicula(0, detalle.getId(), detalle.getTitulo(), detalle.getSinopsis(),
                detalle.getDuracion(), detalle.getClasificacion(), detalle.getGenerosTexto(),
                detalle.getPosterPath(), true);
    }

    public String mostrarDetalles() {
        return nombre + "\n"
                + "Clasificación: " + clasificacion + "\n"
                + "Duración: " + Formato.duracion(duracion) + "\n"
                + "Género: " + (genero == null || genero.isBlank() ? "No especificado" : genero) + "\n\n"
                + sinopsis;
    }

    public void modificarInformacion(String nombre, String sinopsis, int duracion,
                                     String clasificacion, String genero) {
        this.nombre = Validaciones.textoObligatorio(nombre, "nombre");
        this.sinopsis = sinopsis;
        this.duracion = duracion;
        this.clasificacion = Validaciones.textoObligatorio(clasificacion, "clasificación");
        this.genero = genero;
    }

    public void cambiarDisponibilidad(boolean disponible) {
        this.disponible = disponible;
    }

    public int getIdPelicula() {
        return idPelicula;
    }

    public void setIdPelicula(int idPelicula) {
        this.idPelicula = idPelicula;
    }

    public int getTmdbId() {
        return tmdbId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public int getDuracion() {
        return duracion;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public String getGenero() {
        return genero;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public boolean isDisponible() {
        return disponible;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        return otro instanceof Pelicula p && idPelicula != 0 && idPelicula == p.idPelicula;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idPelicula);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
