package com.uniajc.logistics.model;

import com.uniajc.logistics.observer.EventoCambioEstado;
import com.uniajc.logistics.observer.GestorEventosPedido;
import com.uniajc.logistics.state.EstadoPedido;
import com.uniajc.logistics.state.EstadoPendiente;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad central del dominio UNIAJC Logistics Core.
 * Actua como contexto para los patrones State, Strategy y emite eventos via Observer.
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final List<ItemPedido> items;
    private final GestorEventosPedido gestorEventos;
    private Direccion direccionEntrega;
    private double porcentajeDescuento;
    private EstrategiaEnvio estrategiaEnvio;
    private double costoEnvio;
    private EstadoPedido estadoActual;

    public Pedido(String id,
                  Cliente cliente,
                  List<ItemPedido> items,
                  Direccion direccionEntrega,
                  EstrategiaEnvio estrategiaInicial) {
        this(id, cliente, items, direccionEntrega, estrategiaInicial, new GestorEventosPedido());
    }

    public Pedido(String id,
                  Cliente cliente,
                  List<ItemPedido> items,
                  Direccion direccionEntrega,
                  EstrategiaEnvio estrategiaInicial,
                  GestorEventosPedido gestorEventos) {
        this.id = Objects.requireNonNull(id, "El id del pedido es obligatorio");
        this.cliente = Objects.requireNonNull(cliente, "El cliente es obligatorio");
        Objects.requireNonNull(items, "La lista de items es obligatoria");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Un pedido debe tener al menos un item.");
        }
        this.items = new ArrayList<>(items);
        this.direccionEntrega = Objects.requireNonNull(direccionEntrega, "La direccion de entrega es obligatoria");
        this.porcentajeDescuento = 0.0;
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaInicial, "La estrategia de envio inicial es obligatoria");
        this.gestorEventos = Objects.requireNonNull(gestorEventos, "El gestor de eventos es obligatorio");
        this.estadoActual = new EstadoPendiente();
        recalcularCostoEnvio();
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Direccion getDireccionEntrega() {
        return direccionEntrega;
    }

    public void asignarDireccionInterna(Direccion nuevaDireccion) {
        this.direccionEntrega = Objects.requireNonNull(nuevaDireccion, "La direccion no puede ser nula");
        recalcularCostoEnvio();
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void asignarPorcentajeDescuentoInterno(double porcentajeDescuento) {
        if (porcentajeDescuento < 0.0 || porcentajeDescuento > 100.0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100%.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public double getSubtotalProductos() {
        return items.stream()
                .mapToDouble(ItemPedido::getSubtotal)
                .sum();
    }

    public double getMontoDescuento() {
        return getSubtotalProductos() * (porcentajeDescuento / 100.0);
    }

    public double getSubtotalConDescuento() {
        return getSubtotalProductos() - getMontoDescuento();
    }

    public double getPesoTotalKg() {
        return items.stream()
                .mapToDouble(ItemPedido::getPesoTotalKg)
                .sum();
    }

    public EstrategiaEnvio getEstrategiaEnvio() {
        return estrategiaEnvio;
    }

    public void asignarEstrategiaInterna(EstrategiaEnvio nuevaEstrategia) {
        this.estrategiaEnvio = Objects.requireNonNull(nuevaEstrategia, "La estrategia de envio no puede ser nula");
        recalcularCostoEnvio();
    }

    public final void recalcularCostoEnvio() {
        this.costoEnvio = estrategiaEnvio.calcularCosto(this);
    }

    public int getDiasEstimadosEntrega() {
        return estrategiaEnvio.estimarDiasEntrega(this);
    }

    public double getCostoEnvio() {
        return costoEnvio;
    }

    public double getTotal() {
        return getSubtotalConDescuento() + costoEnvio;
    }

    public EstadoPedido getEstadoActual() {
        return estadoActual;
    }

    public String getNombreEstadoActual() {
        return estadoActual.getNombre();
    }

    public void pagar() {
        estadoActual.pagar(this);
    }

    public void preparar() {
        estadoActual.preparar(this);
    }

    public void enviar() {
        estadoActual.enviar(this);
    }

    public void entregar() {
        estadoActual.entregar(this);
    }

    public void cancelar() {
        estadoActual.cancelar(this);
    }

    public void cambiarEstrategiaEnvio(EstrategiaEnvio nuevaEstrategia) {
        estadoActual.cambiarEstrategiaEnvio(this, nuevaEstrategia);
    }

    public void aplicarDescuento(double porcentajeDescuento) {
        estadoActual.aplicarDescuento(this, porcentajeDescuento);
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        estadoActual.cambiarDireccion(this, nuevaDireccion);
    }

    public GestorEventosPedido getGestorEventos() {
        return gestorEventos;
    }

    public void transicionarA(EstadoPedido nuevoEstado) {
        Objects.requireNonNull(nuevoEstado, "El nuevo estado es obligatorio");
        String estadoAnterior = this.estadoActual.getNombre();
        this.estadoActual = nuevoEstado;
        EventoCambioEstado evento = new EventoCambioEstado(
                this.id,
                this.cliente.getEmail(),
                estadoAnterior,
                nuevoEstado.getNombre(),
                nuevoEstado.getClass(),
                LocalDateTime.now()
        );
        this.gestorEventos.notificar(evento);
    }
}
