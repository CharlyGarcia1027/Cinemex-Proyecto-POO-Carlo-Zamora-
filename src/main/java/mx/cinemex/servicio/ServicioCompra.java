package mx.cinemex.servicio;

import mx.cinemex.dao.AsientoDAO;
import mx.cinemex.dao.CompraDAO;
import mx.cinemex.dao.FuncionDAO;
import mx.cinemex.excepcion.ReglaNegocioException;
import mx.cinemex.modelo.Asiento;
import mx.cinemex.modelo.Boleto;
import mx.cinemex.modelo.Cliente;
import mx.cinemex.modelo.Compra;
import mx.cinemex.modelo.Funcion;
import mx.cinemex.modelo.Pago;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Coordina el proceso de compra: asientos, validaciones, boletos y pago simulado. */
public class ServicioCompra {

    private final CompraDAO compraDAO = new CompraDAO();
    private final AsientoDAO asientoDAO = new AsientoDAO();
    private final FuncionDAO funcionDAO = new FuncionDAO();

    /** Trae los asientos de la sala (si aún no estaban cargados) y cuáles están vendidos. */
    public MapaAsientos consultarMapaAsientos(Funcion funcion) {
        if (funcion.getSala().consultarAsientos().isEmpty()) {
            for (Asiento asiento : asientoDAO.listarPorSala(funcion.getSala().getIdSala())) {
                funcion.getSala().agregarAsiento(asiento);
            }
        }
        Set<Integer> vendidos = compraDAO.obtenerIdsAsientosVendidos(funcion.getIdFuncion());
        return new MapaAsientos(funcion.getSala().consultarAsientos(), vendidos);
    }

    /** RF07 */
    public List<Asiento> consultarAsientosDisponibles(Funcion funcion) {
        MapaAsientos mapa = consultarMapaAsientos(funcion);
        return funcion.consultarAsientosDisponibles(mapa.idsVendidos());
    }

    /**
     * Revisa las reglas antes de vender: que haya asientos elegidos, que la función siga
     * habilitada (RN06) y que ninguno esté vendido ya (RN02, RN08). Se consulta la base de datos
     * en este momento porque pudo cambiar desde que el cliente abrió la pantalla.
     */
    public void validarAsientos(Funcion funcion, List<Asiento> asientos) {
        if (asientos == null || asientos.isEmpty()) {
            throw new ReglaNegocioException("Selecciona al menos un asiento.");
        }

        Funcion actual = funcionDAO.buscarPorId(funcion.getIdFuncion())
                .orElseThrow(() -> new ReglaNegocioException("La función ya no existe."));
        if (!actual.verificarDisponibilidad()) {
            throw new ReglaNegocioException("Esta función ya no está disponible para la venta.");
        }

        Set<Integer> vendidos = compraDAO.obtenerIdsAsientosVendidos(funcion.getIdFuncion());
        for (Asiento asiento : asientos) {
            if (vendidos.contains(asiento.getIdAsiento())) {
                throw new ReglaNegocioException("El asiento " + asiento.getEtiqueta() + " ya fue vendido.");
            }
        }
    }

    /** Arma la compra con un boleto por asiento y su total, pero todavía sin cobrar. */
    public Compra crearCompra(Cliente cliente, Funcion funcion, List<Asiento> asientos) {
        if (cliente == null || cliente.getIdUsuario() <= 0) {
            throw new ReglaNegocioException("Debes iniciar sesión con una cuenta de cliente para comprar.");
        }
        validarAsientos(funcion, asientos);

        Compra compra = new Compra();
        for (Asiento asiento : asientos) {
            Boleto boleto = new Boleto(funcion, asiento);
            boleto.generarBoleto();
            compra.agregarBoleto(boleto);
        }
        compra.setPago(new Pago(compra.getTotal()));
        return compra;
    }

    /**
     * Cobra (simulado) y, si el pago se aprueba, guarda la compra (RN07).
     * Si el pago se rechaza la compra queda como RECHAZADA y no se guarda nada.
     */
    public Compra procesarCompra(Compra compra, Cliente cliente, String numeroTarjeta) {
        if (cliente == null || cliente.getIdUsuario() <= 0) {
            throw new ReglaNegocioException("Debes iniciar sesión con una cuenta de cliente para comprar.");
        }

        // Segunda verificación justo antes de cobrar (paso 5 del diagrama de actividades)
        List<Asiento> asientos = new ArrayList<>();
        for (Boleto boleto : compra.getBoletos()) {
            asientos.add(boleto.getAsiento());
        }
        validarAsientos(compra.getBoletos().get(0).getFuncion(), asientos);

        if (!compra.getPago().procesarPago(numeroTarjeta)) {
            compra.rechazarCompra();
            return compra;
        }

        compra.confirmarCompra();
        compraDAO.guardar(compra, cliente.getIdUsuario());
        cliente.agregarCompra(compra);
        return compra;
    }

    /** RF14: vuelve a leer el historial del cliente desde la base de datos. */
    public List<Compra> cargarHistorial(Cliente cliente) {
        cliente.setHistorialCompras(compraDAO.listarPorCliente(cliente.getIdUsuario()));
        return cliente.consultarCompras();
    }
}
