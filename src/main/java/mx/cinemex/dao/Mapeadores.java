package mx.cinemex.dao;

import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Cine;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pelicula;
import mx.cinemex.modelo.Sala;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Convierte filas de ResultSet en objetos del modelo. Las consultas usan siempre los mismos
 * alias de columna (definidos aquí) para poder reutilizar estos métodos en todos los DAO.
 */
final class Mapeadores {

    static final String COLUMNAS_PELICULA =
            "pe.id_pelicula, pe.tmdb_id, pe.nombre AS nombre_pelicula, pe.sinopsis, pe.duracion, "
                    + "pe.clasificacion, pe.genero, pe.poster_path, pe.disponible AS pelicula_disponible";

    static final String COLUMNAS_CINE =
            "ci.id_cine, ci.nombre AS nombre_cine, ci.direccion, ci.ciudad";

    static final String COLUMNAS_SALA =
            "s.id_sala, s.nombre AS nombre_sala, s.capacidad, s.tipo_sala";

    static final String COLUMNAS_FUNCION =
            "f.id_funcion, f.fecha_hora, f.precio AS precio_funcion, f.disponible AS funcion_disponible";

    static final String UNION_FUNCION =
            " FROM funcion f"
                    + " JOIN pelicula pe ON pe.id_pelicula = f.id_pelicula"
                    + " JOIN sala s ON s.id_sala = f.id_sala"
                    + " JOIN cine ci ON ci.id_cine = s.id_cine ";

    private Mapeadores() {
    }

    static Pelicula pelicula(ResultSet rs) throws SQLException {
        return new Pelicula(
                rs.getInt("id_pelicula"),
                rs.getInt("tmdb_id"),
                rs.getString("nombre_pelicula"),
                rs.getString("sinopsis"),
                rs.getInt("duracion"),
                rs.getString("clasificacion"),
                rs.getString("genero"),
                rs.getString("poster_path"),
                rs.getBoolean("pelicula_disponible"));
    }

    static Cine cine(ResultSet rs) throws SQLException {
        return new Cine(
                rs.getInt("id_cine"),
                rs.getString("nombre_cine"),
                rs.getString("direccion"),
                rs.getString("ciudad"));
    }

    /** La sala sale con su cine asignado, pero sin la lista de asientos cargada. */
    static Sala sala(ResultSet rs) throws SQLException {
        Sala sala = new Sala(
                rs.getInt("id_sala"),
                rs.getString("nombre_sala"),
                rs.getInt("capacidad"),
                rs.getString("tipo_sala"));
        sala.setCine(cine(rs));
        return sala;
    }

    static Asiento asiento(ResultSet rs) throws SQLException {
        return new Asiento(
                rs.getInt("id_asiento"),
                rs.getString("fila"),
                rs.getInt("numero"),
                rs.getString("tipo"));
    }

    static Funcion funcion(ResultSet rs) throws SQLException {
        return new Funcion(
                rs.getInt("id_funcion"),
                pelicula(rs),
                sala(rs),
                rs.getTimestamp("fecha_hora").toLocalDateTime(),
                rs.getDouble("precio_funcion"),
                rs.getBoolean("funcion_disponible"));
    }
}
