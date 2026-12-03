package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

import java.util.Objects;

/**
 * Comando administrativo reversible para aplicar un porcentaje de descuento a un pedido.
 * La restriccion de no modificar ni revertir despues de Enviado se delega al estado del pedido.
 */
public class AplicarDescuentoCommand implements ComandoPedido {

    private final Pedido pedido;
    private final double nuevoPorcentajeDescuento;
    private double porcentajeAnterior;
    private boolean ejecutado;

    public AplicarDescuentoCommand(Pedido pedido, double nuevoPorcentajeDescuento) {
        this.pedido = Objects.requireNonNull(pedido, "El pedido es obligatorio");
        this.nuevoPorcentajeDescuento = nuevoPorcentajeDescuento;
    }

    @Override
    public void ejecutar() {
        double previo = pedido.getPorcentajeDescuento();
        pedido.aplicarDescuento(nuevoPorcentajeDescuento);
        this.porcentajeAnterior = previo;
        this.ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new IllegalStateException("No se puede deshacer un comando que no ha sido ejecutado.");
        }
        pedido.aplicarDescuento(porcentajeAnterior);
        this.ejecutado = false;
    }

    @Override
    public String getDescripcion() {
        return String.format("Aplicar descuento de %.2f%% al pedido %s", nuevoPorcentajeDescuento, pedido.getId());
    }
}
