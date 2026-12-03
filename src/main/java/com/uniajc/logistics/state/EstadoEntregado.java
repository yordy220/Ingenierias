package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.OperacionNoPermitidaException;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

/**
 * Estado terminal del ciclo de vida. No admite transiciones ni modificaciones.
 */
public class EstadoEntregado extends EstadoPedidoBase {

    private static final String MENSAJE_TERMINAL =
            "El estado Entregado es terminal y no admite transiciones ni modificaciones.";

    @Override
    public String getNombre() {
        return "Entregado";
    }

    @Override
    public void pagar(Pedido pedido) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio nuevaEstrategia) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void aplicarDescuento(Pedido pedido, double porcentajeDescuento) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }

    @Override
    public void cambiarDireccion(Pedido pedido, Direccion nuevaDireccion) {
        throw new OperacionNoPermitidaException(MENSAJE_TERMINAL);
    }
}
