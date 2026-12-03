package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

/**
 * Contrato del patron Chain of Responsibility para el pipeline de validacion de pedidos.
 */
public interface ValidadorPedido {

    /**
     * Enlaza el siguiente validador en la cadena y lo retorna para facilitar configuracion fluida.
     */
    ValidadorPedido establecerSiguiente(ValidadorPedido siguiente);

    /**
     * Valida el pedido en este eslabon y, si es aprobado, delega al siguiente eslabon.
     */
    ResultadoValidacion validar(Pedido pedido);
}
