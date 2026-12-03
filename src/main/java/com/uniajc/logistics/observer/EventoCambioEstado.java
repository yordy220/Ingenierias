package com.uniajc.logistics.observer;

import com.uniajc.logistics.state.EstadoPedido;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Evento inmutable emitido cada vez que un pedido realiza una transicion exitosa de estado.
 */
public final class EventoCambioEstado {

    private final String pedidoId;
    private final String clienteEmail;
    private final String estadoAnterior;
    private final String estadoNuevo;
    private final Class<? extends EstadoPedido> tipoEstadoNuevo;
    private final LocalDateTime marcaTiempo;

    public EventoCambioEstado(String pedidoId,
                              String clienteEmail,
                              String estadoAnterior,
                              String estadoNuevo,
                              Class<? extends EstadoPedido> tipoEstadoNuevo,
                              LocalDateTime marcaTiempo) {
        this.pedidoId = Objects.requireNonNull(pedidoId, "El id del pedido es obligatorio");
        this.clienteEmail = Objects.requireNonNull(clienteEmail, "El email del cliente es obligatorio");
        this.estadoAnterior = Objects.requireNonNull(estadoAnterior, "El estado anterior es obligatorio");
        this.estadoNuevo = Objects.requireNonNull(estadoNuevo, "El estado nuevo es obligatorio");
        this.tipoEstadoNuevo = Objects.requireNonNull(tipoEstadoNuevo, "El tipo de estado nuevo es obligatorio");
        this.marcaTiempo = Objects.requireNonNull(marcaTiempo, "La marca de tiempo es obligatoria");
    }

    public String getPedidoId() {
        return pedidoId;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public Class<? extends EstadoPedido> getTipoEstadoNuevo() {
        return tipoEstadoNuevo;
    }

    public LocalDateTime getMarcaTiempo() {
        return marcaTiempo;
    }
}
