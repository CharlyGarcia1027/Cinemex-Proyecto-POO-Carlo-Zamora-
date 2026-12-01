package mx.cinemex.modelo.tmdb;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Detalle completo de una película (/3/movie/{id}).
 * La clasificación no viene directa en ese endpoint, por eso se pide con
 * append_to_response=release_dates y se busca la certificación de México.
 */
public class DetallePelicula {

    private int id;
    private String title;
    private String overview;
    private Integer runtime;            // puede venir null si TMDB no lo tiene
    private boolean adult;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("release_date")
    private String fechaEstreno;

    private List<GeneroTmdb> genres;

    @SerializedName("release_dates")
    private FechasEstreno fechasEstreno;

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return title == null ? "Sin título" : title;
    }

    public String getSinopsis() {
        return (overview == null || overview.isBlank()) ? "Sin sinopsis disponible." : overview;
    }

    public int getDuracion() {
        return runtime == null ? 0 : runtime;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getFechaEstreno() {
        return fechaEstreno;
    }

    public List<GeneroTmdb> getGeneros() {
        return genres == null ? List.of() : genres;
    }

    /** Los géneros separados por coma, listos para mostrarse o guardarse. */
    public String getGenerosTexto() {
        return getGeneros().stream()
                .map(GeneroTmdb::getNombre)
                .collect(Collectors.joining(", "));
    }

    /** Busca la clasificación (A, B, B15, C, D...) que TMDB tiene para México. */
    public String getClasificacion() {
        if (fechasEstreno != null && fechasEstreno.results != null) {
            for (PaisFechas pais : fechasEstreno.results) {
                if (!"MX".equals(pais.pais) || pais.fechas == null) {
                    continue;
                }
                for (FechaClasificacion fecha : pais.fechas) {
                    if (fecha.certificacion != null && !fecha.certificacion.isBlank()) {
                        return fecha.certificacion;
                    }
                }
            }
        }
        return adult ? "C" : "N/D";
    }

    // Clases internas solo para que Gson pueda leer la parte de release_dates
    private static class FechasEstreno {
        private List<PaisFechas> results;
    }

    private static class PaisFechas {
        @SerializedName("iso_3166_1")
        private String pais;

        @SerializedName("release_dates")
        private List<FechaClasificacion> fechas;
    }

    private static class FechaClasificacion {
        @SerializedName("certification")
        private String certificacion;
    }
}
