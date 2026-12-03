package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import com.uniajc.logistics.strategy.EnvioEstandar;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChainOfResponsibilityTest {

    private ValidadorPedido crearCadenaEstandar() {
        ValidadorPedido stock = new ValidadorStock();
        stock.establecerSiguiente(new ValidadorFraude(2_000_000.0))
             .establecerSiguiente(new ValidadorCobertura(Set.of("Cali", "Bogota", "Medellin")));
        return stock;
    }

    @Test
    @DisplayName("Chain: Rechaza pedido por stock insuficiente y detiene la cadena")
    void debeRechazarPedidoPorStockInsuficiente() {
        Cliente cliente = new Cliente("C1", "Ana", "ana@correo.com", true);
        Producto producto = new Producto("P1", "Monitor 4K", 800_000.0, 4.0, 2);
        Direccion direccion = new Direccion("Calle 10", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-01", cliente, List.of(new ItemPedido(producto, 5)), direccion, new EnvioEstandar());

        ResultadoValidacion resultado = crearCadenaEstandar().validar(pedido);

        assertFalse(resultado.esAprobado());
        assertEquals("ValidadorStock", resultado.getValidadorFallido());
        assertTrue(resultado.getMotivoRechazo().contains("Stock insuficiente"));
    }

    @Test
    @DisplayName("Chain: Rechaza pedido por fraude cuando supera umbral sin historial previo")
    void debeRechazarPedidoPorFraudeSinHistorial() {
        Cliente clienteNuevo = new Cliente("C2", "Carlos", "carlos@correo.com", false);
        Producto producto = new Producto("P2", "Servidor Rack", 3_500_000.0, 12.0, 5);
        Direccion direccion = new Direccion("Av 4N", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-02", clienteNuevo, List.of(new ItemPedido(producto, 1)), direccion, new EnvioEstandar());

        ResultadoValidacion resultado = crearCadenaEstandar().validar(pedido);

        assertFalse(resultado.esAprobado());
        assertEquals("ValidadorFraude", resultado.getValidadorFallido());
        assertTrue(resultado.getMotivoRechazo().contains("Posible fraude"));
    }

    @Test
    @DisplayName("Chain: Rechaza pedido cuando la ciudad de destino no tiene cobertura logistica")
    void debeRechazarPedidoSinCoberturaLogistica() {
        Cliente cliente = new Cliente("C3", "Elena", "elena@correo.com", true);
        Producto producto = new Producto("P3", "Teclado Mecanico", 250_000.0, 1.0, 20);
        Direccion direccionSinRuta = new Direccion("Calle Central", "Leticia", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-03", cliente, List.of(new ItemPedido(producto, 1)), direccionSinRuta, new EnvioEstandar());

        ResultadoValidacion resultado = crearCadenaEstandar().validar(pedido);

        assertFalse(resultado.esAprobado());
        assertEquals("ValidadorCobertura", resultado.getValidadorFallido());
        assertTrue(resultado.getMotivoRechazo().contains("Leticia"));
    }

    @Test
    @DisplayName("Chain: Permite reordenar validadores y aprobar pedidos validos")
    void debePermitirReordenarCadenaYAprobarPedidoValido() {
        ValidadorPedido cadenaReordenada = new ValidadorCobertura(Set.of("Cali"));
        cadenaReordenada.establecerSiguiente(new ValidadorStock())
                        .establecerSiguiente(new ValidadorFraude(2_000_000.0));

        Cliente cliente = new Cliente("C4", "Sofia", "sofia@correo.com", true);
        Producto producto = new Producto("P4", "Mouse Inalambrico", 120_000.0, 0.3, 15);
        Direccion direccion = new Direccion("Cra 15", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-04", cliente, List.of(new ItemPedido(producto, 2)), direccion, new EnvioEstandar());

        ResultadoValidacion resultado = cadenaReordenada.validar(pedido);

        assertTrue(resultado.esAprobado());
        assertNull(resultado.getValidadorFallido());
        assertNull(resultado.getMotivoRechazo());
    }
}
