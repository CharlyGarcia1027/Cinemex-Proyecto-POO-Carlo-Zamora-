package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Boleto;
import mx.cinemex.modelo.Compra;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pago;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CompraDAO {

    /**
     * Guarda compra, pago y boletos dentro de una transacción. Si dos clientes intentan comprar
     * el mismo asiento a la vez, la llave única (id_funcion, id_asiento) hace fallar al segundo
     * y todo se revierte (RN02, RNF04).
     */
    public void guardar(Compra compra, int idCliente) {
        String sqlCompra = "INSERT INTO compra (id_cliente, fecha, total, estado) VALUES (?, ?, ?, ?)";
        String sqlPago = "INSERT INTO pago (id_compra, monto, estado, fecha) VALUES (?, ?, ?, ?)";
        String sqlBoleto = "INSERT INTO boleto (id_compra, id_funcion, id_asiento, precio, estado, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCliente);
                    ps.setTimestamp(2, Timestamp.valueOf(compra.getFecha()));
                    ps.setDouble(3, compra.getTotal());
                    ps.setString(4, compra.getEstado());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        compra.setIdCompra(claves.getInt(1));
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS)) {
                    Pago pago = compra.getPago();
                    ps.setInt(1, compra.getIdCompra());
                    ps.setDouble(2, pago.getMonto());
                    ps.setString(3, pago.getEstado());
                    ps.setTimestamp(4, Timestamp.valueOf(pago.getFecha()));
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        pago.setIdPago(claves.getInt(1));
                    }
                }

                for (Boleto boleto : compra.getBoletos()) {
                    try (PreparedStatement ps = con.prepareStatement(sqlBoleto, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, compra.getIdCompra());
                        ps.setInt(2, boleto.getFuncion().getIdFuncion());
                        ps.setInt(3, boleto.getAsiento().getIdAsiento());
                        ps.setDouble(4, boleto.getPrecio());
                        ps.setString(5, boleto.getEstado());
                        ps.setString(6, boleto.getCodigo());
                        ps.executeUpdate();
                        try (ResultSet claves = ps.getGeneratedKeys()) {
                            claves.next();
                            boleto.setIdBoleto(claves.getInt(1));
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (ErroresSql.esDuplicado(e)) {
                throw new ReglaNegocioException("Alguno de los asientos acaba de ser vendido a otro cliente. "
                        + "Elige otros lugares e intenta de nuevo.");
            }
            throw new DatosException("No se pudo registrar la compra.", e);
        }
    }

    /** Ids de los asientos que ya tienen boleto para esa función. */
    public Set<Integer> obtenerIdsAsientosVendidos(int idFuncion) {
        Set<Integer> vendidos = new HashSet<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT id_asiento FROM boleto WHERE id_funcion = ?")) {
            ps.setInt(1, idFuncion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vendidos.add(rs.getInt("id_asiento"));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron consultar los asientos vendidos.", e);
        }
        return vendidos;
    }

    /** Historial de compras de un cliente, de la más reciente a la más antigua, con sus boletos. */
    public List<Compra> listarPorCliente(int idCliente) {
        String sql = "SELECT c.id_compra, c.fecha AS fecha_compra, c.total, c.estado AS estado_compra, "
                + "pg.id_pago, pg.monto, pg.estado AS estado_pago, pg.fecha AS fecha_pago, "
                + "b.id_boleto, b.precio AS precio_boleto, b.estado AS estado_boleto, b.codigo, "
                + "a.id_asiento, a.fila, a.numero, a.tipo, "
                + Mapeadores.COLUMNAS_FUNCION + ", " + Mapeadores.COLUMNAS_SALA + ", "
                + Mapeadores.COLUMNAS_CINE + ", " + Mapeadores.COLUMNAS_PELICULA + " "
                + "FROM compra c "
                + "JOIN pago pg ON pg.id_compra = c.id_compra "
                + "JOIN boleto b ON b.id_compra = c.id_compra "
                + "JOIN asiento a ON a.id_asiento = b.id_asiento "
                + "JOIN funcion f ON f.id_funcion = b.id_funcion "
                + "JOIN pelicula pe ON pe.id_pelicula = f.id_pelicula "
                + "JOIN sala s ON s.id_sala = f.id_sala "
                + "JOIN cine ci ON ci.id_cine = s.id_cine "
                + "WHERE c.id_cliente = ? "
                + "ORDER BY c.fecha DESC, c.id_compra DESC, b.id_boleto";

        // Cada fila trae un boleto; las filas de una misma compra se agrupan en un solo objeto Compra
        Map<Integer, Compra> compras = new LinkedHashMap<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idCompra = rs.getInt("id_compra");
                    Compra compra = compras.get(idCompra);
                    if (compra == null) {
                        compra = new Compra(idCompra, rs.getTimestamp("fecha_compra").toLocalDateTime(),
                                rs.getDouble("total"), rs.getString("estado_compra"));
                        compra.setPago(new Pago(rs.getInt("id_pago"), rs.getDouble("monto"),
                                rs.getString("estado_pago"), rs.getTimestamp("fecha_pago").toLocalDateTime()));
                        compras.put(idCompra, compra);
                    }
                    Funcion funcion = Mapeadores.funcion(rs);
                    Asiento asiento = Mapeadores.asiento(rs);
                    compra.agregarBoleto(new Boleto(rs.getInt("id_boleto"), rs.getDouble("precio_boleto"),
                            rs.getString("estado_boleto"), rs.getString("codigo"), funcion, asiento));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo consultar el historial de compras.", e);
        }
        return new ArrayList<>(compras.values());
    }
}
