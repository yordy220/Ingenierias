package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

/**
 * Rechaza pedidos cuyo monto supere un umbral sospechoso cuando el cliente no tiene historial previo.
 */
public class ValidadorFraude extends ValidadorBase {

    private final double umbralSospechoso;

    public ValidadorFraude(double umbralSospechoso) {
        if (umbralSospechoso <= 0) {
            throw new IllegalArgumentException("El umbral de fraude debe ser mayor a cero.");
        }
        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected ResultadoValidacion ejecutarValidacion(Pedido pedido) {
        boolean sinHistorial = !pedido.getCliente().tieneHistorialPrevio();
        double montoPedido = pedido.getSubtotalProductos();
        if (sinHistorial && montoPedido > umbralSospechoso) {
            String motivo = String.format(
                    "Posible fraude: monto %.2f supera el umbral %.2f para cliente '%s' sin historial previo.",
                    montoPedido, umbralSospechoso, pedido.getCliente().getNombre()
            );
            return ResultadoValidacion.rechazado(getClass().getSimpleName(), motivo);
        }
        return ResultadoValidacion.aprobado();
    }
}
