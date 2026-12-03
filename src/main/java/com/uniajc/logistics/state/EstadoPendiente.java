package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.TransicionInvalidaException;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

/**
 * Estado inicial del pedido. Permite cambiar estrategia de envio,
 * aplicar comandos administrativos, pagar o cancelar.
 */
public class EstadoPendiente extends EstadoPedidoBase {

    @Override
    public String getNombre() {
        return "Pendiente";
    }

    @Override
    public void pagar(Pedido pedido) {
        pedido.transicionarA(new EstadoPagado());
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new TransicionInvalidaException(
                "Un pedido no puede pasar a EnPreparacion si no esta en estado Pagado (estado actual: Pendiente)."
        );
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.transicionarA(new EstadoCancelado());
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio nuevaEstrategia) {
        pedido.asignarEstrategiaInterna(nuevaEstrategia);
    }

    @Override
    public void aplicarDescuento(Pedido pedido, double porcentajeDescuento) {
        pedido.asignarPorcentajeDescuentoInterno(porcentajeDescuento);
    }

    @Override
    public void cambiarDireccion(Pedido pedido, Direccion nuevaDireccion) {
        pedido.asignarDireccionInterna(nuevaDireccion);
    }
}
