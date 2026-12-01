package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.modelo.Asiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AsientoDAO {

    public List<Asiento> listarPorSala(int idSala) {
        String sql = "SELECT id_asiento, fila, numero, tipo FROM asiento WHERE id_sala = ? ORDER BY fila, numero";
        List<Asiento> asientos = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asientos.add(Mapeadores.asiento(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar los asientos.", e);
        }
        return asientos;
    }
}
