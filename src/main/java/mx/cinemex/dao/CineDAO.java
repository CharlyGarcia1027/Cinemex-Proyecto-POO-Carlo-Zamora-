package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Cine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CineDAO {

    private static final String SELECT = "SELECT " + Mapeadores.COLUMNAS_CINE + " FROM cine ci ";

    public void insertar(Cine cine) {
        String sql = "INSERT INTO cine (nombre, direccion, ciudad) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cine.getNombre());
            ps.setString(2, cine.getDireccion());
            ps.setString(3, cine.getCiudad());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cine.setIdCine(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo guardar el cine.", e);
        }
    }

    public void actualizar(Cine cine) {
        String sql = "UPDATE cine SET nombre = ?, direccion = ?, ciudad = ? WHERE id_cine = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cine.getNombre());
            ps.setString(2, cine.getDireccion());
            ps.setString(3, cine.getCiudad());
            ps.setInt(4, cine.getIdCine());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("No se pudo actualizar el cine.", e);
        }
    }

    public void eliminar(int idCine) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM cine WHERE id_cine = ?")) {
            ps.setInt(1, idCine);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresSql.esLlaveForanea(e)) {
                throw new ReglaNegocioException("No se puede eliminar el cine porque sus salas tienen funciones programadas.");
            }
            throw new DatosException("No se pudo eliminar el cine.", e);
        }
    }

    public List<Cine> listar() {
        List<Cine> cines = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY ci.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cines.add(Mapeadores.cine(rs));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar los cines.", e);
        }
        return cines;
    }
}
