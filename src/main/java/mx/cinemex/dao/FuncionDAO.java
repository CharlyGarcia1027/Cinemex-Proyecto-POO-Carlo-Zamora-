package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Funcion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FuncionDAO {

    private static final String SELECT = "SELECT " + Mapeadores.COLUMNAS_FUNCION + ", "
            + Mapeadores.COLUMNAS_SALA + ", " + Mapeadores.COLUMNAS_CINE + ", "
            + Mapeadores.COLUMNAS_PELICULA + Mapeadores.UNION_FUNCION;

    public void insertar(Funcion funcion) {
        String sql = "INSERT INTO funcion (id_pelicula, id_sala, fecha_hora, precio, disponible) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, funcion.getPelicula().getIdPelicula());
            ps.setInt(2, funcion.getSala().getIdSala());
            ps.setTimestamp(3, Timestamp.valueOf(funcion.getFechaHora()));
            ps.setDouble(4, funcion.getPrecio());
            ps.setBoolean(5, funcion.isDisponible());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    funcion.setIdFuncion(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo guardar la función.", e);
        }
    }

    public void actualizar(Funcion funcion) {
        String sql = "UPDATE funcion SET id_pelicula = ?, id_sala = ?, fecha_hora = ?, precio = ?, "
                + "disponible = ? WHERE id_funcion = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, funcion.getPelicula().getIdPelicula());
            ps.setInt(2, funcion.getSala().getIdSala());
            ps.setTimestamp(3, Timestamp.valueOf(funcion.getFechaHora()));
            ps.setDouble(4, funcion.getPrecio());
            ps.setBoolean(5, funcion.isDisponible());
            ps.setInt(6, funcion.getIdFuncion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("No se pudo actualizar la función.", e);
        }
    }

    public void eliminar(int idFuncion) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM funcion WHERE id_funcion = ?")) {
            ps.setInt(1, idFuncion);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (ErroresSql.esLlaveForanea(e)) {
                throw new ReglaNegocioException("No se puede eliminar una función que ya tiene boletos vendidos. "
                        + "Desactívala para que deje de mostrarse.");
            }
            throw new DatosException("No se pudo eliminar la función.", e);
        }
    }

    public List<Funcion> listarTodas() {
        return consultar("ORDER BY f.fecha_hora DESC");
    }

    public Optional<Funcion> buscarPorId(int idFuncion) {
        List<Funcion> encontradas = consultar("WHERE f.id_funcion = ?", idFuncion);
        return encontradas.isEmpty() ? Optional.empty() : Optional.of(encontradas.get(0));
    }

    /** Funciones habilitadas y que todavía no empiezan, de una película en un cine (RN06, RNF06). */
    public List<Funcion> listarDisponibles(int idPelicula, int idCine) {
        return consultar("WHERE f.id_pelicula = ? AND s.id_cine = ? AND f.disponible = TRUE "
                        + "AND pe.disponible = TRUE AND f.fecha_hora > ? ORDER BY f.fecha_hora",
                idPelicula, idCine, Timestamp.valueOf(LocalDateTime.now()));
    }

    /**
     * Revisa si en esa sala ya hay otra función que se empalme con el horario dado.
     * Se toma la duración de cada película más 20 minutos para limpiar la sala.
     */
    public boolean hayTraslape(int idSala, LocalDateTime inicio, LocalDateTime fin, int idFuncionExcluida) {
        String sql = "SELECT COUNT(*) FROM funcion f JOIN pelicula pe ON pe.id_pelicula = f.id_pelicula "
                + "WHERE f.id_sala = ? AND f.id_funcion <> ? "
                + "AND f.fecha_hora < ? "
                + "AND TIMESTAMPADD(MINUTE, pe.duracion + 20, f.fecha_hora) > ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSala);
            ps.setInt(2, idFuncionExcluida);
            ps.setTimestamp(3, Timestamp.valueOf(fin));
            ps.setTimestamp(4, Timestamp.valueOf(inicio));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo revisar el horario de la sala.", e);
        }
    }

    private List<Funcion> consultar(String condiciones, Object... parametros) {
        List<Funcion> funciones = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SELECT + condiciones)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    funciones.add(Mapeadores.funcion(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar las funciones.", e);
        }
        return funciones;
    }
}
