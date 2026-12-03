package com.uniajc.logistics.model;

import java.util.Objects;

/**
 * Linea de detalle de un pedido: vincula un producto con la cantidad solicitada.
 */
public class ItemPedido {

    private final Producto producto;
    private final int cantidad;

    public ItemPedido(Producto producto, int cantidad) {
        this.producto = Objects.requireNonNull(producto, "El producto es obligatorio");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad solicitada debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return producto.getPrecioUnitario() * cantidad;
    }

    public double getPesoTotalKg() {
        return producto.getPesoKg() * cantidad;
    }
}
