package com.uniajc.logistics.state;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;

/**
 * Estado posterior al pago confirmado. Permite pasar a EnPreparacion,
 * cancelar o ejecutar/deshacer comandos administrativos antes del envio.
 * No permite cambiar la estrategia de envio.
 */
public class EstadoPagado extends EstadoPedidoBase {

    @Override
    public String getNombre() {
        return "Pagado";
    }

    @Override
    public void preparar(Pedido pedido) {
        pedido.transicionarA(new EstadoEnPreparacion());
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.transicionarA(new EstadoCancelado());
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
