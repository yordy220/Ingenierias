package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.ZonaGeografica;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Estrategia de envio internacional: Tarifa por zona geografica + recargo arancelario.
 * Resuelve la tarifa por zona mediante un mapa (cero bloques switch o if/else).
 */
public class EnvioInternacional implements EstrategiaEnvio {

    private final Map<ZonaGeografica, Double> tarifasPorZona;
    private final double tarifaZonaPorDefecto;
    private final double porcentajeArancel;

    public EnvioInternacional() {
        this(crearTarifasPorDefecto(), 120_000.0, 0.15);
    }

    public EnvioInternacional(Map<ZonaGeografica, Double> tarifasPorZona,
                              double tarifaZonaPorDefecto,
                              double porcentajeArancel) {
        Objects.requireNonNull(tarifasPorZona, "El mapa de tarifas por zona es obligatorio");
        this.tarifasPorZona = new EnumMap<>(tarifasPorZona);
        this.tarifaZonaPorDefecto = tarifaZonaPorDefecto;
        this.porcentajeArancel = porcentajeArancel;
    }

    private static Map<ZonaGeografica, Double> crearTarifasPorDefecto() {
        Map<ZonaGeografica, Double> mapa = new EnumMap<>(ZonaGeografica.class);
        mapa.put(ZonaGeografica.NACIONAL, 30_000.0);
        mapa.put(ZonaGeografica.SUDAMERICA, 65_000.0);
        mapa.put(ZonaGeografica.NORTEAMERICA, 95_000.0);
        mapa.put(ZonaGeografica.EUROPA, 130_000.0);
        mapa.put(ZonaGeografica.ASIA, 150_000.0);
        return mapa;
    }

    @Override
    public String getNombre() {
        return "Envio Internacional";
    }

    @Override
    public double calcularCosto(Pedido pedido) {
        ZonaGeografica zona = pedido.getDireccionEntrega().getZonaGeografica();
        double tarifaZona = tarifasPorZona.getOrDefault(zona, tarifaZonaPorDefecto);
        double recargoArancelario = pedido.getSubtotalProductos() * porcentajeArancel;
        return tarifaZona + recargoArancelario;
    }

    @Override
    public int estimarDiasEntrega(Pedido pedido) {
        return 10;
    }
}
