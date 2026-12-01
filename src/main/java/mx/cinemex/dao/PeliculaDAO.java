package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Pelicula;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PeliculaDAO {

    private static final String SELECT = "SELECT " + Mapeadores.COLUMNAS_PELICULA + " FROM pelicula pe ";

    public void insertar(Pelicula pelicula) {
        String sql = "INSERT INTO pelicula (tmdb_id, nombre, sinopsis, duracion, clasificacion, genero, "
                + "poster_path, disponible) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pelicula.getTmdbId());
            ps.setString(2, pelicula.getNombre());
            ps.setString(3, pelicula.getSinopsis());
            ps.setInt(4, pelicula.getDuracion());
            ps.setString(5, pelicula.getClasificacion());
            ps.setString(6, pelicula.getGenero());
            ps.setString(7, pelicula.getPosterPath());
            ps.setBoolean(8, pelicula.isDisponible());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    pelicula.setIdPelicula(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (ErroresSql.esDuplicado(e)) {
                throw new ReglaNegocioException("Esa película ya está importada en la cartelera.");
            }
            throw new DatosException("No se pudo guardar la película.", e);
        }
    }

    public void actualizar(Pelicula pelicula) {
        String sql = "UPDATE pelicula SET nombre = ?, sinopsis = ?, duracion = ?, clasificacion = ?, "
                + "genero = ?, disponible = ? WHERE id_pelicula = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pelicula.getNombre());
            ps.setString(2, pelicula.getSinopsis());
            ps.setInt(3, pelicula.getDuracion());
            ps.setString(4, pelicula.getClasificacion());
            ps.setString(5, pelicula.getGenero());
            ps.setBoolean(6, pelicula.isDisponible());
            ps.setInt(7, pelicula.getIdPelicula());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("No se pudo actualizar la película.", e);
        }
    }

    public void eliminar(int idPelicula) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelicula WHERE id_pelicula = ?")) {
            ps.setInt(1, idPelicula);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresSql.esLlaveForanea(e)) {
                throw new ReglaNegocioException("No se puede eliminar: la película ya tiene funciones. "
                        + "Mejor desactívala para conservar el historial.");
            }
            throw new DatosException("No se pudo eliminar la película.", e);
        }
    }

    public List<Pelicula> listarTodas() {
        return consultar("ORDER BY pe.nombre");
    }

    public List<Pelicula> listarDisponibles() {
        return consultar("WHERE pe.disponible = TRUE ORDER BY pe.nombre");
    }

    public List<Pelicula> buscarPorNombre(String texto) {
        return consultar("WHERE pe.disponible = TRUE AND pe.nombre LIKE ? ORDER BY pe.nombre", "%" + texto + "%");
    }

    public Optional<Pelicula> buscarPorTmdbId(int tmdbId) {
        List<Pelicula> encontradas = consultar("WHERE pe.tmdb_id = ?", tmdbId);
        return encontradas.isEmpty() ? Optional.empty() : Optional.of(encontradas.get(0));
    }

    // Arma el SELECT común y le pega el WHERE/ORDER BY que se le pase
    private List<Pelicula> consultar(String condiciones, Object... parametros) {
        List<Pelicula> peliculas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + condiciones)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    peliculas.add(Mapeadores.pelicula(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar las películas.", e);
        }
        return peliculas;
    }
}
