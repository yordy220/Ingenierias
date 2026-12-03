package com.uniajc.logistics.exception;

/**
 * Excepcion controlada cuando se intenta cancelar un pedido que ya fue enviado o finalizado.
 */
public class CancelacionNoPermitidaException extends DominioException {

    public CancelacionNoPermitidaException(String estadoActual) {
        super(String.format(
                "Cancelacion no permitida: un pedido en estado '%s' no puede ser cancelado.",
                estadoActual
        ));
    }
}
