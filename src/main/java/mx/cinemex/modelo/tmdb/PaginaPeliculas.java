package mx.cinemex.modelo.tmdb;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Una página de resultados de TMDB. Cada página trae máximo 20 películas. */
public class PaginaPeliculas {

    // TMDB solo permite consultar hasta la página 500
    private static final int PAGINAS_MAXIMAS = 500;

    private int page;
    private List<PeliculaTmdb> results;

    @SerializedName("total_pages")
    private int totalPaginas;

    @SerializedName("total_results")
    private int totalResultados;

    public int getPagina() {
        return page;
    }

    public List<PeliculaTmdb> getResultados() {
        return results == null ? List.of() : results;
    }

    public int getTotalPaginas() {
        return Math.min(totalPaginas, PAGINAS_MAXIMAS);
    }

    public int getTotalResultados() {
        return totalResultados;
    }
}
