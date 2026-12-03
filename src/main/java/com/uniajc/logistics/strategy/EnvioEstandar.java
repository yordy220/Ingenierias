package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Pedido;

/**
 * Estrategia de envio estandar: Tarifa base fija + costo por peso total.
 */
public class EnvioEstandar implements EstrategiaEnvio {

    private final double tarifaBaseFija;
    private final double costoPorKg;

    public EnvioEstandar() {
        this(10_000.0, 2_500.0);
    }

    public EnvioEstandar(double tarifaBaseFija, double costoPorKg) {
        this.tarifaBaseFija = tarifaBaseFija;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public String getNombre() {
        return "Envio Estandar";
    }

    @Override
    public double calcularCosto(Pedido pedido) {
        return tarifaBaseFija + (pedido.getPesoTotalKg() * costoPorKg);
    }

    @Override
    public int estimarDiasEntrega(Pedido pedido) {
        return 5;
    }
}
