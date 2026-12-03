package com.uniajc.logistics.exception;

/**
 * Se lanza cuando se intenta realizar una transicion de estado no permitida
 * segun el ciclo de vida del pedido.
 */
public class TransicionInvalidaException extends DominioException {

    public TransicionInvalidaException(String estadoActual, String accionIntentada) {
        super(String.format(
                "Transicion invalida: no se puede ejecutar '%s' cuando el pedido esta en estado '%s'.",
                accionIntentada, estadoActual
        ));
    }

    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
