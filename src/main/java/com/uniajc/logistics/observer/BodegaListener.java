package com.uniajc.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suscriptor independiente del modulo de bodega.
 * Se registra especificamente para el estado Pagado en GestorEventosPedido
 * para generar la orden de alistamiento sin usar condicionales de estado.
 */
public class BodegaListener implements PedidoObserver {

    private final List<String> ordenesAlistamiento = new ArrayList<>();

    @Override
    public void actualizar(EventoCambioEstado evento) {
        String orden = String.format(
                "[BODEGA] Orden de alistamiento generada para pedido %s (%s).",
                evento.getPedidoId(),
                evento.getMarcaTiempo()
        );
        ordenesAlistamiento.add(orden);
    }

    public List<String> getOrdenesAlistamiento() {
        return Collections.unmodifiableList(ordenesAlistamiento);
    }
}
