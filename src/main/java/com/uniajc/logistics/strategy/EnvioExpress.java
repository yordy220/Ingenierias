package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Pedido;

/**
 * Estrategia de envio express: Tarifa base x 1.8 + recargo por prioridad de despacho.
 */
public class EnvioExpress implements EstrategiaEnvio {

    private static final double MULTIPLICADOR_EXPRESS = 1.8;

    private final double tarifaBase;
    private final double prioridadDespacho;

    public EnvioExpress() {
        this(10_000.0, 12_000.0);
    }

    public EnvioExpress(double tarifaBase, double prioridadDespacho) {
        this.tarifaBase = tarifaBase;
        this.prioridadDespacho = prioridadDespacho;
    }

    @Override
    public String getNombre() {
        return "Envio Express";
    }

    @Override
    public double calcularCosto(Pedido pedido) {
        return (tarifaBase * MULTIPLICADOR_EXPRESS) + prioridadDespacho;
    }

    @Override
    public int estimarDiasEntrega(Pedido pedido) {
        return 1;
    }
}
