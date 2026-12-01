package mx.cinemex.modelo.tmdb;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Resumen de una película, como aparece en las listas de TMDB (populares, búsqueda, etc.). */
public class PeliculaTmdb {

    private int id;
    private String title;
    private String overview;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("release_date")
    private String fechaEstreno;

    @SerializedName("vote_average")
    private double calificacion;

    @SerializedName("genre_ids")
    private List<Integer> idsGenero;

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return title == null ? "Sin título" : title;
    }

    public String getSinopsis() {
        return overview;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public double getCalificacion() {
        return calificacion;
    }

    public List<Integer> getIdsGenero() {
        return idsGenero == null ? List.of() : idsGenero;
    }

    /** El año de estreno (TMDB manda la fecha como yyyy-MM-dd) o un texto vacío si no hay fecha. */
    public String getAnioEstreno() {
        if (fechaEstreno == null || fechaEstreno.length() < 4) {
            return "";
        }
        return fechaEstreno.substring(0, 4);
    }
}
