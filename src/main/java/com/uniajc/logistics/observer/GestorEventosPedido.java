package com.uniajc.logistics.observer;

import com.uniajc.logistics.state.EstadoPedido;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Publicador de eventos (Subject) del patron Observer.
 * Soporta suscriptores globales y suscriptores por tipo de estado destino
 * mediante un mapa despachador (cero condicionales if/else o switch).
 */
public class GestorEventosPedido {

    private final List<PedidoObserver> observadoresGlobales = new ArrayList<>();
    private final Map<Class<? extends EstadoPedido>, List<PedidoObserver>> observadoresPorEstado = new HashMap<>();

    public void suscribir(PedidoObserver observer) {
        Objects.requireNonNull(observer, "El observador no puede ser nulo");
        observadoresGlobales.add(observer);
    }

    public void suscribirAEstado(Class<? extends EstadoPedido> estadoObjetivo, PedidoObserver observer) {
        Objects.requireNonNull(estadoObjetivo, "El estado objetivo no puede ser nulo");
        Objects.requireNonNull(observer, "El observador no puede ser nulo");
        observadoresPorEstado
                .computeIfAbsent(estadoObjetivo, k -> new ArrayList<>())
                .add(observer);
    }

    public void desuscribir(PedidoObserver observer) {
        observadoresGlobales.remove(observer);
        observadoresPorEstado.values().forEach(lista -> lista.remove(observer));
    }

    public void notificar(EventoCambioEstado evento) {
        Objects.requireNonNull(evento, "El evento no puede ser nulo");
        observadoresGlobales.forEach(observer -> observer.actualizar(evento));
        observadoresPorEstado
                .getOrDefault(evento.getTipoEstadoNuevo(), List.of())
                .forEach(observer -> observer.actualizar(evento));
    }
}
