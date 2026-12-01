package mx.cinemex.tmdb;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import mx.cinemex.excepcion.ConfiguracionException;
import mx.cinemex.excepcion.TmdbException;
import mx.cinemex.modelo.tmdb.DetallePelicula;
import mx.cinemex.modelo.tmdb.GeneroTmdb;
import mx.cinemex.modelo.tmdb.PaginaPeliculas;
import mx.cinemex.util.Configuracion;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cliente de la API de The Movie Database. Hace las peticiones con HttpClient y
 * convierte el JSON a objetos del modelo con Gson, así el JSON no llega a las vistas.
 * Todos los errores salen como TmdbException con un mensaje que se puede mostrar tal cual.
 */
public class TmdbCliente {

    public static final String URL_IMAGEN = "https://image.tmdb.org/t/p/w500";

    private static final String URL_BASE = "https://api.themoviedb.org";
    private static final String IDIOMA = "es-MX";
    private static final String REGION = "MX";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final Gson gson = new Gson();

    public PaginaPeliculas obtenerPopulares(int pagina) {
        return pedir("/3/movie/popular", parametrosLista(pagina, false), PaginaPeliculas.class);
    }

    public PaginaPeliculas obtenerEnCartelera(int pagina) {
        return pedir("/3/movie/now_playing", parametrosLista(pagina, true), PaginaPeliculas.class);
    }

    public PaginaPeliculas obtenerProximosEstrenos(int pagina) {
        return pedir("/3/movie/upcoming", parametrosLista(pagina, true), PaginaPeliculas.class);
    }

    public PaginaPeliculas buscarPelicula(String titulo, int pagina) {
        Map<String, String> parametros = parametrosLista(pagina, false);
        parametros.put("query", titulo);
        parametros.put("include_adult", "false");
        return pedir("/3/search/movie", parametros, PaginaPeliculas.class);
    }

    public DetallePelicula obtenerDetalle(int idPelicula) {
        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("language", IDIOMA);
        // Con esto TMDB manda también las clasificaciones por país en la misma respuesta
        parametros.put("append_to_response", "release_dates");
        return pedir("/3/movie/" + idPelicula, parametros, DetallePelicula.class);
    }

    public List<GeneroTmdb> obtenerGeneros() {
        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("language", IDIOMA);
        RespuestaGeneros respuesta = pedir("/3/genre/movie/list", parametros, RespuestaGeneros.class);
        return respuesta.generos == null ? List.of() : respuesta.generos;
    }

    private Map<String, String> parametrosLista(int pagina, boolean conRegion) {
        Map<String, String> parametros = new LinkedHashMap<>();
        parametros.put("language", IDIOMA);
        parametros.put("page", String.valueOf(pagina));
        if (conRegion) {
            parametros.put("region", REGION);
        }
        return parametros;
    }

    private <T> T pedir(String ruta, Map<String, String> parametros, Class<T> tipo) {
        HttpRequest peticion = construirPeticion(ruta, parametros);
        try {
            HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
            revisarEstado(respuesta.statusCode());
            T resultado = gson.fromJson(respuesta.body(), tipo);
            if (resultado == null) {
                throw new TmdbException("TMDB respondió sin información.");
            }
            return resultado;
        } catch (HttpTimeoutException e) {
            throw new TmdbException("TMDB tardó demasiado en responder. Intenta de nuevo.", e);
        } catch (IOException e) {
            throw new TmdbException("No se pudo conectar con TMDB. Revisa tu conexión a internet.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TmdbException("La consulta a TMDB fue cancelada.", e);
        } catch (JsonSyntaxException e) {
            throw new TmdbException("TMDB mandó una respuesta que no se pudo leer.", e);
        }
    }

    private HttpRequest construirPeticion(String ruta, Map<String, String> parametros) {
        String token = Configuracion.obtenerOpcional("tmdb.token");
        String apiKey = Configuracion.obtenerOpcional("tmdb.api_key");
        if (token == null && apiKey == null) {
            throw new ConfiguracionException("No hay llave de TMDB. Llena tmdb.token o tmdb.api_key en config.properties.");
        }

        Map<String, String> todos = new LinkedHashMap<>(parametros);
        if (token == null) {
            todos.put("api_key", apiKey);
        }

        StringBuilder url = new StringBuilder(URL_BASE).append(ruta).append('?');
        todos.forEach((clave, valor) -> url.append(clave).append('=')
                .append(URLEncoder.encode(valor, StandardCharsets.UTF_8)).append('&'));

        HttpRequest.Builder constructor = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (token != null) {
            constructor.header("Authorization", "Bearer " + token);
        }
        return constructor.GET().build();
    }

    private void revisarEstado(int codigo) {
        if (codigo == 200) {
            return;
        }
        switch (codigo) {
            case 401 -> throw new TmdbException("La llave de TMDB no es válida. Revisa config.properties.");
            case 404 -> throw new TmdbException("TMDB no encontró lo que se pidió.");
            case 429 -> throw new TmdbException("Se hicieron demasiadas peticiones a TMDB. Espera un momento.");
            default -> {
                if (codigo >= 500) {
                    throw new TmdbException("TMDB no está disponible por el momento. Intenta más tarde.");
                }
                throw new TmdbException("TMDB respondió con el código " + codigo + ".");
            }
        }
    }

    // El endpoint de géneros responde { "genres": [ ... ] }
    private static class RespuestaGeneros {
        @SerializedName("genres")
        private List<GeneroTmdb> generos;
    }
}
