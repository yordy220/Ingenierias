package com.uniajc.logistics.exception;

/**
 * Se lanza cuando una operacion administrativa o de configuracion (cambio de envio,
 * descuento, direccion o undo) no esta permitida en el estado actual del pedido.
 */
public class OperacionNoPermitidaException extends DominioException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
