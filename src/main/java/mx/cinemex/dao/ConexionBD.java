package mx.cinemex.dao;

import mx.cinemex.util.Configuracion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre las conexiones a MySQL con los datos de config.properties. */
public final class ConexionBD {

    private ConexionBD() {
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                Configuracion.obtener("db.url"),
                Configuracion.obtener("db.usuario"),
                Configuracion.obtener("db.contrasena"));
    }
}
