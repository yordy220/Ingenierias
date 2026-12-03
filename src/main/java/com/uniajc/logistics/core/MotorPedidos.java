package com.uniajc.logistics.core;

import com.uniajc.logistics.chain.ResultadoValidacion;
import com.uniajc.logistics.chain.ValidadorPedido;
import com.uniajc.logistics.command.GestorComandos;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.observer.GestorEventosPedido;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Orquestador principal del motor UNIAJC Logistics Core.
 * Integra la cadena de validacion, gestion de eventos y comandos administrativos
 * manteniendo bajo acoplamiento y cero dependencias circulares.
 */
public class MotorPedidos {

    private final ValidadorPedido cadenaValidacion;
    private final GestorEventosPedido gestorEventos;
    private final GestorComandos gestorComandos;
    private final Map<String, Pedido> pedidosAceptados = new LinkedHashMap<>();
    private final Map<String, ResultadoValidacion> rechazosRegistrados = new LinkedHashMap<>();

    public MotorPedidos(ValidadorPedido cadenaValidacion,
                        GestorEventosPedido gestorEventos,
                        GestorComandos gestorComandos) {
        this.cadenaValidacion = Objects.requireNonNull(cadenaValidacion, "La cadena de validacion es obligatoria");
        this.gestorEventos = Objects.requireNonNull(gestorEventos, "El gestor de eventos es obligatorio");
        this.gestorComandos = Objects.requireNonNull(gestorComandos, "El gestor de comandos es obligatorio");
    }

    /**
     * Evalua un pedido entrante a traves del pipeline de validacion.
     * Si es rechazado, detiene el proceso y registra el motivo exacto.
     */
    public ResultadoValidacion procesarIngresoPedido(Pedido pedido) {
        Objects.requireNonNull(pedido, "El pedido es obligatorio");
        ResultadoValidacion resultado = cadenaValidacion.validar(pedido);
        if (resultado.esAprobado()) {
            pedidosAceptados.put(pedido.getId(), pedido);
        } else {
            rechazosRegistrados.put(pedido.getId(), resultado);
        }
        return resultado;
    }

    public Optional<Pedido> buscarPedidoAceptado(String pedidoId) {
        return Optional.ofNullable(pedidosAceptados.get(pedidoId));
    }

    public Optional<ResultadoValidacion> obtenerMotivoRechazo(String pedidoId) {
        return Optional.ofNullable(rechazosRegistrados.get(pedidoId));
    }

    public Map<String, Pedido> getPedidosAceptados() {
        return Collections.unmodifiableMap(pedidosAceptados);
    }

    public Map<String, ResultadoValidacion> getRechazosRegistrados() {
        return Collections.unmodifiableMap(rechazosRegistrados);
    }

    public GestorEventosPedido getGestorEventos() {
        return gestorEventos;
    }

    public GestorComandos getGestorComandos() {
        return gestorComandos;
    }
}
