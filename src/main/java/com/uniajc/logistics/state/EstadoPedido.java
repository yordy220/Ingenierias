package com.uniajc.logistics.state;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

/**
 * Contrato del patron State para el ciclo de vida del pedido.
 * Cada estado encapsula sus propias transiciones y permisos operativos,
 * eliminando condicionales (if/else o switch) sobre el estado actual.
 */
public interface EstadoPedido {

    String getNombre();

    void pagar(Pedido pedido);

    void preparar(Pedido pedido);

    void enviar(Pedido pedido);

    void entregar(Pedido pedido);

    void cancelar(Pedido pedido);

    void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio nuevaEstrategia);

    void aplicarDescuento(Pedido pedido, double porcentajeDescuento);

    void cambiarDireccion(Pedido pedido, Direccion nuevaDireccion);
}
