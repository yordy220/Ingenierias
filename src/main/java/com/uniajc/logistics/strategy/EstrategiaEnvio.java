package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Pedido;

/**
 * Contrato del patron Strategy para el calculo dinamico de tarifas y tiempos de envio.
 * Permite agregar nuevas modalidades cumpliendo el Principio Abierto/Cerrado (OCP).
 */
public interface EstrategiaEnvio {

    String getNombre();

    double calcularCosto(Pedido pedido);

    int estimarDiasEntrega(Pedido pedido);
}
