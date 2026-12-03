package com.uniajc.logistics.exception;

/**
 * Excepcion base para todas las reglas de negocio del dominio UNIAJC Logistics.
 */
public class DominioException extends RuntimeException {

    public DominioException(String mensaje) {
        super(mensaje);
    }
}
