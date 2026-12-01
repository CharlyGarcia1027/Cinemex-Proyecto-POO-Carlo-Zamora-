package mx.cinemex.modelo;

import java.time.LocalDateTime;

/**
 * Pago simulado: no se conecta a ningún banco ni se guarda el número de tarjeta.
 * Reglas de la simulación: la tarjeta debe tener 16 dígitos y pasar el algoritmo de Luhn;
 * además, las tarjetas que terminan en 0002 siempre se rechazan (para poder probar el rechazo).
 */
public class Pago {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADO = "APROBADO";
    public static final String RECHAZADO = "RECHAZADO";

    private int idPago;
    private double monto;
    private String estado;
    private LocalDateTime fecha;

    public Pago(double monto) {
        this.monto = monto;
        this.estado = PENDIENTE;
        this.fecha = LocalDateTime.now();
    }

    public Pago(int idPago, double monto, String estado, LocalDateTime fecha) {
        this.idPago = idPago;
        this.monto = monto;
        this.estado = estado;
        this.fecha = fecha;
    }

    public boolean procesarPago(String numeroTarjeta) {
        String digitos = numeroTarjeta == null ? "" : numeroTarjeta.replaceAll("[\\s-]", "");
        boolean aprobado = monto > 0
                && digitos.matches("\\d{16}")
                && pasaLuhn(digitos)
                && !digitos.endsWith("0002");
        estado = aprobado ? APROBADO : RECHAZADO;
        fecha = LocalDateTime.now();
        return aprobado;
    }

    public String consultarEstado() {
        return estado;
    }

    public boolean estaAprobado() {
        return APROBADO.equals(estado);
    }

    // Algoritmo de Luhn: es el que usan las tarjetas reales para detectar errores de captura
    private static boolean pasaLuhn(String digitos) {
        int suma = 0;
        boolean duplicar = false;
        for (int i = digitos.length() - 1; i >= 0; i--) {
            int digito = digitos.charAt(i) - '0';
            if (duplicar) {
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public double getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
