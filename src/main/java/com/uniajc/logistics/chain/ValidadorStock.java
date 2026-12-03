package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;

/**
 * Verifica que todos los productos del pedido tengan stock disponible suficiente.
 */
public class ValidadorStock extends ValidadorBase {

    @Override
    protected ResultadoValidacion ejecutarValidacion(Pedido pedido) {
        for (ItemPedido item : pedido.getItems()) {
            Producto producto = item.getProducto();
            if (!producto.tieneStockSuficiente(item.getCantidad())) {
                String motivo = String.format(
                        "Stock insuficiente para '%s' (solicitado: %d, disponible: %d).",
                        producto.getNombre(), item.getCantidad(), producto.getStockDisponible()
                );
                return ResultadoValidacion.rechazado(getClass().getSimpleName(), motivo);
            }
        }
        return ResultadoValidacion.aprobado();
    }
}
