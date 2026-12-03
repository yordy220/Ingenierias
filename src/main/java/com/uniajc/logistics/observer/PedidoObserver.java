package com.uniajc.logistics.observer;

/**
 * Contrato del patron Observer para los suscriptores de cambios de estado de un pedido.
 */
@FunctionalInterface
public interface PedidoObserver {

    void actualizar(EventoCambioEstado evento);
}
