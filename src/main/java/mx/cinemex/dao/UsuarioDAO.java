package mx.cinemex.dao;

import mx.cinemex.excepcion.DatosException;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Administrador;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UsuarioDAO {

    public Optional<Usuario> buscarPorCorreo(String correo) {
        String sql = "SELECT id_usuario, nombre, correo, contrasena, rol FROM usuario WHERE correo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(crearUsuario(rs));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo consultar el usuario.", e);
        }
    }

    public void insertar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nombre, correo, contrasena, rol) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getContrasena());
            ps.setString(4, usuario.getRol());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    usuario.setIdUsuario(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            // El correo es UNIQUE en la tabla, así que dos personas no pueden registrar el mismo
            if (ErroresSql.esDuplicado(e)) {
                throw new ReglaNegocioException("Ya existe una cuenta con ese correo.");
            }
            throw new DatosException("No se pudo registrar el usuario.", e);
        }
    }

    private Usuario crearUsuario(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_usuario");
        String nombre = rs.getString("nombre");
        String correo = rs.getString("correo");
        String contrasena = rs.getString("contrasena");
        if ("ADMINISTRADOR".equals(rs.getString("rol"))) {
            return new Administrador(id, nombre, correo, contrasena);
        }
        return new Cliente(id, nombre, correo, contrasena);
    }
}
