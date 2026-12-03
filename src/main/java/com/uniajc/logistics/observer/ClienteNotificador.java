package com.uniajc.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suscriptor independiente que simula el envio de correo o mensaje push al cliente
 * cada vez que el pedido cambia de estado.
 */
public class ClienteNotificador implements PedidoObserver {

    private final List<String> notificacionesEnviadas = new ArrayList<>();

    @Override
    public void actualizar(EventoCambioEstado evento) {
        String mensaje = String.format(
                "[EMAIL/PUSH -> %s] Su pedido %s cambio de '%s' a '%s'.",
                evento.getClienteEmail(),
                evento.getPedidoId(),
                evento.getEstadoAnterior(),
                evento.getEstadoNuevo()
        );
        notificacionesEnviadas.add(mensaje);
    }

    public List<String> getNotificacionesEnviadas() {
        return Collections.unmodifiableList(notificacionesEnviadas);
    }
}
