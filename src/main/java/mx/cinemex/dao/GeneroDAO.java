package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.modelo.tmdb.GeneroTmdb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Guarda el catálogo de géneros de TMDB en la base de datos. */
public class GeneroDAO {

    /** Inserta los géneros nuevos y actualiza el nombre de los que ya existían. */
    public void guardarTodos(List<GeneroTmdb> generos) {
        String sql = "INSERT INTO genero (id_genero, nombre) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (GeneroTmdb genero : generos) {
                ps.setInt(1, genero.getId());
                ps.setString(2, genero.getNombre());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DatosException("No se pudieron guardar los géneros.", e);
        }
    }

    public List<GeneroTmdb> listar() {
        List<GeneroTmdb> generos = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT id_genero, nombre FROM genero ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                generos.add(new GeneroTmdb(rs.getInt("id_genero"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar los géneros.", e);
        }
        return generos;
    }
}
