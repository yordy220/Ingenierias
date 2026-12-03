package com.uniajc.logistics.state;

import com.uniajc.logistics.model.Pedido;

/**
 * Estado despachado en transito. Unicamente permite pasar a Entregado.
 * Cualquier intento de cancelacion o modificacion administrativa lanza excepcion controlada.
 */
public class EstadoEnviado extends EstadoPedidoBase {

    @Override
    public String getNombre() {
        return "Enviado";
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.transicionarA(new EstadoEntregado());
    }
}
