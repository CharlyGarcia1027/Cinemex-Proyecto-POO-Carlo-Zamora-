package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Sala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SalaDAO {

    private static final String SELECT = "SELECT " + Mapeadores.COLUMNAS_SALA + ", " + Mapeadores.COLUMNAS_CINE
            + " FROM sala s JOIN cine ci ON ci.id_cine = s.id_cine ";

    /** Guarda la sala y todos sus asientos en una sola transacción: o se guarda todo o nada. */
    public void insertar(Sala sala) {
        String sqlSala = "INSERT INTO sala (id_cine, nombre, capacidad, tipo_sala) VALUES (?, ?, ?, ?)";
        String sqlAsiento = "INSERT INTO asiento (id_sala, fila, numero, tipo) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement psSala = con.prepareStatement(sqlSala, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psAsiento = con.prepareStatement(sqlAsiento)) {

                psSala.setInt(1, sala.getCine().getIdCine());
                psSala.setString(2, sala.getNombre());
                psSala.setInt(3, sala.getCapacidad());
                psSala.setString(4, sala.getTipoSala());
                psSala.executeUpdate();
                try (ResultSet claves = psSala.getGeneratedKeys()) {
                    if (claves.next()) {
                        sala.setIdSala(claves.getInt(1));
                    }
                }

                for (Asiento asiento : sala.consultarAsientos()) {
                    psAsiento.setInt(1, sala.getIdSala());
                    psAsiento.setString(2, asiento.getFila());
                    psAsiento.setInt(3, asiento.getNumero());
                    psAsiento.setString(4, asiento.getTipo());
                    psAsiento.addBatch();
                }
                psAsiento.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (ErroresSql.esDuplicado(e)) {
                throw new ReglaNegocioException("Ya existe una sala con ese nombre en el cine.");
            }
            throw new DatosException("No se pudo guardar la sala.", e);
        }
    }

    public void actualizar(Sala sala) {
        String sql = "UPDATE sala SET nombre = ?, tipo_sala = ? WHERE id_sala = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sala.getNombre());
            ps.setString(2, sala.getTipoSala());
            ps.setInt(3, sala.getIdSala());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresSql.esDuplicado(e)) {
                throw new ReglaNegocioException("Ya existe una sala con ese nombre en el cine.");
            }
            throw new DatosException("No se pudo actualizar la sala.", e);
        }
    }

    public void eliminar(int idSala) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM sala WHERE id_sala = ?")) {
            ps.setInt(1, idSala);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresSql.esLlaveForanea(e)) {
                throw new ReglaNegocioException("No se puede eliminar la sala porque tiene funciones programadas.");
            }
            throw new DatosException("No se pudo eliminar la sala.", e);
        }
    }

    public List<Sala> listarPorCine(int idCine) {
        return consultar("WHERE s.id_cine = ? ORDER BY s.nombre", idCine);
    }

    public List<Sala> listarTodas() {
        return consultar("ORDER BY ci.nombre, s.nombre");
    }

    private List<Sala> consultar(String condiciones, Object... parametros) {
        List<Sala> salas = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + condiciones)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    salas.add(Mapeadores.sala(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar las salas.", e);
        }
        return salas;
    }
}
