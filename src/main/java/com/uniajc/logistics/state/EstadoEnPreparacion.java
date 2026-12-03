package com.uniajc.logistics.state;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;

/**
 * Estado en alistamiento de bodega. Permite enviar, cancelar o ejecutar/deshacer
 * comandos administrativos antes de ser despachado.
 */
public class EstadoEnPreparacion extends EstadoPedidoBase {

    @Override
    public String getNombre() {
        return "EnPreparacion";
    }

    @Override
    public void enviar(Pedido pedido) {
        pedido.transicionarA(new EstadoEnviado());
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
