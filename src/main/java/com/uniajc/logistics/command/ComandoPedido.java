package com.uniajc.logistics.command;

/**
 * Contrato del patron Command para operaciones administrativas reversibles sobre un pedido.
 */
public interface ComandoPedido {

    void ejecutar();

    void undo();

    String getDescripcion();
}
