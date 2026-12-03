package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

/**
 * Clase base abstracta para los eslabones de la cadena de validacion.
 * Si el eslabon actual rechaza el pedido, detiene el flujo inmediatamente.
 */
public abstract class ValidadorBase implements ValidadorPedido {

    private ValidadorPedido siguiente;

    @Override
    public ValidadorPedido establecerSiguiente(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    @Override
    public final ResultadoValidacion validar(Pedido pedido) {
        ResultadoValidacion resultadoActual = ejecutarValidacion(pedido);
        if (!resultadoActual.esAprobado()) {
            return resultadoActual;
        }
        if (siguiente != null) {
            return siguiente.validar(pedido);
        }
        return ResultadoValidacion.aprobado();
    }

    protected abstract ResultadoValidacion ejecutarValidacion(Pedido pedido);
}
