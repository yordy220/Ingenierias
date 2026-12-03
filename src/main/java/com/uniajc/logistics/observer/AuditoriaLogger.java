package com.uniajc.logistics.observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suscriptor independiente de auditoria que registra marca de tiempo,
 * estado anterior y estado nuevo en un historial inmutable.
 */
public class AuditoriaLogger implements PedidoObserver {

    public record RegistroAuditoria(
            LocalDateTime marcaTiempo,
            String pedidoId,
            String estadoAnterior,
            String estadoNuevo
    ) {
        @Override
        public String toString() {
            return String.format("[%s] Pedido %s: %s -> %s", marcaTiempo, pedidoId, estadoAnterior, estadoNuevo);
        }
    }

    private final List<RegistroAuditoria> historial = new ArrayList<>();

    @Override
    public void actualizar(EventoCambioEstado evento) {
        historial.add(new RegistroAuditoria(
                evento.getMarcaTiempo(),
                evento.getPedidoId(),
                evento.getEstadoAnterior(),
                evento.getEstadoNuevo()
        ));
    }

    public List<RegistroAuditoria> getHistorial() {
        return Collections.unmodifiableList(historial);
    }
}
