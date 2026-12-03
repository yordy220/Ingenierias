package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.CancelacionNoPermitidaException;
import com.uniajc.logistics.exception.OperacionNoPermitidaException;
import com.uniajc.logistics.exception.TransicionInvalidaException;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

/**
 * Implementacion base de EstadoPedido que rechaza por defecto cualquier transicion
 * u operacion no permitida mediante excepciones de dominio controladas.
 */
public abstract class EstadoPedidoBase implements EstadoPedido {

    @Override
    public void pagar(Pedido pedido) {
        throw new TransicionInvalidaException(getNombre(), "pagar");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionInvalidaException(getNombre(), "preparar");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new TransicionInvalidaException(getNombre(), "enviar");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new TransicionInvalidaException(getNombre(), "entregar");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new CancelacionNoPermitidaException(getNombre());
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio nuevaEstrategia) {
        throw new OperacionNoPermitidaException(String.format(
                "No se puede cambiar la modalidad de envio en estado '%s'. Solo esta permitido antes de realizar el pago.",
                getNombre()
        ));
    }

    @Override
    public void aplicarDescuento(Pedido pedido, double porcentajeDescuento) {
        throw new OperacionNoPermitidaException(String.format(
                "No se puede aplicar o revertir descuentos cuando el pedido esta en estado '%s'.",
                getNombre()
        ));
    }

    @Override
    public void cambiarDireccion(Pedido pedido, Direccion nuevaDireccion) {
        throw new OperacionNoPermitidaException(String.format(
                "No se puede modificar o revertir la direccion cuando el pedido esta en estado '%s'.",
                getNombre()
        ));
    }
}
