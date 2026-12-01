package mx.cinemex.modelo;

import mx.cinemex.servicio.ServicioCompra;
import mx.cinemex.util.Seguridad;
import mx.cinemex.util.Validaciones;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Persona registrada que puede comprar boletos y consultar sus compras. */
public class Cliente extends Usuario {

    private final ArrayList<Compra> historialCompras = new ArrayList<>();

    public Cliente(int idUsuario, String nombre, String correo, String contrasena) {
        super(idUsuario, nombre, correo, contrasena);
    }

    @Override
    public String getRol() {
        return "CLIENTE";
    }

    /** Valida la contraseña y guarda su hash. La cuenta se guarda en la BD desde ServicioAutenticacion. */
    public void registrarse(String contrasenaPlana) {
        Validaciones.contrasenaValida(contrasenaPlana);
        setContrasena(Seguridad.encriptar(contrasenaPlana));
    }

    /**
     * Inicia el proceso de compra: valida los asientos y arma la compra con sus boletos.
     * El pago se procesa después con ServicioCompra.procesarCompra().
     */
    public Compra realizarCompra(ServicioCompra servicio, Funcion funcion, List<Asiento> asientos) {
        return servicio.crearCompra(this, funcion, asientos);
    }

    public List<Compra> consultarCompras() {
        return Collections.unmodifiableList(historialCompras);
    }

    public void agregarCompra(Compra compra) {
        historialCompras.add(0, compra);
    }

    /** Reemplaza el historial con lo que haya en la base de datos. */
    public void setHistorialCompras(List<Compra> compras) {
        historialCompras.clear();
        historialCompras.addAll(compras);
    }
}
