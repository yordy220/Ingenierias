package com.uniajc.logistics.state;

/**
 * Estado terminal de un pedido cancelado. No admite mas transiciones ni modificaciones.
 */
public class EstadoCancelado extends EstadoPedidoBase {

    @Override
    public String getNombre() {
        return "Cancelado";
    }
}
